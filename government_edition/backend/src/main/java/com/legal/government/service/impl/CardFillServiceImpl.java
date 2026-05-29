package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.legal.government.entity.*;
import com.legal.government.mapper.*;
import com.legal.government.service.CardFillService;
import com.legal.government.service.DocumentParseService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * 案卡自动回填服务实现
 * 核心业务：文书上传 → 自动解析 → 智能提取 → 回填确认
 */
@Slf4j
@Service
public class CardFillServiceImpl implements CardFillService {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private CardFillRecordMapper fillRecordMapper;

    @Autowired
    private LegalDocumentMapper documentMapper;

    @Autowired
    private CaseCardConfigMapper cardConfigMapper;

    @Autowired
    private CardCorrectionFeedbackMapper correctionFeedbackMapper;

    @Autowired
    private DocumentParseService documentParseService;

    @Autowired
    private NlpExtractionServiceImpl nlpExtractionService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 低置信度阈值
    private static final double LOW_CONFIDENCE_THRESHOLD = 0.70;

    // 自动回填率目标
    private static final double TARGET_AUTO_FILL_RATE = 0.97;

    @Override
    public CompletableFuture<Long> autoFillAsync(String caseId, Long documentId) {
        return CompletableFuture.supplyAsync(() -> {
            CardFillRecord record = autoFill(caseId, documentId);
            return record.getId();
        });
    }

    @Override
    @Transactional
    public CardFillRecord autoFill(String caseId, Long documentId) {
        long startTime = System.currentTimeMillis();
        log.info("开始案卡回填: caseId={}, documentId={}", caseId, documentId);

        // 1. 获取文书信息
        LegalDocument document = documentMapper.selectById(documentId);
        if (document == null) {
            throw new IllegalArgumentException("文书不存在: " + documentId);
        }

        // 2. 解析文档（如果尚未解析）
        Map<String, Object> extractedData;
        if (!LegalDocument.PARSE_STATUS_PARSED.equals(document.getParseStatus())) {
            extractedData = documentParseService.parseDocument(documentId);
        } else {
            // 从已保存的提取数据中获取
            try {
                extractedData = objectMapper.readValue(document.getExtractedData(), Map.class);
            } catch (Exception e) {
                log.error("解析已提取数据失败", e);
                extractedData = documentParseService.extractFromText(
                        document.getExtractedData(),
                        document.getDocumentType()
                );
            }
        }

        // 3. 获取案卡配置
        List<CaseCardConfig> cardConfigs = cardConfigMapper.selectActiveConfigs();
        if (cardConfigs.isEmpty()) {
            log.error("未找到启用的案卡配置");
            throw new RuntimeException("未找到案卡配置");
        }

        // 4. 执行回填
        Map<String, Object> filledData = new LinkedHashMap<>();
        Map<String, Double> confidenceMap = new LinkedHashMap<>();
        List<String> unfilledFields = new ArrayList<>();
        List<String> lowConfidenceFields = new ArrayList<>();

        for (CaseCardConfig config : cardConfigs) {
            String cardCode = config.getCardCode();

            // 4.1 从提取数据中获取值
            Object value = getValueFromExtraction(extractedData, cardCode);

            // 4.2 值域校验
            if (value != null) {
                ValidationResult validation = validateValue(value, config);
                if (!validation.isValid) {
                    log.debug("字段{}值域校验失败: {}", cardCode, validation.message);
                    unfilledFields.add(cardCode);
                    continue;
                }
                value = validation.value;
            }

            // 4.3 置信度评估
            double confidence = evaluateConfidence(value, config, extractedData);

            // 4.4 记录结果
            if (value != null) {
                filledData.put(cardCode, value);
                confidenceMap.put(cardCode, confidence);

                if (confidence < LOW_CONFIDENCE_THRESHOLD) {
                    lowConfidenceFields.add(cardCode);
                }
            } else {
                unfilledFields.add(cardCode);
            }
        }

        // 5. 计算统计
        int totalCards = cardConfigs.size();
        int autoFillCount = filledData.size();
        int manualFillCount = unfilledFields.size();
        double autoFillRate = totalCards > 0 ? (double) autoFillCount / totalCards * 100 : 0;
        double avgConfidence = confidenceMap.isEmpty() ? 0 :
                confidenceMap.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);

        // 6. 获取当前版本号
        CardFillRecord existingRecord = fillRecordMapper.selectLatestByCaseId(caseId);
        int version = existingRecord != null ? existingRecord.getVersion() + 1 : 1;

        // 7. 生成变更日志
        String changeLog = generateChangeLog(existingRecord, filledData);

        // 8. 保存回填记录
        CardFillRecord record = new CardFillRecord();
        record.setCaseId(Long.parseLong(caseId));
        record.setCaseName(document.getCaseName());
        record.setDocumentId(documentId);
        record.setDocumentType(document.getDocumentType());
        record.setFilledData(toJson(filledData));
        record.setConfidenceScores(toJson(confidenceMap));
        record.setTotalCards(totalCards);
        record.setAutoFillCount(autoFillCount);
        record.setManualFillCount(manualFillCount);
        record.setAutoFillRate(BigDecimal.valueOf(autoFillRate));
        record.setAvgConfidence(BigDecimal.valueOf(avgConfidence));
        record.setStatus(CardFillRecord.STATUS_AUTO_FILLED);
        record.setVersion(version);
        record.setPreviousVersion(existingRecord != null ? existingRecord.getVersion() : null);
        record.setChangeLog(changeLog);
        record.setHasLowConfidence(!lowConfidenceFields.isEmpty());
        record.setLowConfidenceFields(toJson(lowConfidenceFields));
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());

        fillRecordMapper.insert(record);

        long duration = System.currentTimeMillis() - startTime;
        log.info("案卡回填完成: recordId={}, autoFillCount={}/{}, rate={}%, duration={}ms",
                record.getId(), autoFillCount, totalCards, String.format("%.2f", autoFillRate), duration);

        return record;
    }

    @Override
    @Transactional
    public List<CardFillRecord> batchFill(String caseId, List<Long> documentIds) {
        List<CardFillRecord> records = new ArrayList<>();
        for (Long docId : documentIds) {
            try {
                CardFillRecord record = autoFill(caseId, docId);
                records.add(record);
            } catch (Exception e) {
                log.error("批量回填失败: documentId={}", docId, e);
            }
        }
        return records;
    }

    @Override
    public CardFillRecord getFillResult(Long recordId) {
        return fillRecordMapper.selectById(recordId);
    }

    @Override
    public CardFillRecord getLatestFillRecord(String caseId) {
        return fillRecordMapper.selectLatestByCaseId(caseId);
    }

    @Override
    public List<CardFillRecord> getFillHistory(String caseId) {
        return fillRecordMapper.selectAllVersionsByCaseId(caseId);
    }

    @Override
    @Transactional
    public boolean confirmFill(Long recordId, String reviewer, Map<String, Object> corrections, String comment) {
        CardFillRecord record = fillRecordMapper.selectById(recordId);
        if (record == null) {
            log.error("回填记录不存在: {}", recordId);
            return false;
        }

        // 1. 应用人工修正
        if (corrections != null && !corrections.isEmpty()) {
            Map<String, Object> filledData = parseJson(record.getFilledData(), Map.class);
            Map<String, Object> confidenceMap = parseJson(record.getConfidenceScores(), Map.class);

            for (Map.Entry<String, Object> entry : corrections.entrySet()) {
                String cardCode = entry.getKey();
                Object correctedValue = entry.getValue();

                // 记录修正反馈
                CardCorrectionFeedback feedback = new CardCorrectionFeedback();
                feedback.setFillRecordId(recordId);
                feedback.setDocumentId(record.getDocumentId());
                feedback.setCaseId(record.getCaseId());
                feedback.setCardCode(cardCode);
                feedback.setOriginalValue(filledData.get(cardCode) != null ? filledData.get(cardCode).toString() : null);
                feedback.setCorrectedValue(correctedValue != null ? correctedValue.toString() : null);
                feedback.setOriginalConfidence(confidenceMap.get(cardCode) != null ?
                        ((Number) confidenceMap.get(cardCode)).doubleValue() : null);
                feedback.setCorrectedBy(reviewer);
                feedback.setCorrectedAt(LocalDateTime.now());
                feedback.setCorrectionType(CardCorrectionFeedback.TYPE_WRONG_EXTRACTION);
                feedback.setIsUsedForTraining(false);
                feedback.setTrainingStatus(CardCorrectionFeedback.TRAINING_PENDING);

                correctionFeedbackMapper.insert(feedback);

                // 更新数据
                filledData.put(cardCode, correctedValue);
                confidenceMap.put(cardCode, 1.0); // 人工确认的字段置信度为1.0
            }

            record.setFilledData(toJson(filledData));
            record.setConfidenceScores(toJson(confidenceMap));
            record.setManualFillCount(record.getManualFillCount() + corrections.size());
        }

        // 2. 更新状态
        record.setStatus(CardFillRecord.STATUS_CONFIRMED);
        record.setReviewedBy(reviewer);
        record.setReviewedAt(LocalDateTime.now());
        record.setReviewComment(comment);
        record.setUpdatedAt(LocalDateTime.now());

        fillRecordMapper.updateById(record);

        log.info("案卡回填已确认: recordId={}, reviewer={}", recordId, reviewer);
        return true;
    }

    @Override
    @Transactional
    public boolean rejectFill(Long recordId, String reviewer, String reason) {
        CardFillRecord record = fillRecordMapper.selectById(recordId);
        if (record == null) {
            return false;
        }

        record.setStatus(CardFillRecord.STATUS_REJECTED);
        record.setReviewedBy(reviewer);
        record.setReviewedAt(LocalDateTime.now());
        record.setStatusRemark(reason);
        record.setUpdatedAt(LocalDateTime.now());

        fillRecordMapper.updateById(record);

        log.info("案卡回填已驳回: recordId={}, reason={}", recordId, reason);
        return true;
    }

    @Override
    public List<CardFillRecord> getPendingReview(String reviewer) {
        LambdaQueryWrapper<CardFillRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(CardFillRecord::getStatus,
                CardFillRecord.STATUS_AUTO_FILLED,
                CardFillRecord.STATUS_REVIEWING)
                .orderByDesc(CardFillRecord::getCreatedAt);

        List<CardFillRecord> records = fillRecordMapper.selectList(wrapper);

        // 如果指定了审核人，可以进一步过滤
        if (reviewer != null && !reviewer.isEmpty()) {
            records = records.stream()
                    .filter(r -> r.getHasLowConfidence())
                    .toList();
        }

        return records;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // 今日统计
        stats.put("todayRecords", fillRecordMapper.countTodayRecords());
        stats.put("todayAvgFillRate", fillRecordMapper.avgTodayFillRate());

        // 待审核
        stats.put("pendingReview", fillRecordMapper.selectPendingReview().size());
        stats.put("lowConfidence", fillRecordMapper.selectLowConfidence().size());

        // 质量指标（从统计表获取）
        // stats.put("weeklyAccuracy", ...);
        // stats.put("monthlyTrend", ...);

        return stats;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 从提取结果中获取指定字段的值
     */
    private Object getValueFromExtraction(Map<String, Object> extractedData, String cardCode) {
        if (extractedData == null) {
            return null;
        }

        // 先尝试直接获取
        if (extractedData.containsKey(cardCode)) {
            return extractedData.get(cardCode);
        }

        // 尝试从嵌套结构中获取（如 extractedData.data.xxx）
        Object data = extractedData.get("data");
        if (data instanceof Map) {
            Map<String, Object> dataMap = (Map<String, Object>) data;
            if (dataMap.containsKey(cardCode)) {
                return dataMap.get(cardCode);
            }
        }

        // 尝试根据字段名模糊匹配
        String fieldName = cardCode.split("_")[0]; // 取前缀
        for (String key : extractedData.keySet()) {
            if (key.startsWith(fieldName) && extractedData.get(key) != null) {
                return extractedData.get(key);
            }
        }

        return null;
    }

    /**
     * 验证值是否符合字段约束
     */
    private ValidationResult validateValue(Object value, CaseCardConfig config) {
        ValidationResult result = new ValidationResult();
        result.isValid = true;

        // 类型检查
        String dataType = config.getDataType();
        if (value != null) {
            switch (dataType) {
                case "number":
                    if (!(value instanceof Number)) {
                        try {
                            Double.parseDouble(value.toString());
                        } catch (NumberFormatException e) {
                            result.isValid = false;
                            result.message = "不是有效的数字";
                        }
                    }
                    break;
                case "date":
                    if (!(value instanceof String)) {
                        result.isValid = false;
                        result.message = "日期格式错误";
                    }
                    break;
                case "enum":
                    // 检查值是否在枚举范围内
                    String valueRange = config.getValueRange();
                    if (valueRange != null && !valueRange.isEmpty()) {
                        try {
                            List<String> allowed = objectMapper.readValue(valueRange, List.class);
                            if (!allowed.contains(value.toString())) {
                                result.value = null; // 不符合枚举值
                                result.message = "不在允许的枚举值范围内";
                            }
                        } catch (Exception e) {
                            log.warn("值域解析失败: {}", valueRange, e);
                        }
                    }
                    break;
            }

            // 最大长度检查
            Integer maxLength = config.getMaxLength();
            if (maxLength != null && value.toString().length() > maxLength) {
                result.value = value.toString().substring(0, maxLength);
                result.message = "已截断超出最大长度";
            }
        }

        return result;
    }

    /**
     * 评估字段置信度
     */
    private double evaluateConfidence(Object value, CaseCardConfig config, Map<String, Object> extractedData) {
        double base = 0.0;

        if (value == null) {
            return 0.0;
        }

        // 1. 根据提取策略确定基础分
        String strategy = config.getMappingStrategy();
        switch (strategy) {
            case "direct":
                base = 0.95;
                break;
            case "transform":
                base = 0.90;
                break;
            case "inference":
                base = 0.80;
                break;
            case "composite":
                base = 0.85;
                break;
            default:
                base = 0.75;
        }

        // 2. 检查是否来自高优先级文书
        String docType = (String) extractedData.get("documentType");
        if ("判决书".equals(docType)) {
            base = Math.min(base + 0.05, 0.99);
        }

        // 3. 检查是否完整提取
        if (value.toString().length() < 2) {
            base -= 0.1;
        }

        return Math.min(Math.max(base, 0.0), 0.99);
    }

    /**
     * 生成变更日志
     */
    private String generateChangeLog(CardFillRecord previous, Map<String, Object> current) {
        if (previous == null) {
            return "[]"; // 首次回填
        }

        List<Map<String, Object>> changes = new ArrayList<>();
        try {
            Map<String, Object> previousData = objectMapper.readValue(previous.getFilledData(), Map.class);

            for (String cardCode : current.keySet()) {
                if (previousData.containsKey(cardCode)) {
                    Object prevValue = previousData.get(cardCode);
                    Object currValue = current.get(cardCode);
                    if (!Objects.equals(prevValue, currValue)) {
                        Map<String, Object> change = new LinkedHashMap<>();
                        change.put("cardCode", cardCode);
                        change.put("previous", prevValue);
                        change.put("current", currValue);
                        changes.add(change);
                    }
                } else {
                    // 新增字段
                    Map<String, Object> change = new LinkedHashMap<>();
                    change.put("cardCode", cardCode);
                    change.put("previous", null);
                    change.put("current", current.get(cardCode));
                    change.put("type", "new");
                    changes.add(change);
                }
            }
        } catch (Exception e) {
            log.error("生成变更日志失败", e);
        }

        return toJson(changes);
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("JSON序列化失败", e);
            return "{}";
        }
    }

    @SuppressWarnings("unchecked")
    private <T> T parseJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            log.error("JSON解析失败", e);
            if (clazz == Map.class) {
                return (T) new LinkedHashMap<>();
            }
            return null;
        }
    }

    /**
     * 值校验结果
     */
    private static class ValidationResult {
        boolean isValid;
        Object value;
        String message;

        ValidationResult() {
            this.isValid = true;
        }
    }
}
