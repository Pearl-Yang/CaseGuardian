package com.legal.government.controller;

import com.legal.government.entity.CaseDocument;
import com.legal.government.entity.DocumentTemplate;
import com.legal.government.service.CaseDocumentService;
import com.legal.government.service.DocumentTemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文书自动生成控制器
 */
@RestController
@RequestMapping("/api/document-auto")
public class DocumentAutoGenerateController {

    private static final Logger log = LoggerFactory.getLogger(DocumentAutoGenerateController.class);

    @Autowired
    private DocumentTemplateService templateService;

    @Autowired
    private CaseDocumentService caseDocumentService;

    /**
     * 获取文书模板列表
     */
    @GetMapping("/templates")
    public Result<List<DocumentTemplate>> getTemplates(
            @RequestParam(required = false) String templateType,
            @RequestParam(required = false) String category) {
        
        List<DocumentTemplate> templates;
        if (templateType != null && !templateType.isEmpty()) {
            templates = templateService.getTemplatesByType(templateType);
        } else {
            templates = templateService.getActiveTemplates();
        }
        
        return Result.success(templates);
    }

    /**
     * 获取模板详情
     */
    @GetMapping("/templates/{templateCode}")
    public Result<DocumentTemplate> getTemplate(@PathVariable String templateCode) {
        DocumentTemplate template = templateService.getTemplateByCode(templateCode);
        if (template == null) {
            return Result.fail("模板不存在");
        }
        return Result.success(template);
    }

    /**
     * 获取模板变量定义
     */
    @GetMapping("/templates/{templateCode}/variables")
    public Result<Map<String, Object>> getTemplateVariables(@PathVariable String templateCode) {
        DocumentTemplate template = templateService.getTemplateByCode(templateCode);
        if (template == null) {
            return Result.fail("模板不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("templateCode", templateCode);
        result.put("templateName", template.getTemplateName());
        result.put("variables", template.getVariables());
        result.put("description", template.getDescription());
        
        return Result.success(result);
    }

    /**
     * 预览生成的文书（不保存）
     */
    @PostMapping("/preview")
    public Result<Map<String, Object>> previewDocument(@RequestBody GenerateRequest request) {
        try {
            if (request.getTemplateCode() == null || request.getTemplateCode().isEmpty()) {
                return Result.fail("模板代码不能为空");
            }
            if (request.getVariables() == null) {
                return Result.fail("变量数据不能为空");
            }

            // 使用模板生成文书
            String content = templateService.generateDocument(
                    request.getTemplateCode(), 
                    request.getVariables()
            );

            Map<String, Object> result = new HashMap<>();
            result.put("content", content);
            result.put("templateCode", request.getTemplateCode());
            result.put("generatedAt", System.currentTimeMillis());

            return Result.success(result);
        } catch (Exception e) {
            log.error("文书预览生成失败", e);
            return Result.fail("文书预览生成失败: " + e.getMessage());
        }
    }

    /**
     * 生成文书并保存
     */
    @PostMapping("/generate")
    public Result<Map<String, Object>> generateDocument(@RequestBody GenerateAndSaveRequest request) {
        try {
            if (request.getCaseId() == null) {
                return Result.fail("案件ID不能为空");
            }
            if (request.getTemplateCode() == null || request.getTemplateCode().isEmpty()) {
                return Result.fail("模板代码不能为空");
            }

            // 获取模板信息
            DocumentTemplate template = templateService.getTemplateByCode(request.getTemplateCode());
            if (template == null) {
                return Result.fail("模板不存在");
            }

            // 生成文书内容
            String content = templateService.generateDocument(
                    request.getTemplateCode(), 
                    request.getVariables()
            );

            // 创建文书记录
            CaseDocument document = caseDocumentService.createDocument(
                    request.getCaseId(),
                    template.getTemplateType(),
                    template.getTemplateName(),
                    content,
                    request.getUserId(),
                    request.getUserName()
            );

            Map<String, Object> result = new HashMap<>();
            result.put("documentId", document.getId());
            result.put("documentName", document.getDocumentName());
            result.put("documentType", document.getDocumentType());
            result.put("content", content);
            result.put("generatedAt", System.currentTimeMillis());

            return Result.success(result);
        } catch (Exception e) {
            log.error("文书生成失败", e);
            return Result.fail("文书生成失败: " + e.getMessage());
        }
    }

    /**
     * 获取模板分类列表
     */
    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        List<String> categories = templateService.getTemplateCategories();
        return Result.success(categories);
    }

    /**
     * 根据案件ID获取推荐模板
     */
    @GetMapping("/templates/recommended/{caseId}")
    public Result<List<DocumentTemplate>> getRecommendedTemplates(@PathVariable Long caseId) {
        // TODO: 根据案件类型推荐相关模板
        // 目前返回所有启用的模板
        List<DocumentTemplate> templates = templateService.getActiveTemplates();
        return Result.success(templates);
    }

    /**
     * 从案件数据填充模板变量
     */
    @GetMapping("/fill-variables/{caseId}")
    public Result<Map<String, Object>> fillVariables(
            @PathVariable Long caseId,
            @RequestParam String templateCode) {
        try {
            DocumentTemplate template = templateService.getTemplateByCode(templateCode);
            if (template == null) {
                return Result.fail("模板不存在");
            }

            // TODO: 从案件数据中提取相关信息填充变量
            Map<String, Object> variables = new HashMap<>();
            
            // 占位：后续从CaseInfo服务获取数据填充
            variables.put("_caseId", caseId);
            variables.put("_templateCode", templateCode);

            return Result.success(variables);
        } catch (Exception e) {
            log.error("填充变量失败", e);
            return Result.fail("填充变量失败: " + e.getMessage());
        }
    }

    /**
     * 保存模板
     */
    @PostMapping("/templates/save")
    public Result<DocumentTemplate> saveTemplate(
            @RequestBody DocumentTemplate template,
            @RequestParam(required = false, defaultValue = "1") Long userId,
            @RequestParam(required = false, defaultValue = "系统") String userName) {
        try {
            DocumentTemplate saved = templateService.saveTemplate(template, userId, userName);
            return Result.success(saved);
        } catch (Exception e) {
            log.error("保存模板失败", e);
            return Result.fail("保存模板失败: " + e.getMessage());
        }
    }

    /**
     * 初始化默认模板
     */
    @PostMapping("/templates/init")
    public Result<String> initDefaultTemplates() {
        try {
            templateService.initializeDefaultTemplates();
            return Result.success("默认模板初始化完成");
        } catch (Exception e) {
            log.error("初始化默认模板失败", e);
            return Result.fail("初始化失败: " + e.getMessage());
        }
    }

    // ==================== 请求/响应类 ====================

    /**
     * 文书预览请求
     */
    public static class GenerateRequest {
        private String templateCode;
        private Map<String, Object> variables;

        public String getTemplateCode() { return templateCode; }
        public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
        public Map<String, Object> getVariables() { return variables; }
        public void setVariables(Map<String, Object> variables) { this.variables = variables; }
    }

    /**
     * 文书生成并保存请求
     */
    public static class GenerateAndSaveRequest {
        private Long caseId;
        private String templateCode;
        private Map<String, Object> variables;
        private Long userId;
        private String userName;

        public Long getCaseId() { return caseId; }
        public void setCaseId(Long caseId) { this.caseId = caseId; }
        public String getTemplateCode() { return templateCode; }
        public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
        public Map<String, Object> getVariables() { return variables; }
        public void setVariables(Map<String, Object> variables) { this.variables = variables; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }
    }

    /**
     * 通用结果类
     */
    public static class Result<T> {
        private boolean success;
        private String message;
        private T data;

        public static <T> Result<T> success(T data) {
            Result<T> result = new Result<>();
            result.setSuccess(true);
            result.setData(data);
            return result;
        }

        public static <T> Result<T> fail(String message) {
            Result<T> result = new Result<>();
            result.setSuccess(false);
            result.setMessage(message);
            return result;
        }

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
    }
}
