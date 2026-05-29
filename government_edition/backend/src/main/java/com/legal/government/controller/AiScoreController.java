package com.legal.government.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.common.Result;
import com.legal.government.entity.AiScoreRecord;
import com.legal.government.entity.AiScoreDetail;
import com.legal.government.entity.AiScoreConfig;
import com.legal.government.service.AiScoreService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI评分控制器
 * 提供AI评分记录、评分计算、评分详情等接口
 */
@RestController
@RequestMapping("/ai-score")
@CrossOrigin
public class AiScoreController {

    @Resource
    private AiScoreService aiScoreService;

    /**
     * 获取评分记录分页列表
     */
    @GetMapping("/list")
    public ResponseEntity<Result<Map<String, Object>>> getScoreList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String caseNo,
            @RequestParam(required = false) String handlerName,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String scoreLevel,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {

        Page<AiScoreRecord> pageParam = new Page<>(page, pageSize);
        
        Map<String, Object> conditions = new HashMap<>();
        if (caseNo != null && !caseNo.isEmpty()) {
            conditions.put("caseNo", caseNo);
        }
        if (handlerName != null && !handlerName.isEmpty()) {
            conditions.put("handlerName", handlerName);
        }
        if (departmentId != null) {
            conditions.put("departmentId", departmentId);
        }
        if (scoreLevel != null && !scoreLevel.isEmpty()) {
            conditions.put("scoreLevel", scoreLevel);
        }
        if (startTime != null && !startTime.isEmpty()) {
            conditions.put("startTime", LocalDateTime.parse(startTime + "T00:00:00"));
        }
        if (endTime != null && !endTime.isEmpty()) {
            conditions.put("endTime", LocalDateTime.parse(endTime + "T23:59:59"));
        }

        IPage<AiScoreRecord> result = aiScoreService.getPageList(pageParam, conditions);

        Map<String, Object> response = new HashMap<>();
        response.put("list", result.getRecords());
        response.put("total", result.getTotal());
        response.put("page", result.getCurrent());
        response.put("pageSize", result.getSize());
        response.put("pages", result.getPages());

        return ResponseEntity.ok(Result.success("查询成功", response));
    }

    /**
     * 获取评分记录详情
     */
    @GetMapping("/detail/{id}")
    public ResponseEntity<Result<Map<String, Object>>> getScoreDetail(@PathVariable Long id) {
        Map<String, Object> detail = aiScoreService.getScoreRecordDetail(id);
        if (detail == null) {
            return ResponseEntity.ok(Result.error("评分记录不存在"));
        }
        return ResponseEntity.ok(Result.success("查询成功", detail));
    }

    /**
     * 根据案件ID获取评分记录
     */
    @GetMapping("/case/{caseId}")
    public ResponseEntity<Result<AiScoreRecord>> getScoreByCaseId(@PathVariable Long caseId) {
        AiScoreRecord record = aiScoreService.getByCaseId(caseId);
        if (record == null) {
            return ResponseEntity.ok(Result.error("该案件暂无评分记录"));
        }
        return ResponseEntity.ok(Result.success("查询成功", record));
    }

    /**
     * 获取评分配置
     */
    @GetMapping("/config")
    public ResponseEntity<Result<List<AiScoreConfig>>> getScoringConfig() {
        List<AiScoreConfig> configs = aiScoreService.getScoringConfig();
        return ResponseEntity.ok(Result.success("查询成功", configs));
    }

    /**
     * 执行AI评分
     */
    @PostMapping("/scoring")
    public ResponseEntity<Result<AiScoreRecord>> performScoring(@RequestBody Map<String, Object> request) {
        Long caseId = Long.valueOf(request.get("caseId").toString());
        
        Map<String, Object> scoringConfig = new HashMap<>();
        if (request.containsKey("entityWeight")) {
            scoringConfig.put("entityWeight", new BigDecimal(request.get("entityWeight").toString()));
        }
        if (request.containsKey("procedureWeight")) {
            scoringConfig.put("procedureWeight", new BigDecimal(request.get("procedureWeight").toString()));
        }
        if (request.containsKey("documentWeight")) {
            scoringConfig.put("documentWeight", new BigDecimal(request.get("documentWeight").toString()));
        }

        try {
            AiScoreRecord record = aiScoreService.performAiScoring(caseId, scoringConfig);
            return ResponseEntity.ok(Result.success("AI评分完成", record));
        } catch (Exception e) {
            return ResponseEntity.ok(Result.error("评分失败：" + e.getMessage()));
        }
    }

    /**
     * 获取评分计算过程
     */
    @GetMapping("/calculation/{id}")
    public ResponseEntity<Result<Map<String, Object>>> getCalculationProcess(@PathVariable Long id) {
        Map<String, Object> process = aiScoreService.getCalculationProcess(id);
        if (process == null) {
            return ResponseEntity.ok(Result.error("评分记录不存在"));
        }
        return ResponseEntity.ok(Result.success("查询成功", process));
    }

    /**
     * 获取维度评分详情
     */
    @GetMapping("/dimension/{id}")
    public ResponseEntity<Result<Map<String, Object>>> getDimensionDetail(
            @PathVariable Long id,
            @RequestParam String dimension) {
        Map<String, Object> detail = aiScoreService.getDimensionDetail(id, dimension);
        if (detail == null) {
            return ResponseEntity.ok(Result.error("评分记录不存在"));
        }
        return ResponseEntity.ok(Result.success("查询成功", detail));
    }

    /**
     * 获取评分明细
     */
    @GetMapping("/details/{id}")
    public ResponseEntity<Result<List<AiScoreDetail>>> getScoreDetails(@PathVariable Long id) {
        List<AiScoreDetail> details = aiScoreService.getScoreDetails(id);
        return ResponseEntity.ok(Result.success("查询成功", details));
    }

    /**
     * 获取评分实例（各等级代表案例）
     */
    @GetMapping("/examples")
    public ResponseEntity<Result<List<AiScoreRecord>>> getScoreExamples() {
        List<AiScoreRecord> examples = aiScoreService.getScoreExamples();
        return ResponseEntity.ok(Result.success("查询成功", examples));
    }

    /**
     * 获取最近评分记录
     */
    @GetMapping("/recent")
    public ResponseEntity<Result<List<AiScoreRecord>>> getRecentRecords(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<AiScoreRecord> records = aiScoreService.getRecentRecords(limit);
        return ResponseEntity.ok(Result.success("查询成功", records));
    }

    /**
     * 获取部门评分统计
     */
    @GetMapping("/statistics/department")
    public ResponseEntity<Result<Map<String, Object>>> getDepartmentStatistics() {
        Map<String, Object> statistics = aiScoreService.getDepartmentStatistics();
        return ResponseEntity.ok(Result.success("查询成功", statistics));
    }

    /**
     * 获取承办人评分统计
     */
    @GetMapping("/statistics/handler")
    public ResponseEntity<Result<List<Map<String, Object>>>> getHandlerStatistics() {
        List<Map<String, Object>> statistics = aiScoreService.getHandlerStatistics();
        return ResponseEntity.ok(Result.success("查询成功", statistics));
    }

    /**
     * 获取评分趋势
     */
    @GetMapping("/statistics/trend")
    public ResponseEntity<Result<List<Map<String, Object>>>> getScoreTrend() {
        List<Map<String, Object>> trend = aiScoreService.getScoreTrend();
        return ResponseEntity.ok(Result.success("查询成功", trend));
    }

    /**
     * 提交审核
     */
    @PostMapping("/submit-review/{id}")
    public ResponseEntity<Result<Boolean>> submitForReview(
            @PathVariable Long id,
            @RequestParam Long reviewerId,
            @RequestParam String reviewerName) {
        boolean success = aiScoreService.submitForReview(id, reviewerId, reviewerName);
        if (success) {
            return ResponseEntity.ok(Result.success("提交审核成功", true));
        }
        return ResponseEntity.ok(Result.error("提交审核失败"));
    }

    /**
     * 审核评分记录
     */
    @PostMapping("/review/{id}")
    public ResponseEntity<Result<Boolean>> reviewScoreRecord(
            @PathVariable Long id,
            @RequestParam String reviewStatus,
            @RequestParam(required = false) String reviewRemark) {
        boolean success = aiScoreService.reviewScoreRecord(id, reviewStatus, reviewRemark);
        if (success) {
            return ResponseEntity.ok(Result.success("审核操作成功", true));
        }
        return ResponseEntity.ok(Result.error("审核操作失败"));
    }

    /**
     * 批量审核
     */
    @PostMapping("/batch-review")
    public ResponseEntity<Result<Boolean>> batchReview(
            @RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) request.get("ids");
        String reviewStatus = request.get("reviewStatus").toString();
        
        boolean success = aiScoreService.batchReview(ids, reviewStatus);
        if (success) {
            return ResponseEntity.ok(Result.success("批量审核成功", true));
        }
        return ResponseEntity.ok(Result.error("批量审核失败"));
    }

    /**
     * 删除评分记录
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Boolean>> deleteScoreRecord(@PathVariable Long id) {
        boolean success = aiScoreService.deleteScoreRecord(id);
        if (success) {
            return ResponseEntity.ok(Result.success("删除成功", true));
        }
        return ResponseEntity.ok(Result.error("删除失败"));
    }

    /**
     * 导出评分报告
     */
    @GetMapping("/export/{id}")
    public ResponseEntity<Result<Map<String, Object>>> exportScoreReport(@PathVariable Long id) {
        Map<String, Object> report = aiScoreService.exportScoreReport(id);
        if (report == null) {
            return ResponseEntity.ok(Result.error("评分记录不存在"));
        }
        return ResponseEntity.ok(Result.success("导出成功", report));
    }

    /**
     * 获取评分计算公式说明
     */
    @GetMapping("/formula")
    public ResponseEntity<Result<Map<String, Object>>> getFormulaExplanation() {
        Map<String, Object> formula = new HashMap<>();
        
        // 公式说明
        formula.put("description", "综合评分采用加权平均法计算，三个维度分别为：实体维度、程序维度、文书维度");
        
        // 各维度信息
        List<Map<String, Object>> dimensions = new java.util.ArrayList<>();
        
        Map<String, Object> entity = new HashMap<>();
        entity.put("code", "ENTITY");
        entity.put("name", "实体维度");
        entity.put("weight", 40);
        entity.put("description", "评查案件事实认定、法律适用、证据采信等方面");
        entity.put("items", List.of("事实认定准确性", "法律适用正确性", "证据采信规范性", "裁判结果合理性"));
        dimensions.add(entity);
        
        Map<String, Object> procedure = new HashMap<>();
        procedure.put("code", "PROCEDURE");
        procedure.put("name", "程序维度");
        procedure.put("weight", 35);
        procedure.put("description", "评查办案程序是否合法、规范、及时");
        procedure.put("items", List.of("程序合法性", "期限合规性", "审批程序规范性", "文书送达及时性"));
        dimensions.add(procedure);
        
        Map<String, Object> document = new HashMap<>();
        document.put("code", "DOCUMENT");
        document.put("name", "文书维度");
        document.put("weight", 25);
        document.put("description", "评查法律文书质量、规范性、完整性");
        document.put("items", List.of("文书格式规范性", "内容完整准确性", "法律用语规范性", "文书归档完整性"));
        dimensions.add(document);
        
        formula.put("dimensions", dimensions);
        
        // 计算公式
        formula.put("formula", "总分 = 实体得分 × 0.40 + 程序得分 × 0.35 + 文书得分 × 0.25");
        formula.put("formulaDetail", "总分 = Σ(各维度得分 × 该维度权重)");
        
        // 等级划分
        List<Map<String, Object>> levels = new java.util.ArrayList<>();
        
        Map<String, Object> excellent = new HashMap<>();
        excellent.put("level", "EXCELLENT");
        excellent.put("text", "优秀");
        excellent.put("range", "总分 ≥ 90分");
        excellent.put("color", "#67c23a");
        levels.add(excellent);
        
        Map<String, Object> good = new HashMap<>();
        good.put("level", "GOOD");
        good.put("text", "良好");
        good.put("range", "80分 ≤ 总分 < 90分");
        good.put("color", "#409eff");
        levels.add(good);
        
        Map<String, Object> qualified = new HashMap<>();
        qualified.put("level", "QUALIFIED");
        qualified.put("text", "合格");
        qualified.put("range", "70分 ≤ 总分 < 80分");
        qualified.put("color", "#e6a23c");
        levels.add(qualified);
        
        Map<String, Object> unqualified = new HashMap<>();
        unqualified.put("level", "UNQUALIFIED");
        unqualified.put("text", "不合格");
        unqualified.put("range", "总分 < 70分");
        unqualified.put("color", "#f56c6c");
        levels.add(unqualified);
        
        formula.put("levels", levels);
        
        // 计算示例
        Map<String, Object> example = new HashMap<>();
        example.put("entityScore", 95);
        example.put("procedureScore", 92);
        example.put("documentScore", 96);
        example.put("calculation", "95×0.40 + 92×0.35 + 96×0.25 = 38.00 + 32.20 + 24.00 = 94.20");
        example.put("totalScore", 94.20);
        example.put("level", "EXCELLENT");
        example.put("levelText", "优秀");
        formula.put("example", example);
        
        return ResponseEntity.ok(Result.success("查询成功", formula));
    }
}
