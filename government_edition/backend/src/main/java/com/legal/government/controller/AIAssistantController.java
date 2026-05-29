package com.legal.government.controller;

import com.legal.government.common.Result;
import com.legal.government.service.AIAssistantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AI助手控制器
 */
@RestController
@RequestMapping("/api/ai-assistant")
public class AIAssistantController {

    @Autowired
    private AIAssistantService aiAssistantService;

    /**
     * 智能问答
     */
    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, Object> params) {
        String message = (String) params.get("message");
        Long userId = params.get("userId") != null ? Long.valueOf(params.get("userId").toString()) : null;
        Long caseId = params.get("caseId") != null ? Long.valueOf(params.get("caseId").toString()) : null;
        
        String response = aiAssistantService.chat(message, userId, caseId);
        return Result.success(response);
    }

    /**
     * 文档质量检查
     */
    @PostMapping("/check-quality")
    public Result<Map<String, Object>> checkDocumentQuality(
            @RequestParam Long documentId,
            @RequestParam Long caseId) {
        Map<String, Object> result = aiAssistantService.checkDocumentQuality(documentId, caseId);
        if ((Boolean) result.get("success")) {
            return Result.success(result);
        }
        return Result.error((String) result.get("message"));
    }

    /**
     * 获取相似案例
     */
    @PostMapping("/similar-cases")
    public Result<Map<String, Object>> getSimilarCases(@RequestBody Map<String, String> params) {
        String description = params.get("description");
        String caseType = params.get("caseType");
        int limit = params.containsKey("limit") ? Integer.parseInt(params.get("limit")) : 5;
        
        Map<String, Object> result = aiAssistantService.getSimilarCases(description, caseType, limit);
        return Result.success(result);
    }

    /**
     * 查询法律依据
     */
    @PostMapping("/legal-basis")
    public Result<Map<String, Object>> queryLegalBasis(@RequestBody Map<String, String> params) {
        String query = params.get("query");
        Map<String, Object> result = aiAssistantService.queryLegalBasis(query);
        return Result.success(result);
    }

    /**
     * 生成法律文书
     */
    @PostMapping("/generate-document")
    public Result<Map<String, Object>> generateDocument(@RequestBody Map<String, Object> params) {
        String documentType = (String) params.get("documentType");
        Map<String, Object> contentParams = (Map<String, Object>) params.get("content");
        
        Map<String, Object> result = aiAssistantService.generateDocument(documentType, contentParams);
        if ((Boolean) result.get("success")) {
            return Result.success(result);
        }
        return Result.error("文书生成失败");
    }

    /**
     * 分析案件
     */
    @PostMapping("/analyze-case")
    public Result<Map<String, Object>> analyzeCase(@RequestParam Long caseId) {
        Map<String, Object> result = aiAssistantService.analyzeCase(caseId);
        if ((Boolean) result.get("success")) {
            return Result.success(result);
        }
        return Result.error((String) result.get("message"));
    }

    /**
     * 生成学习路径
     */
    @PostMapping("/learning-path")
    public Result<Map<String, Object>> generateLearningPath(
            @RequestParam Long userId,
            @RequestParam(required = false, defaultValue = "全面提升") String goal) {
        Map<String, Object> result = aiAssistantService.generateLearningPath(userId, goal);
        return Result.success(result);
    }

    /**
     * 预测案件结果
     */
    @PostMapping("/predict-outcome")
    public Result<Map<String, Object>> predictCaseOutcome(@RequestParam Long caseId) {
        Map<String, Object> result = aiAssistantService.predictCaseOutcome(caseId);
        if ((Boolean) result.get("success")) {
            return Result.success(result);
        }
        return Result.error((String) result.get("message"));
    }
}
