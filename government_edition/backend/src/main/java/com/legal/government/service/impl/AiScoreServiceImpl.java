package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.AiScoreRecord;
import com.legal.government.entity.AiScoreDetail;
import com.legal.government.entity.AiScoreConfig;
import com.legal.government.entity.CaseInfo;
import com.legal.government.mapper.AiScoreRecordMapper;
import com.legal.government.mapper.AiScoreDetailMapper;
import com.legal.government.mapper.AiScoreConfigMapper;
import com.legal.government.mapper.CaseInfoMapper;
import com.legal.government.service.AiScoreService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI评分服务实现类
 */
@Service
public class AiScoreServiceImpl extends ServiceImpl<AiScoreRecordMapper, AiScoreRecord> implements AiScoreService {

    @Resource
    private AiScoreDetailMapper aiScoreDetailMapper;

    @Resource
    private AiScoreConfigMapper aiScoreConfigMapper;

    @Resource
    private CaseInfoMapper caseInfoMapper;

    // 默认权重配置
    private static final BigDecimal DEFAULT_ENTITY_WEIGHT = new BigDecimal("40.00");
    private static final BigDecimal DEFAULT_PROCEDURE_WEIGHT = new BigDecimal("35.00");
    private static final BigDecimal DEFAULT_DOCUMENT_WEIGHT = new BigDecimal("25.00");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiScoreRecord createScoreRecord(AiScoreRecord record) {
        if (record.getCreateTime() == null) {
            record.setCreateTime(LocalDateTime.now());
        }
        if (record.getAssessmentTime() == null) {
            record.setAssessmentTime(LocalDateTime.now());
        }
        if (record.getStatus() == null) {
            record.setStatus(AiScoreRecord.STATUS_COMPLETED);
        }
        if (record.getAssessmentType() == null) {
            record.setAssessmentType(AiScoreRecord.ASSESSMENT_TYPE_AUTO);
        }
        
        // 计算综合评分
        if (record.getTotalScore() == null && record.getEntityScore() != null) {
            BigDecimal total = calculateTotalScore(
                record.getEntityScore(),
                record.getProcedureScore() != null ? record.getProcedureScore() : BigDecimal.ZERO,
                record.getDocumentScore() != null ? record.getDocumentScore() : BigDecimal.ZERO,
                record.getEntityWeight() != null ? record.getEntityWeight() : DEFAULT_ENTITY_WEIGHT,
                record.getProcedureWeight() != null ? record.getProcedureWeight() : DEFAULT_PROCEDURE_WEIGHT,
                record.getDocumentWeight() != null ? record.getDocumentWeight() : DEFAULT_DOCUMENT_WEIGHT
            );
            record.setTotalScore(total);
            
            // 确定等级
            Map<String, String> levelInfo = determineScoreLevel(total);
            record.setScoreLevel(levelInfo.get("level"));
            record.setLevelText(levelInfo.get("levelText"));
        }

        this.save(record);
        return record;
    }

    @Override
    public AiScoreRecord getByCaseId(Long caseId) {
        QueryWrapper<AiScoreRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("case_id", caseId)
               .eq("deleted", 0)
               .orderByDesc("assessment_time")
               .last("LIMIT 1");
        return this.getOne(wrapper);
    }

    @Override
    public Map<String, Object> getScoreRecordDetail(Long id) {
        AiScoreRecord record = this.getById(id);
        if (record == null) {
            return null;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        
        // 获取评分明细
        List<AiScoreDetail> details = aiScoreDetailMapper.selectByScoreRecordId(id);
        
        // 按维度分组
        Map<String, List<AiScoreDetail>> detailsByDimension = details.stream()
            .collect(Collectors.groupingBy(AiScoreDetail::getDimension));
        result.put("details", details);
        result.put("detailsByDimension", detailsByDimension);
        
        // 获取配置信息
        List<AiScoreConfig> configs = aiScoreConfigMapper.selectDimensionConfigs();
        result.put("config", configs);

        return result;
    }

    @Override
    public IPage<AiScoreRecord> getPageList(Page<AiScoreRecord> page, Map<String, Object> conditions) {
        QueryWrapper<AiScoreRecord> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        
        if (conditions != null) {
            if (conditions.containsKey("caseNo") && conditions.get("caseNo") != null) {
                wrapper.like("case_no", conditions.get("caseNo"));
            }
            if (conditions.containsKey("handlerName") && conditions.get("handlerName") != null) {
                wrapper.like("handler_name", conditions.get("handlerName"));
            }
            if (conditions.containsKey("departmentId") && conditions.get("departmentId") != null) {
                wrapper.eq("department_id", conditions.get("departmentId"));
            }
            if (conditions.containsKey("scoreLevel") && conditions.get("scoreLevel") != null) {
                wrapper.eq("score_level", conditions.get("scoreLevel"));
            }
            if (conditions.containsKey("startTime") && conditions.get("startTime") != null) {
                wrapper.ge("assessment_time", conditions.get("startTime"));
            }
            if (conditions.containsKey("endTime") && conditions.get("endTime") != null) {
                wrapper.le("assessment_time", conditions.get("endTime"));
            }
        }
        
        wrapper.orderByDesc("assessment_time");
        return this.page(page, wrapper);
    }

    @Override
    public List<AiScoreRecord> getRecentRecords(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        return baseMapper.selectRecentRecords(limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiScoreRecord performAiScoring(Long caseId, Map<String, Object> scoringConfig) {
        // 获取案件信息
        CaseInfo caseInfo = caseInfoMapper.selectById(caseId);
        if (caseInfo == null) {
            throw new RuntimeException("案件不存在");
        }

        // 获取评分配置
        List<AiScoreConfig> configs = aiScoreConfigMapper.selectActiveConfigs();
        Map<String, BigDecimal> weights = new HashMap<>();
        
        for (AiScoreConfig config : configs) {
            if (AiScoreConfig.CONFIG_TYPE_DIMENSION.equals(config.getConfigType())) {
                weights.put(config.getDimension(), config.getWeight());
            }
        }

        // 如果没有配置，使用默认值
        BigDecimal entityWeight = weights.getOrDefault(AiScoreConfig.DIMENSION_ENTITY, DEFAULT_ENTITY_WEIGHT);
        BigDecimal procedureWeight = weights.getOrDefault(AiScoreConfig.DIMENSION_PROCEDURE, DEFAULT_PROCEDURE_WEIGHT);
        BigDecimal documentWeight = weights.getOrDefault(AiScoreConfig.DIMENSION_DOCUMENT, DEFAULT_DOCUMENT_WEIGHT);

        // 计算各维度评分（这里模拟AI评分，实际应调用AI服务）
        BigDecimal entityScore = calculateDimensionScore(caseId, AiScoreConfig.DIMENSION_ENTITY);
        BigDecimal procedureScore = calculateDimensionScore(caseId, AiScoreConfig.DIMENSION_PROCEDURE);
        BigDecimal documentScore = calculateDimensionScore(caseId, AiScoreConfig.DIMENSION_DOCUMENT);

        // 计算综合评分
        BigDecimal totalScore = calculateTotalScore(
            entityScore, procedureScore, documentScore,
            entityWeight, procedureWeight, documentWeight
        );

        // 确定等级
        Map<String, String> levelInfo = determineScoreLevel(totalScore);

        // 生成计算过程
        String calculationProcess = generateCalculationProcess(
            entityScore, procedureScore, documentScore,
            entityWeight, procedureWeight, documentWeight, totalScore
        );

        // 创建评分记录
        AiScoreRecord record = new AiScoreRecord();
        record.setCaseId(caseId);
        record.setCaseNo(caseInfo.getCaseNo());
        record.setCaseName(caseInfo.getCaseName());
        
        // 实体维度
        record.setEntityScore(entityScore);
        record.setEntityMaxScore(new BigDecimal("100"));
        record.setEntityWeight(entityWeight);
        
        // 程序维度
        record.setProcedureScore(procedureScore);
        record.setProcedureMaxScore(new BigDecimal("100"));
        record.setProcedureWeight(procedureWeight);
        
        // 文书维度
        record.setDocumentScore(documentScore);
        record.setDocumentMaxScore(new BigDecimal("100"));
        record.setDocumentWeight(documentWeight);
        
        // 综合评分
        record.setTotalScore(totalScore);
        record.setTotalMaxScore(new BigDecimal("100"));
        record.setScoreLevel(levelInfo.get("level"));
        record.setLevelText(levelInfo.get("levelText"));
        
        // 计算过程
        record.setCalculationProcess(calculationProcess);
        record.setAssessmentType(AiScoreRecord.ASSESSMENT_TYPE_AUTO);
        record.setAssessmentTime(LocalDateTime.now());
        record.setStatus(AiScoreRecord.STATUS_COMPLETED);
        
        // 案件基本信息
        record.setHandlerId(caseInfo.getHandlerId());
        record.setHandlerName(caseInfo.getHandlerName());
        record.setDepartmentId(caseInfo.getDepartmentId());
        record.setDepartmentName(caseInfo.getDepartmentName());
        record.setCaseCategory(caseInfo.getCaseCategory());
        record.setCaseType(caseInfo.getCaseType());

        this.save(record);
        return record;
    }

    @Override
    public BigDecimal calculateTotalScore(BigDecimal entityScore, BigDecimal procedureScore, BigDecimal documentScore,
                                         BigDecimal entityWeight, BigDecimal procedureWeight, BigDecimal documentWeight) {
        // 将权重从百分比转换为小数
        BigDecimal entityWeightDecimal = entityWeight.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        BigDecimal procedureWeightDecimal = procedureWeight.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        BigDecimal documentWeightDecimal = documentWeight.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);

        // 计算加权总分
        BigDecimal entityWeighted = entityScore.multiply(entityWeightDecimal).setScale(2, RoundingMode.HALF_UP);
        BigDecimal procedureWeighted = procedureScore.multiply(procedureWeightDecimal).setScale(2, RoundingMode.HALF_UP);
        BigDecimal documentWeighted = documentScore.multiply(documentWeightDecimal).setScale(2, RoundingMode.HALF_UP);

        return entityWeighted.add(procedureWeighted).add(documentWeighted).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public Map<String, String> determineScoreLevel(BigDecimal totalScore) {
        Map<String, String> result = new HashMap<>();
        if (totalScore.compareTo(new BigDecimal("90")) >= 0) {
            result.put("level", AiScoreRecord.LEVEL_EXCELLENT);
            result.put("levelText", AiScoreRecord.LEVEL_TEXT_EXCELLENT);
        } else if (totalScore.compareTo(new BigDecimal("80")) >= 0) {
            result.put("level", AiScoreRecord.LEVEL_GOOD);
            result.put("levelText", AiScoreRecord.LEVEL_TEXT_GOOD);
        } else if (totalScore.compareTo(new BigDecimal("70")) >= 0) {
            result.put("level", AiScoreRecord.LEVEL_QUALIFIED);
            result.put("levelText", AiScoreRecord.LEVEL_TEXT_QUALIFIED);
        } else {
            result.put("level", AiScoreRecord.LEVEL_UNQUALIFIED);
            result.put("levelText", AiScoreRecord.LEVEL_TEXT_UNQUALIFIED);
        }
        return result;
    }

    @Override
    public List<AiScoreConfig> getScoringConfig() {
        return aiScoreConfigMapper.selectActiveConfigs();
    }

    @Override
    public List<AiScoreDetail> getScoreDetails(Long scoreRecordId) {
        return aiScoreDetailMapper.selectByScoreRecordId(scoreRecordId);
    }

    @Override
    public List<AiScoreDetail> getScoreDetailsByDimension(Long scoreRecordId, String dimension) {
        return aiScoreDetailMapper.selectByScoreRecordIdAndDimension(scoreRecordId, dimension);
    }

    @Override
    public Map<String, Object> getDepartmentStatistics() {
        List<Map<String, Object>> stats = baseMapper.selectDepartmentStatistics();
        Map<String, Object> result = new HashMap<>();
        result.put("departments", stats);
        
        // 计算总体统计
        int totalCount = 0;
        BigDecimal totalAvgScore = BigDecimal.ZERO;
        int excellentCount = 0, goodCount = 0, qualifiedCount = 0, unqualifiedCount = 0;
        
        for (Map<String, Object> stat : stats) {
            totalCount += ((Number) stat.get("totalCount")).intValue();
            Object avgScoreObj = stat.get("avgScore");
            if (avgScoreObj != null) {
                totalAvgScore = totalAvgScore.add(new BigDecimal(avgScoreObj.toString()));
            }
            excellentCount += ((Number) stat.get("excellentCount")).intValue();
            goodCount += ((Number) stat.get("goodCount")).intValue();
            qualifiedCount += ((Number) stat.get("qualifiedCount")).intValue();
            unqualifiedCount += ((Number) stat.get("unqualifiedCount")).intValue();
        }
        
        if (totalCount > 0) {
            totalAvgScore = totalAvgScore.divide(new BigDecimal(totalCount), 2, RoundingMode.HALF_UP);
        }
        
        result.put("totalCount", totalCount);
        result.put("avgScore", totalAvgScore);
        result.put("excellentCount", excellentCount);
        result.put("goodCount", goodCount);
        result.put("qualifiedCount", qualifiedCount);
        result.put("unqualifiedCount", unqualifiedCount);
        result.put("qualificationRate", totalCount > 0 ? 
            new BigDecimal(excellentCount + goodCount + qualifiedCount)
                .divide(new BigDecimal(totalCount), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);

        return result;
    }

    @Override
    public List<Map<String, Object>> getHandlerStatistics() {
        return baseMapper.selectHandlerStatistics();
    }

    @Override
    public List<Map<String, Object>> getScoreTrend() {
        return baseMapper.selectMonthlyTrend();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitForReview(Long id, Long reviewerId, String reviewerName) {
        AiScoreRecord record = this.getById(id);
        if (record == null) {
            return false;
        }
        record.setReviewerId(reviewerId);
        record.setReviewerName(reviewerName);
        record.setReviewStatus(AiScoreRecord.REVIEW_STATUS_PENDING);
        return this.updateById(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reviewScoreRecord(Long id, String reviewStatus, String reviewRemark) {
        AiScoreRecord record = this.getById(id);
        if (record == null) {
            return false;
        }
        record.setReviewStatus(reviewStatus);
        record.setReviewRemark(reviewRemark);
        record.setReviewTime(LocalDateTime.now());
        return this.updateById(record);
    }

    @Override
    public Map<String, Object> getCalculationProcess(Long id) {
        AiScoreRecord record = this.getById(id);
        if (record == null) {
            return null;
        }

        Map<String, Object> process = new HashMap<>();
        
        // 各维度得分
        process.put("entityScore", record.getEntityScore());
        process.put("procedureScore", record.getProcedureScore());
        process.put("documentScore", record.getDocumentScore());
        
        // 权重
        process.put("entityWeight", record.getEntityWeight());
        process.put("procedureWeight", record.getProcedureWeight());
        process.put("documentWeight", record.getDocumentWeight());
        
        // 计算过程
        BigDecimal entityWeightDecimal = record.getEntityWeight().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        BigDecimal procedureWeightDecimal = record.getProcedureWeight().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        BigDecimal documentWeightDecimal = record.getDocumentWeight().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        
        Map<String, Object> steps = new LinkedHashMap<>();
        
        // 步骤1：实体维度计算
        Map<String, Object> entityStep = new LinkedHashMap<>();
        entityStep.put("dimension", "实体维度");
        entityStep.put("rawScore", record.getEntityScore());
        entityStep.put("weight", record.getEntityWeight());
        entityStep.put("weightDecimal", entityWeightDecimal);
        entityStep.put("weightedScore", record.getEntityScore().multiply(entityWeightDecimal).setScale(2, RoundingMode.HALF_UP));
        entityStep.put("formula", record.getEntityScore() + " × " + entityWeightDecimal + " = " + 
            record.getEntityScore().multiply(entityWeightDecimal).setScale(2, RoundingMode.HALF_UP));
        steps.put("step1_entity", entityStep);
        
        // 步骤2：程序维度计算
        Map<String, Object> procedureStep = new LinkedHashMap<>();
        procedureStep.put("dimension", "程序维度");
        procedureStep.put("rawScore", record.getProcedureScore());
        procedureStep.put("weight", record.getProcedureWeight());
        procedureStep.put("weightDecimal", procedureWeightDecimal);
        procedureStep.put("weightedScore", record.getProcedureScore().multiply(procedureWeightDecimal).setScale(2, RoundingMode.HALF_UP));
        procedureStep.put("formula", record.getProcedureScore() + " × " + procedureWeightDecimal + " = " + 
            record.getProcedureScore().multiply(procedureWeightDecimal).setScale(2, RoundingMode.HALF_UP));
        steps.put("step2_procedure", procedureStep);
        
        // 步骤3：文书维度计算
        Map<String, Object> documentStep = new LinkedHashMap<>();
        documentStep.put("dimension", "文书维度");
        documentStep.put("rawScore", record.getDocumentScore());
        documentStep.put("weight", record.getDocumentWeight());
        documentStep.put("weightDecimal", documentWeightDecimal);
        documentStep.put("weightedScore", record.getDocumentScore().multiply(documentWeightDecimal).setScale(2, RoundingMode.HALF_UP));
        documentStep.put("formula", record.getDocumentScore() + " × " + documentWeightDecimal + " = " + 
            record.getDocumentScore().multiply(documentWeightDecimal).setScale(2, RoundingMode.HALF_UP));
        steps.put("step3_document", documentStep);
        
        process.put("steps", steps);
        
        // 最终公式
        BigDecimal entityWeighted = record.getEntityScore().multiply(entityWeightDecimal).setScale(2, RoundingMode.HALF_UP);
        BigDecimal procedureWeighted = record.getProcedureScore().multiply(procedureWeightDecimal).setScale(2, RoundingMode.HALF_UP);
        BigDecimal documentWeighted = record.getDocumentScore().multiply(documentWeightDecimal).setScale(2, RoundingMode.HALF_UP);
        
        String finalFormula = record.getEntityScore() + "×" + entityWeightDecimal + " + " +
            record.getProcedureScore() + "×" + procedureWeightDecimal + " + " +
            record.getDocumentScore() + "×" + documentWeightDecimal + " = " +
            entityWeighted + " + " + procedureWeighted + " + " + documentWeighted + " = " + record.getTotalScore();
        
        process.put("finalFormula", finalFormula);
        process.put("totalScore", record.getTotalScore());
        process.put("scoreLevel", record.getScoreLevel());
        process.put("levelText", record.getLevelText());

        return process;
    }

    @Override
    public List<AiScoreRecord> getScoreExamples() {
        // 获取各等级的代表案例
        List<AiScoreRecord> examples = new ArrayList<>();
        
        // 优秀案例
        QueryWrapper<AiScoreRecord> excellentWrapper = new QueryWrapper<>();
        excellentWrapper.eq("score_level", AiScoreRecord.LEVEL_EXCELLENT)
                         .eq("deleted", 0)
                         .orderByDesc("total_score")
                         .last("LIMIT 1");
        AiScoreRecord excellent = this.getOne(excellentWrapper);
        if (excellent != null) {
            examples.add(excellent);
        }
        
        // 良好案例
        QueryWrapper<AiScoreRecord> goodWrapper = new QueryWrapper<>();
        goodWrapper.eq("score_level", AiScoreRecord.LEVEL_GOOD)
                   .eq("deleted", 0)
                   .orderByDesc("total_score")
                   .last("LIMIT 1");
        AiScoreRecord good = this.getOne(goodWrapper);
        if (good != null) {
            examples.add(good);
        }
        
        // 合格案例
        QueryWrapper<AiScoreRecord> qualifiedWrapper = new QueryWrapper<>();
        qualifiedWrapper.eq("score_level", AiScoreRecord.LEVEL_QUALIFIED)
                        .eq("deleted", 0)
                        .orderByDesc("total_score")
                        .last("LIMIT 1");
        AiScoreRecord qualified = this.getOne(qualifiedWrapper);
        if (qualified != null) {
            examples.add(qualified);
        }
        
        return examples;
    }

    @Override
    public Map<String, Object> getDimensionDetail(Long id, String dimension) {
        AiScoreRecord record = this.getById(id);
        if (record == null) {
            return null;
        }

        Map<String, Object> detail = new HashMap<>();
        
        // 根据维度设置对应分数
        if (AiScoreConfig.DIMENSION_ENTITY.equals(dimension)) {
            detail.put("dimension", "实体维度");
            detail.put("dimensionCode", AiScoreConfig.DIMENSION_ENTITY);
            detail.put("score", record.getEntityScore());
            detail.put("maxScore", record.getEntityMaxScore());
            detail.put("weight", record.getEntityWeight());
            detail.put("scoreRate", record.getEntityScore()
                .divide(record.getEntityMaxScore(), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP));
        } else if (AiScoreConfig.DIMENSION_PROCEDURE.equals(dimension)) {
            detail.put("dimension", "程序维度");
            detail.put("dimensionCode", AiScoreConfig.DIMENSION_PROCEDURE);
            detail.put("score", record.getProcedureScore());
            detail.put("maxScore", record.getProcedureMaxScore());
            detail.put("weight", record.getProcedureWeight());
            detail.put("scoreRate", record.getProcedureScore()
                .divide(record.getProcedureMaxScore(), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP));
        } else if (AiScoreConfig.DIMENSION_DOCUMENT.equals(dimension)) {
            detail.put("dimension", "文书维度");
            detail.put("dimensionCode", AiScoreConfig.DIMENSION_DOCUMENT);
            detail.put("score", record.getDocumentScore());
            detail.put("maxScore", record.getDocumentMaxScore());
            detail.put("weight", record.getDocumentWeight());
            detail.put("scoreRate", record.getDocumentScore()
                .divide(record.getDocumentMaxScore(), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP));
        }

        // 获取明细
        List<AiScoreDetail> details = aiScoreDetailMapper.selectByScoreRecordIdAndDimension(id, dimension);
        detail.put("details", details);

        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchReview(List<Long> ids, String reviewStatus) {
        return baseMapper.batchUpdateReviewStatus(ids, reviewStatus) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteScoreRecord(Long id) {
        return this.removeById(id);
    }

    @Override
    public Map<String, Object> exportScoreReport(Long id) {
        Map<String, Object> detail = getScoreRecordDetail(id);
        if (detail == null) {
            return null;
        }

        AiScoreRecord record = (AiScoreRecord) detail.get("record");
        Map<String, Object> report = new HashMap<>();
        
        report.put("caseInfo", Map.of(
            "caseNo", record.getCaseNo() != null ? record.getCaseNo() : "",
            "caseName", record.getCaseName() != null ? record.getCaseName() : "",
            "handlerName", record.getHandlerName() != null ? record.getHandlerName() : "",
            "departmentName", record.getDepartmentName() != null ? record.getDepartmentName() : "",
            "assessmentTime", record.getAssessmentTime() != null ? record.getAssessmentTime().toString() : ""
        ));
        
        report.put("scores", Map.of(
            "entity", Map.of(
                "score", record.getEntityScore(),
                "maxScore", record.getEntityMaxScore(),
                "weight", record.getEntityWeight()
            ),
            "procedure", Map.of(
                "score", record.getProcedureScore(),
                "maxScore", record.getProcedureMaxScore(),
                "weight", record.getProcedureWeight()
            ),
            "document", Map.of(
                "score", record.getDocumentScore(),
                "maxScore", record.getDocumentMaxScore(),
                "weight", record.getDocumentWeight()
            ),
            "total", Map.of(
                "score", record.getTotalScore(),
                "maxScore", record.getTotalMaxScore(),
                "level", record.getScoreLevel(),
                "levelText", record.getLevelText()
            )
        ));
        
        report.put("calculationProcess", getCalculationProcess(id));
        
        return report;
    }

    // ========== 私有辅助方法 ==========

    /**
     * 计算维度评分（模拟AI评分，实际应调用AI服务）
     */
    private BigDecimal calculateDimensionScore(Long caseId, String dimension) {
        // 这里是模拟评分，实际应该根据案件数据和AI模型计算
        // 根据案件ID生成一个稳定的随机分数，便于测试
        Random random = new Random(caseId + dimension.hashCode());
        
        // 根据维度设置不同的分数范围
        BigDecimal baseScore;
        if (AiScoreConfig.DIMENSION_ENTITY.equals(dimension)) {
            baseScore = new BigDecimal("85"); // 实体维度基准分
        } else if (AiScoreConfig.DIMENSION_PROCEDURE.equals(dimension)) {
            baseScore = new BigDecimal("82"); // 程序维度基准分
        } else {
            baseScore = new BigDecimal("88"); // 文书维度基准分
        }
        
        // 在基准分附近浮动
        int variance = random.nextInt(20) - 5; // -5 到 +15
        BigDecimal score = baseScore.add(new BigDecimal(variance));
        
        // 确保分数在 0-100 之间
        if (score.compareTo(BigDecimal.ZERO) < 0) {
            score = BigDecimal.ZERO;
        } else if (score.compareTo(new BigDecimal("100")) > 0) {
            score = new BigDecimal("100");
        }
        
        return score.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 生成计算过程描述
     */
    private String generateCalculationProcess(BigDecimal entityScore, BigDecimal procedureScore, BigDecimal documentScore,
                                             BigDecimal entityWeight, BigDecimal procedureWeight, BigDecimal documentWeight,
                                             BigDecimal totalScore) {
        Map<String, Object> process = new LinkedHashMap<>();
        
        List<Map<String, Object>> steps = new ArrayList<>();
        
        Map<String, Object> entityStep = new LinkedHashMap<>();
        entityStep.put("dimension", "实体维度");
        entityStep.put("rawScore", entityScore);
        entityStep.put("weight", entityWeight);
        BigDecimal entityWeighted = entityScore.multiply(entityWeight.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        entityStep.put("weightedScore", entityWeighted.setScale(2, RoundingMode.HALF_UP));
        steps.add(entityStep);
        
        Map<String, Object> procedureStep = new LinkedHashMap<>();
        procedureStep.put("dimension", "程序维度");
        procedureStep.put("rawScore", procedureScore);
        procedureStep.put("weight", procedureWeight);
        BigDecimal procedureWeighted = procedureScore.multiply(procedureWeight.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        procedureStep.put("weightedScore", procedureWeighted.setScale(2, RoundingMode.HALF_UP));
        steps.add(procedureStep);
        
        Map<String, Object> documentStep = new LinkedHashMap<>();
        documentStep.put("dimension", "文书维度");
        documentStep.put("rawScore", documentScore);
        documentStep.put("weight", documentWeight);
        BigDecimal documentWeighted = documentScore.multiply(documentWeight.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        documentStep.put("weightedScore", documentWeighted.setScale(2, RoundingMode.HALF_UP));
        steps.add(documentStep);
        
        process.put("steps", steps);
        
        String formula = entityScore + "×" + entityWeight.divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP) + " + " +
            procedureScore + "×" + procedureWeight.divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP) + " + " +
            documentScore + "×" + documentWeight.divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP) + " = " +
            entityWeighted.setScale(2, RoundingMode.HALF_UP) + " + " +
            procedureWeighted.setScale(2, RoundingMode.HALF_UP) + " + " +
            documentWeighted.setScale(2, RoundingMode.HALF_UP) + " = " + totalScore;
        process.put("formula", formula);
        process.put("totalScore", totalScore);

        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.writeValueAsString(process);
        } catch (Exception e) {
            return formula;
        }
    }
}
