package com.legal.government.service;

import com.legal.government.entity.DocumentTemplate;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;
import java.util.Map;

/**
 * 文书模板服务接口
 */
public interface DocumentTemplateService extends IService<DocumentTemplate> {
    
    /**
     * 根据类型获取模板列表
     */
    List<DocumentTemplate> getTemplatesByType(String templateType);
    
    /**
     * 获取启用的模板列表
     */
    List<DocumentTemplate> getActiveTemplates();
    
    /**
     * 根据模板代码获取模板
     */
    DocumentTemplate getTemplateByCode(String templateCode);
    
    /**
     * 获取模板变量列表
     */
    Map<String, Object> getTemplateVariables(String templateCode);
    
    /**
     * 使用模板生成文书内容
     * @param templateCode 模板代码
     * @param variables 变量值Map
     * @return 生成的文书内容
     */
    String generateDocument(String templateCode, Map<String, Object> variables);
    
    /**
     * 创建或更新模板
     */
    DocumentTemplate saveTemplate(DocumentTemplate template, Long userId, String userName);
    
    /**
     * 初始化默认模板
     */
    void initializeDefaultTemplates();
    
    /**
     * 获取模板分类列表
     */
    List<String> getTemplateCategories();
}
