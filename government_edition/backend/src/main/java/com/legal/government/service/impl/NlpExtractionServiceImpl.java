package com.legal.government.service.impl;

import com.legal.government.entity.DocumentTypeConfig;
import com.legal.government.entity.CaseCardConfig;
import com.legal.government.mapper.CaseCardConfigMapper;
import com.legal.government.service.LlmService;
import com.legal.government.service.NlpExtractionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * NLP提取服务实现
 * 混合策略：正则 → NER → LLM（按需）
 */
@Slf4j
@Service
public class NlpExtractionServiceImpl implements NlpExtractionService {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private CaseCardConfigMapper cardConfigMapper;

    @Autowired(required = false)
    private LlmService llmService; // 可选：LLM服务

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ==================== 核心提取方法 ====================

    @Override
    public Map<String, Object> extract(String text, String documentType, DocumentTypeConfig config) {
        Map<String, Object> results = new LinkedHashMap<>();
        Map<String, Double> confidenceMap = new LinkedHashMap<>();

        // 1. 获取该文书类型对应的案卡配置
        List<CaseCardConfig> cardConfigs = cardConfigMapper.selectByDocumentType(documentType);
        if (cardConfigs == null || cardConfigs.isEmpty()) {
            log.warn("未找到文书类型[{}]对应的案卡配置", documentType);
            // 尝试通用提取
            cardConfigs = cardConfigMapper.selectActiveConfigs();
        }

        // 2. 逐字段提取
        for (CaseCardConfig cardConfig : cardConfigs) {
            try {
                ExtractionResult result = extractField(text, cardConfig);
                if (result != null && result.getValue() != null) {
                    results.put(cardConfig.getCardCode(), result.getValue());
                    confidenceMap.put(cardConfig.getCardCode(), result.getConfidence());
                    log.debug("提取成功: {} = {} (置信度: {})",
                            cardConfig.getCardCode(), result.getValue(), result.getConfidence());
                }
            } catch (Exception e) {
                log.error("字段提取失败: {}", cardConfig.getCardCode(), e);
            }
        }

        // 3. 构建结果（包含原始结果和元数据）
        Map<String, Object> finalResult = new LinkedHashMap<>();
        finalResult.put("data", results);
        finalResult.put("confidence", confidenceMap);
        finalResult.put("documentType", documentType);
        finalResult.put("extractedCount", results.size());
        finalResult.put("totalCount", cardConfigs.size());

        return finalResult;
    }

    /**
     * 提取单个字段
     */
    private ExtractionResult extractField(String text, CaseCardConfig config) {
        String strategy = config.getMappingStrategy();
        String fieldCode = config.getCardCode();

        switch (strategy) {
            case CaseCardConfig.STRATEGY_DIRECT:
                return extractDirect(text, config);
            case CaseCardConfig.STRATEGY_TRANSFORM:
                return extractWithTransform(text, config);
            case CaseCardConfig.STRATEGY_INFERENCE:
                return extractWithInference(text, config);
            case CaseCardConfig.STRATEGY_COMPOSITE:
                return extractComposite(text, config);
            default:
                return extractDirect(text, config);
        }
    }

    // ==================== 正则提取（高精度字段） ====================

    @Override
    public ExtractionResult extractByRegex(String text, String pattern, String fieldCode) {
        try {
            Pattern p = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
            Matcher m = p.matcher(text);

            if (m.find()) {
                String value = m.group(1) != null ? m.group(1).trim() : m.group(0).trim();
                double confidence = evaluateConfidence(value, "regex", text);
                return new ExtractionResult(fieldCode, value, confidence, "regex");
            }
        } catch (Exception e) {
            log.error("正则提取失败: pattern={}", pattern, e);
        }
        return new ExtractionResult(fieldCode, null, 0.0, "regex");
    }

    // ==================== 直接提取 ====================

    private ExtractionResult extractDirect(String text, CaseCardConfig config) {
        String fieldCode = config.getCardCode();
        String dataType = config.getDataType();

        // 预定义的正则规则
        String pattern = getDefaultPattern(fieldCode);
        if (pattern != null) {
            ExtractionResult result = extractByRegex(text, pattern, fieldCode);
            if (result.getValue() != null) {
                // 类型转换
                Object value = convertType(result.getValue().toString(), dataType);
                result.setValue(value);
                return result;
            }
        }

        return new ExtractionResult(fieldCode, null, 0.0, "direct");
    }

    // ==================== 转换提取 ====================

    private ExtractionResult extractWithTransform(String text, CaseCardConfig config) {
        // 先提取，再转换
        ExtractionResult rawResult = extractDirect(text, config);
        if (rawResult.getValue() == null) {
            return rawResult;
        }

        // 应用转换规则
        String transformRule = config.getTransformRule();
        if (transformRule != null) {
            try {
                Map<String, String> rules = objectMapper.readValue(transformRule, Map.class);
                String rawValue = rawResult.getValue().toString();
                String transformedValue = applyTransform(rawValue, rules);
                rawResult.setValue(transformedValue);
                rawResult.setConfidence(Math.min(rawResult.getConfidence() + 0.1, 1.0)); // 转换增加置信度
            } catch (Exception e) {
                log.warn("转换规则应用失败: {}", config.getCardCode(), e);
            }
        }

        return rawResult;
    }

    // ==================== 推理提取（复杂字段） ====================

    private ExtractionResult extractWithInference(String text, CaseCardConfig config) {
        String fieldCode = config.getCardCode();

        // 日期字段特殊处理
        if ("date".equals(config.getDataType())) {
            return extractDate(text, fieldCode);
        }

        // 复杂实体识别
        return extractComplexEntity(text, config);
    }

    // ==================== 复合提取 ====================

    private ExtractionResult extractComposite(String text, CaseCardConfig config) {
        // 多个部分组合成一个字段
        String fieldCode = config.getCardCode();
        List<Object> parts = new ArrayList<>();
        double totalConfidence = 0;
        int count = 0;

        // 例如：证据列表 = [证据1, 证据2, ...]
        if ("evidence_001".equals(fieldCode)) {
            List<String> evidence = extractEvidenceList(text);
            for (String item : evidence) {
                parts.add(item);
                count++;
                totalConfidence += 0.85;
            }
        }

        if (count > 0) {
            return new ExtractionResult(fieldCode, parts, totalConfidence / count, "composite");
        }

        return new ExtractionResult(fieldCode, null, 0.0, "composite");
    }

    // ==================== NER实体识别 ====================

    @Override
    public List<String> extractByNER(String text, String entityType) {
        List<String> entities = new ArrayList<>();

        switch (entityType) {
            case "PERSON":
                entities.addAll(extractPersons(text));
                break;
            case "DATE":
                entities.addAll(extractDates(text));
                break;
            case "ADDRESS":
                entities.addAll(extractAddresses(text));
                break;
            case "ID_NUMBER":
                entities.addAll(extractIdNumbers(text));
                break;
            case "MONEY":
                entities.addAll(extractMoneyAmounts(text));
                break;
            default:
                break;
        }

        return entities;
    }

    /**
     * 提取人名
     */
    private List<String> extractPersons(String text) {
        List<String> persons = new ArrayList<>();
        // 简单实现：基于"被告人/犯罪嫌疑人 XXX"模式
        Pattern p = Pattern.compile("(?:被告人|犯罪嫌疑人|上诉人|被上诉人)\\s*([\\u4e00-\\u9fa5]{2,4})");
        Matcher m = p.matcher(text);
        while (m.find()) {
            persons.add(m.group(1));
        }
        return persons;
    }

    /**
     * 提取日期
     */
    private List<String> extractDates(String text) {
        List<String> dates = new ArrayList<>();
        // 匹配多种日期格式
        String[] patterns = {
                "(\\d{4}年\\d{1,2}月\\d{1,2}日)",
                "(\\d{4}-\\d{1,2}-\\d{1,2})",
                "(\\d{4}/\\d{1,2}/\\d{1,2})",
                "(\\d{4}\\.\\d{1,2}\\.\\d{1,2})"
        };

        for (String pattern : patterns) {
            Pattern p = Pattern.compile(pattern);
            Matcher m = p.matcher(text);
            while (m.find()) {
                dates.add(m.group(1));
            }
        }
        return dates;
    }

    /**
     * 提取地址
     */
    private List<String> extractAddresses(String text) {
        List<String> addresses = new ArrayList<>();
        // 简单实现：省市区地址模式
        Pattern p = Pattern.compile("([\\u4e00-\\u9fa5]+(?:省|市|区|县)[\\u4e00-\\u9fa5]+(?:路|街|道|巷|镇|乡)[^，。\\n]{5,30})");
        Matcher m = p.matcher(text);
        while (m.find()) {
            addresses.add(m.group(1));
        }
        return addresses;
    }

    /**
     * 提取身份证号
     */
    private List<String> extractIdNumbers(String text) {
        List<String> ids = new ArrayList<>();
        Pattern p = Pattern.compile("(\\d{17}[\\dXx])");
        Matcher m = p.matcher(text);
        while (m.find()) {
            ids.add(m.group(1));
        }
        return ids;
    }

    /**
     * 提取金额
     */
    private List<String> extractMoneyAmounts(String text) {
        List<String> amounts = new ArrayList<>();
        Pattern p = Pattern.compile("(\\d+(?:,\\d{3})*(?:\\.\\d{1,2})?\\s*(?:元|万元|万))");
        Matcher m = p.matcher(text);
        while (m.find()) {
            amounts.add(m.group(1));
        }
        return amounts;
    }

    // ==================== LLM提取 ====================

    @Override
    public Map<String, Object> extractByLLM(String text, String prompt, List<String> fields) {
        Map<String, Object> result = new LinkedHashMap<>();

        if (llmService != null) {
            try {
                result = llmService.extract(text, prompt, fields);
            } catch (Exception e) {
                log.error("LLM提取失败", e);
            }
        } else {
            log.warn("LLM服务未配置，尝试使用规则提取");
            // 降级到规则提取
            result = fallbackToRules(text, fields);
        }

        return result;
    }

    // ==================== 辅助方法 ====================

    /**
     * 获取默认正则模式
     */
    private String getDefaultPattern(String fieldCode) {
        Map<String, String> patterns = new HashMap<>();

        // 基础信息
        patterns.put("basic_001", "([\\u4e00-\\u9fa5]+(?:盗窃|诈骗|抢劫|伤害|贪污|受贿|走私|贩毒)案)"); // 案件名称
        patterns.put("basic_002", "(?:案由[:：]?\\s*)([\\u4e00-\\u9fa5]+罪)"); // 案由
        patterns.put("basic_003", "((?:\\(|（)\\d{4})(?:沪|京|粤|浙|苏)[^)]+(?:）|\\))"); // 案号

        // 当事人信息
        patterns.put("person_001", "(?:被告人|犯罪嫌疑人)\\s*([\\u4e00-\\u9fa5]{2,4})");
        patterns.put("person_002", "(?:性别|男|女)[:：]?\\s*([男女])");
        patterns.put("person_003", "(?:出生日期|\\d{4}年\\d{1,2}月\\d{1,2}日生)\\s*(\\d{4}[年-]\\d{1,2}[月-]\\d{1,2}[日]?)");
        patterns.put("person_004", "(?:身份证号|id)[:：]?\\s*(\\d{17}[\\dXx])");

        // 犯罪事实
        patterns.put("crime_001", "(?:指控|认定)([\\u4e00-\\u9fa5]+罪)");
        patterns.put("crime_002", "(?:案发|犯罪)时间[:：]?\\s*(\\d{4}[年-]\\d{1,2}[月-]\\d{1,2}[日]?)");
        patterns.put("crime_003", "(?:犯罪|案发)地点[:：]?\\s*([\\u4e00-\\u9fa5，,。\\n]{5,30})");

        // 强制措施
        patterns.put("measure_001", "(?:强制措施|采取)(?:了)?([取保候审|监视居住|刑事拘留|逮捕])");
        patterns.put("measure_002", "(?:提请批准逮捕|逮捕)时间[:：]?\\s*(\\d{4}[年-]\\d{1,2}[月-]\\d{1,2}[日]?)");

        return patterns.get(fieldCode);
    }

    /**
     * 类型转换
     */
    private Object convertType(String value, String dataType) {
        if (value == null || value.isEmpty()) {
            return null;
        }

        switch (dataType) {
            case "number":
                try {
                    return new BigDecimal(value.replaceAll("[^\\d.]", ""));
                } catch (NumberFormatException e) {
                    return null;
                }
            case "date":
                return parseDate(value);
            case "boolean":
                return "是".equals(value) || "有".equals(value) || "true".equalsIgnoreCase(value);
            default:
                return value.trim();
        }
    }

    /**
     * 解析日期
     */
    private LocalDate parseDate(String dateStr) {
        String[] formats = {
                "yyyy年MM月dd日",
                "yyyy-MM-dd",
                "yyyy/MM/dd",
                "yyyy.MM.dd",
                "yyyyMMdd"
        };

        for (String format : formats) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
                return LocalDate.parse(dateStr, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }

        return null;
    }

    /**
     * 应用转换规则
     */
    private String applyTransform(String value, Map<String, String> rules) {
        for (Map.Entry<String, String> entry : rules.entrySet()) {
            if (value.equals(entry.getKey())) {
                return entry.getValue();
            }
        }
        return value;
    }

    /**
     * 提取日期（推理）
     */
    private ExtractionResult extractDate(String text, String fieldCode) {
        List<String> dates = extractDates(text);
        if (!dates.isEmpty()) {
            LocalDate date = parseDate(dates.get(0));
            if (date != null) {
                return new ExtractionResult(fieldCode, date.toString(), 0.85, "inference");
            }
        }
        return new ExtractionResult(fieldCode, null, 0.0, "inference");
    }

    /**
     * 提取复杂实体
     */
    private ExtractionResult extractComplexEntity(String text, CaseCardConfig config) {
        // 使用NER模型提取
        String entityType = inferEntityType(config.getCardCode());
        List<String> entities = extractByNER(text, entityType);

        if (!entities.isEmpty()) {
            return new ExtractionResult(config.getCardCode(), entities.get(0), 0.80, "ner");
        }

        return new ExtractionResult(config.getCardCode(), null, 0.0, "ner");
    }

    /**
     * 推断实体类型
     */
    private String inferEntityType(String fieldCode) {
        if (fieldCode.startsWith("person")) return "PERSON";
        if (fieldCode.endsWith("date") || fieldCode.contains("time")) return "DATE";
        if (fieldCode.contains("address") || fieldCode.contains("place")) return "ADDRESS";
        if (fieldCode.contains("id")) return "ID_NUMBER";
        if (fieldCode.contains("amount") || fieldCode.contains("money")) return "MONEY";
        return "PERSON";
    }

    /**
     * 提取证据列表
     */
    private List<String> extractEvidenceList(String text) {
        List<String> evidence = new ArrayList<>();
        // 提取"1. xxx证据 2. xxx证据"模式
        Pattern p = Pattern.compile("\\d+[.、]\\s*([\\u4e00-\\u9fa5]+(?:证据|鉴定|笔录))");
        Matcher m = p.matcher(text);
        while (m.find()) {
            evidence.add(m.group(1));
        }
        return evidence;
    }

    /**
     * 降级到规则提取
     */
    private Map<String, Object> fallbackToRules(String text, List<String> fields) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (String field : fields) {
            String pattern = getDefaultPattern(field);
            if (pattern != null) {
                ExtractionResult er = extractByRegex(text, pattern, field);
                result.put(field, er.getValue());
            }
        }
        return result;
    }

    // ==================== LLM增强提取 ====================

    /**
     * 使用LLM提取复杂字段（如果LLM服务可用）
     */
    private Map<String, Object> extractWithLLM(String text, List<String> fields, DocumentTypeConfig config) {
        if (llmService == null) {
            log.warn("LLM服务未注入，跳过LLM提取");
            return fallbackToRules(text, fields);
        }

        try {
            // 构建法律文书专用Prompt
            String prompt = buildLegalPrompt(text, config, fields);
            return llmService.extract(text, prompt, fields);
        } catch (Exception e) {
            log.error("LLM提取失败，降级到规则引擎", e);
            return fallbackToRules(text, fields);
        }
    }

    /**
     * 构建法律文书提取Prompt
     */
    private String buildLegalPrompt(String text, DocumentTypeConfig config, List<String> fields) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("你是一位专业的检察业务助手，负责从法律文书中精确提取案卡信息。\n\n");
        prompt.append("文书类型：").append(config != null ? config.getDocName() : "法律文书").append("\n\n");
        prompt.append("文书内容：\n");
        prompt.append(text.length() > 3000 ? text.substring(0, 3000) + "..." : text).append("\n\n");

        prompt.append("请提取以下字段（JSON格式）：\n");
        for (String field : fields) {
            String description = getFieldDescription(field);
            prompt.append(String.format("- %s (%s)\n", field, description));
        }

        prompt.append("\n提取规则：\n");
        prompt.append("1. 严格基于文本提取，不做推测\n");
        prompt.append("2. 日期格式统一为 YYYY-MM-DD\n");
        prompt.append("3. 人名、地名、机构名保持原文\n");
        prompt.append("4. 数值保持数字格式，不含单位\n");
        prompt.append("5. 无法确定的字段返回 null\n");
        prompt.append("\n只返回JSON对象，不包含其他说明。\n");

        return prompt.toString();
    }

    /**
     * 获取字段描述
     */
    private String getFieldDescription(String fieldCode) {
        Map<String, String> descriptions = Map.ofEntries(
                Map.entry("basic_001", "案件名称"),
                Map.entry("basic_002", "案由"),
                Map.entry("person_001", "犯罪嫌疑人/被告人姓名"),
                Map.entry("person_002", "性别"),
                Map.entry("person_003", "出生日期"),
                Map.entry("person_004", "身份证号"),
                Map.entry("crime_001", "指控罪名"),
                Map.entry("crime_002", "犯罪时间"),
                Map.entry("crime_003", "犯罪地点")
        );
        return descriptions.getOrDefault(fieldCode, "请从文书中提取");
    }

    /**
     * 评估置信度
     */
    @Override
    public double evaluateConfidence(Object extraction, String method, String text) {
        if (extraction == null) {
            return 0.0;
        }

        double base = switch (method) {
            case "regex" -> 0.95;  // 正则确定性高
            case "ner" -> 0.85;    // NER模型较可靠
            case "llm" -> 0.80;    // LLM有一定不确定性
            case "inference" -> 0.75;
            default -> 0.70;
        };

        // 根据原文质量调整
        if (text.length() > 100) {
            base += 0.05;
        }

        return Math.min(base, 0.99);
    }
}
