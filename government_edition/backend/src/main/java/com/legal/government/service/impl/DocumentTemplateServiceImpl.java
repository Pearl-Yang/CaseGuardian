package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.DocumentTemplate;
import com.legal.government.mapper.DocumentTemplateMapper;
import com.legal.government.service.DocumentTemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 文书模板服务实现
 */
@Service
public class DocumentTemplateServiceImpl extends ServiceImpl<DocumentTemplateMapper, DocumentTemplate> 
        implements DocumentTemplateService {

    private static final Logger log = LoggerFactory.getLogger(DocumentTemplateServiceImpl.class);

    @Autowired
    private DocumentTemplateMapper templateMapper;

    @Override
    public List<DocumentTemplate> getTemplatesByType(String templateType) {
        LambdaQueryWrapper<DocumentTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentTemplate::getTemplateType, templateType)
               .eq(DocumentTemplate::getStatus, DocumentTemplate.STATUS_ACTIVE)
               .orderByAsc(DocumentTemplate::getSortOrder);
        return templateMapper.selectList(wrapper);
    }

    @Override
    public List<DocumentTemplate> getActiveTemplates() {
        LambdaQueryWrapper<DocumentTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentTemplate::getStatus, DocumentTemplate.STATUS_ACTIVE)
               .orderByAsc(DocumentTemplate::getCategory)
               .orderByAsc(DocumentTemplate::getSortOrder);
        return templateMapper.selectList(wrapper);
    }

    @Override
    public DocumentTemplate getTemplateByCode(String templateCode) {
        LambdaQueryWrapper<DocumentTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumentTemplate::getTemplateCode, templateCode)
               .eq(DocumentTemplate::getStatus, DocumentTemplate.STATUS_ACTIVE);
        return templateMapper.selectOne(wrapper);
    }

    @Override
    public Map<String, Object> getTemplateVariables(String templateCode) {
        DocumentTemplate template = getTemplateByCode(templateCode);
        if (template == null || template.getVariables() == null) {
            return new HashMap<>();
        }
        
        try {
            // 解析JSON格式的变量定义
            return parseVariables(template.getVariables());
        } catch (Exception e) {
            log.error("解析模板变量失败: templateCode={}", templateCode, e);
            return new HashMap<>();
        }
    }

    @Override
    public String generateDocument(String templateCode, Map<String, Object> variables) {
        DocumentTemplate template = getTemplateByCode(templateCode);
        if (template == null) {
            throw new IllegalArgumentException("模板不存在: " + templateCode);
        }

        String content = template.getContent();
        if (content == null || content.isEmpty()) {
            return "";
        }

        // 替换所有变量
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            Object value = entry.getValue();
            String replacement = value != null ? value.toString() : "";
            content = content.replace(placeholder, replacement);
        }

        return content;
    }

    @Override
    @Transactional
    public DocumentTemplate saveTemplate(DocumentTemplate template, Long userId, String userName) {
        if (template.getId() == null) {
            // 新增
            template.setCreateUserId(userId);
            template.setCreateUserName(userName);
            template.setCreateTime(LocalDateTime.now());
            template.setStatus(DocumentTemplate.STATUS_ACTIVE);
            template.setVersion(1);
            templateMapper.insert(template);
        } else {
            // 更新
            template.setUpdateTime(LocalDateTime.now());
            templateMapper.updateById(template);
        }
        return template;
    }

    @Override
    @Transactional
    public void initializeDefaultTemplates() {
        // 检查是否已存在模板
        long count = templateMapper.selectCount(null);
        if (count > 0) {
            log.info("模板已存在，跳过初始化");
            return;
        }

        log.info("开始初始化默认文书模板...");

        // 1. 起诉书模板
        initIndictmentTemplate();
        
        // 2. 不起诉决定书模板
        initNoProsecutionDecisionTemplate();
        
        // 3. 起诉意见书模板
        initProsecutionOpinionTemplate();
        
        // 4. 批准逮捕决定书模板
        initArrestWarrantTemplate();
        
        // 5. 审查报告模板
        initReviewReportTemplate();

        log.info("默认文书模板初始化完成");
    }

    @Override
    public List<String> getTemplateCategories() {
        LambdaQueryWrapper<DocumentTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(DocumentTemplate::getCategory)
               .eq(DocumentTemplate::getStatus, DocumentTemplate.STATUS_ACTIVE)
               .groupBy(DocumentTemplate::getCategory);
        List<DocumentTemplate> templates = templateMapper.selectList(wrapper);
        List<String> categories = new ArrayList<>();
        for (DocumentTemplate t : templates) {
            if (t.getCategory() != null) {
                categories.add(t.getCategory());
            }
        }
        return categories;
    }

    /**
     * 初始化起诉书模板
     * 基于最高人民检察院《人民检察院刑事诉讼法律文书格式样本（2020年版）》
     */
    private void initIndictmentTemplate() {
        DocumentTemplate template = new DocumentTemplate();
        template.setTemplateCode("INDICTMENT_2020");
        template.setTemplateName("刑事起诉书（标准版）");
        template.setTemplateType(DocumentTemplate.TYPE_INDICTMENT);
        template.setCategory("刑事检察");
        template.setDescription("基于最高人民检察院《人民检察院刑事诉讼法律文书格式样本（2020年版）》的刑事起诉书模板");
        template.setIsDefault(true);
        template.setSortOrder(1);
        
        String content = getIndictmentTemplateContent();
        template.setContent(content);
        
        String variables = getIndictmentVariables();
        template.setVariables(variables);
        
        template.setCreateUserId(1L);
        template.setCreateUserName("系统");
        template.setCreateTime(LocalDateTime.now());
        template.setStatus(DocumentTemplate.STATUS_ACTIVE);
        template.setVersion(1);
        
        templateMapper.insert(template);
        log.info("起诉书模板初始化完成");
    }

    /**
     * 起诉书模板内容
     * 严格按照最高检格式样本格式
     */
    private String getIndictmentTemplateContent() {
        return """
{{检察院名称}}

起 诉 书

{{文号}}

被告单位{{被告单位名称}}，组织机构代码{{组织机构代码}}，住所地{{被告单位住所地}}，法定代表人{{法定代表人姓名}}。

诉讼代表人{{诉讼代表人姓名}}，{{诉讼代表人性别}}，{{出生年月日}}出生，{{民族}}族，{{文化程度}}文化，原{{被告单位职务}}。

被告人{{被告人姓名}}，{{被告人性别}}，{{出生年月日}}出生，公民身份号码{{身份证号码}}，{{民族}}族，{{文化程度}}文化，{{职业}}，{{住址}}。{{前科信息}}
        被告人{{被告人姓名}}{{强制措施信息}}。

本案由{{侦查机关}}侦查终结，以被告人{{被告人姓名}}涉嫌{{罪名}}罪，于{{移送日期}}向本院移送起诉。本院受理后{{告知情况}}，依法讯问了被告人，听取了{{听取意见对象}}的意见，审查了全部案件材料。{{适用程序}}。

经依法审查查明：

{{案件事实}}

{{证据段落}}

{{犯罪事实段落}}

本院认为，{{法律评价}}。{{量刑情节}}。{{认罪认罚情况}}。根据《中华人民共和国刑事诉讼法》第一百七十六条的规定，提起公诉，请依法判处。

此致

{{受理法院}}人民法院

{{签发年月日}}

附件：
1.{{被告人羁押地点}}
2.案卷材料和证据{{卷宗册数}}册
3.《认罪认罚具结书》{{具结书份数}}份{{量刑建议书附件}}

检察官：{{检察官姓名}}{{检察官助理信息}}

{{签发年月日}}
""";
    }

    /**
     * 起诉书模板变量定义
     */
    private String getIndictmentVariables() {
        return """
{
  "sections": [
    {
      "name": "首部信息",
      "variables": [
        {"code": "检察院名称", "name": "检察院名称", "type": "text", "required": true, "example": "江苏省某某市某某区人民检察院"},
        {"code": "文号", "name": "文号", "type": "text", "required": true, "example": "某某检某某刑诉〔2024〕1号"},
        {"code": "案件来源", "name": "案件来源", "type": "section", "children": [
          {"code": "侦查机关", "name": "侦查机关", "type": "text", "required": true},
          {"code": "移送日期", "name": "移送日期", "type": "date", "required": true}
        ]}
      ]
    },
    {
      "name": "被告单位信息",
      "variables": [
        {"code": "被告单位名称", "name": "被告单位名称", "type": "text", "required": false},
        {"code": "组织机构代码", "name": "组织机构代码", "type": "text", "required": false},
        {"code": "被告单位住所地", "name": "住所地", "type": "text", "required": false},
        {"code": "法定代表人姓名", "name": "法定代表人", "type": "text", "required": false},
        {"code": "诉讼代表人姓名", "name": "诉讼代表人", "type": "text", "required": false},
        {"code": "诉讼代表人性别", "name": "性别", "type": "select", "options": ["男", "女"], "required": false},
        {"code": "诉讼代表人出生日期", "name": "出生日期", "type": "date", "required": false},
        {"code": "民族", "name": "民族", "type": "text", "required": false},
        {"code": "文化程度", "name": "文化程度", "type": "select", "options": ["小学", "初中", "高中", "中专", "大专", "本科", "硕士", "博士"], "required": false},
        {"code": "被告单位职务", "name": "原职务", "type": "text", "required": false}
      ]
    },
    {
      "name": "被告人信息",
      "variables": [
        {"code": "被告人姓名", "name": "姓名", "type": "text", "required": true, "example": "张三"},
        {"code": "被告人性别", "name": "性别", "type": "select", "options": ["男", "女"], "required": true},
        {"code": "出生年月日", "name": "出生日期", "type": "date", "required": true},
        {"code": "身份证号码", "name": "身份证号", "type": "text", "required": true},
        {"code": "民族", "name": "民族", "type": "text", "required": true, "example": "汉族"},
        {"code": "文化程度", "name": "文化程度", "type": "select", "options": ["文盲", "小学", "初中", "高中", "中专", "大专", "本科", "硕士", "博士"], "required": true},
        {"code": "职业", "name": "职业", "type": "text", "required": false},
        {"code": "住址", "name": "住址", "type": "text", "required": true},
        {"code": "前科信息", "name": "前科", "type": "textarea", "required": false, "example": "被告人张三曾因犯盗窃罪，于2020年1月被某某人民法院判处有期徒刑一年，缓刑一年。"},
        {"code": "强制措施信息", "name": "强制措施", "type": "textarea", "required": true, "example": "因涉嫌{{罪名}}罪，于{{拘留日期}}被{{公安局}}刑事拘留，{{逮捕日期}}经本院以涉嫌{{罪名}}罪决定逮捕，同日由该局执行逮捕。"}
      ]
    },
    {
      "name": "案件程序信息",
      "variables": [
        {"code": "告知情况", "name": "权利告知", "type": "text", "required": true, "default": "已告知被告单位和被告人有权委托辩护人和认罪认罚可能导致的法律后果"},
        {"code": "听取意见对象", "name": "听取意见", "type": "text", "required": true, "default": "被告单位及其值班律师、被告人及其辩护人"},
        {"code": "适用程序", "name": "适用程序", "type": "select", "options": ["", "被告单位和被告人同意本案适用简易程序审理。", "被告单位和被告人同意本案适用普通程序审理。"], "required": false}
      ]
    },
    {
      "name": "案件事实",
      "variables": [
        {"code": "案件事实", "name": "案件事实", "type": "textarea", "required": true, "multiline": true, "height": 300, "description": "围绕犯罪构成要件叙写，包括：时间、地点、经过、手段、动机、目的、危害后果等要素"}
      ]
    },
    {
      "name": "证据",
      "variables": [
        {"code": "证据段落", "name": "证据列举", "type": "textarea", "required": true, "multiline": true, "description": "证据名称列举"}
      ]
    },
    {
      "name": "法律评价",
      "variables": [
        {"code": "罪名", "name": "指控罪名", "type": "text", "required": true, "example": "盗窃"},
        {"code": "犯罪事实", "name": "犯罪事实描述", "type": "textarea", "required": true, "example": "被告人张三以非法占有为目的，多次入户盗窃他人财物，共计人民币5万元，数额特别巨大，其行为已触犯《中华人民共和国刑法》第二百六十四条的规定，犯罪事实清楚，证据确实、充分，应当以盗窃罪追究其刑事责任。"}
      ]
    },
    {
      "name": "量刑情节",
      "variables": [
        {"code": "量刑情节", "name": "量刑情节", "type": "textarea", "required": false, "description": "自首、立功、坦白、退赔等法定/酌定量刑情节"},
        {"code": "认罪认罚情况", "name": "认罪认罚", "type": "textarea", "required": false, "default": "被告人张三对指控的犯罪事实和证据没有异议，并自愿认罪认罚。"}
      ]
    },
    {
      "name": "尾部信息",
      "variables": [
        {"code": "受理法院", "name": "受理法院", "type": "text", "required": true, "example": "江苏省某某市某某区人民法院"},
        {"code": "签发年月日", "name": "签发日期", "type": "date", "required": true},
        {"code": "被告人羁押地点", "name": "羁押地点", "type": "text", "required": false, "example": "被告人张三现羁押于某某看守所"},
        {"code": "卷宗册数", "name": "卷宗册数", "type": "number", "required": false, "example": "8"},
        {"code": "具结书份数", "name": "具结书份数", "type": "number", "required": false, "default": "1"},
        {"code": "量刑建议书附件", "name": "量刑建议书", "type": "text", "required": false, "example": "\\n4.《量刑建议书》1份"},
        {"code": "检察官姓名", "name": "检察官", "type": "text", "required": true},
        {"code": "检察官助理信息", "name": "检察官助理", "type": "text", "required": false, "example": "\\n检察官助理：李四"}
      ]
    }
  ]
}
""";
    }

    /**
     * 初始化不起诉决定书模板
     */
    private void initNoProsecutionDecisionTemplate() {
        DocumentTemplate template = new DocumentTemplate();
        template.setTemplateCode("NO_PROSECUTION_DECISION");
        template.setTemplateName("不起诉决定书");
        template.setTemplateType(DocumentTemplate.TYPE_DECISION);
        template.setCategory("刑事检察");
        template.setDescription("不起诉决定书模板，适用于法定不起诉、酌定不起诉、证据不足不起诉等情形");
        template.setIsDefault(true);
        template.setSortOrder(2);
        
        template.setContent(getNoProsecutionDecisionContent());
        template.setVariables(getNoProsecutionDecisionVariables());
        
        template.setCreateUserId(1L);
        template.setCreateUserName("系统");
        template.setCreateTime(LocalDateTime.now());
        template.setStatus(DocumentTemplate.STATUS_ACTIVE);
        template.setVersion(1);
        
        templateMapper.insert(template);
        log.info("不起诉决定书模板初始化完成");
    }

    private String getNoProsecutionDecisionContent() {
        return """
{{检察院名称}}

不起诉决定书

{{文号}}

被不起诉人{{被不起诉人姓名}}，{{性别}}，{{出生年月日}}出生，公民身份号码{{身份证号码}}，{{民族}}族，{{文化程度}}文化，{{职业}}，住{{住址}}。{{前科信息}}
{{强制措施信息}}。

辩护人{{辩护人姓名}}，{{辩护人单位}}。

本案由{{侦查机关}}侦查终结，以被不起诉人{{被不起诉人姓名}}涉嫌{{罪名}}罪，于{{移送日期}}向本院移送起诉。

经本院依法审查查明：

{{案件事实}}

本院认为，{{不起诉理由}}。根据《中华人民共和国刑事诉讼法》第一百七十七条第一款的规定，决定对{{被不起诉人姓名}}不起诉。

被不起诉人如不服本决定，可以自收到本决定书后七日以内向本院申诉。

{{被害人申诉权利}}

{{没收保证金附件}}

{{涉案财物处理附件}}

{{签发年月日}}

检察官：{{检察官姓名}}

{{检察院名称}}
{{签发年月日}}
""";
    }

    private String getNoProsecutionDecisionVariables() {
        return """
{
  "sections": [
    {"name": "基本信息", "variables": [
      {"code": "检察院名称", "name": "检察院名称", "type": "text", "required": true},
      {"code": "文号", "name": "文号", "type": "text", "required": true},
      {"code": "侦查机关", "name": "侦查机关", "type": "text", "required": true},
      {"code": "移送日期", "name": "移送日期", "type": "date", "required": true}
    ]},
    {"name": "被不起诉人信息", "variables": [
      {"code": "被不起诉人姓名", "name": "姓名", "type": "text", "required": true},
      {"code": "性别", "name": "性别", "type": "select", "options": ["男", "女"], "required": true},
      {"code": "出生年月日", "name": "出生日期", "type": "date", "required": true},
      {"code": "身份证号码", "name": "身份证号", "type": "text", "required": true},
      {"code": "民族", "name": "民族", "type": "text", "required": true},
      {"code": "文化程度", "name": "文化程度", "type": "select", "options": ["文盲", "小学", "初中", "高中", "中专", "大专", "本科", "硕士", "博士"], "required": true},
      {"code": "职业", "name": "职业", "type": "text", "required": false},
      {"code": "住址", "name": "住址", "type": "text", "required": true},
      {"code": "前科信息", "name": "前科", "type": "textarea", "required": false},
      {"code": "强制措施信息", "name": "强制措施", "type": "textarea", "required": false}
    ]},
    {"name": "辩护人信息", "variables": [
      {"code": "辩护人姓名", "name": "辩护人", "type": "text", "required": false},
      {"code": "辩护人单位", "name": "所属单位", "type": "text", "required": false}
    ]},
    {"name": "案件事实与理由", "variables": [
      {"code": "罪名", "name": "涉嫌罪名", "type": "text", "required": true},
      {"code": "案件事实", "name": "案件事实", "type": "textarea", "required": true, "multiline": true},
      {"code": "不起诉理由", "name": "不起诉理由", "type": "select", "options": [
        "被不起诉人实施了《中华人民共和国刑法》第十五条规定的行为，犯罪情节轻微，具有悔罪表现，不需要判处刑罚",
        "被不起诉人的行为情节显著轻微、危害不大，不认为是犯罪",
        "经补充侦查仍然证据不足，不符合起诉条件"
      ], "required": true}
    ]},
    {"name": "权利告知", "variables": [
      {"code": "被害人申诉权利", "name": "被害人申诉权利", "type": "textarea", "required": false, "default": "被害人如果不服本决定，可以自收到本决定书后七日以内向上一级人民检察院申诉，请求提起公诉。"}
    ]},
    {"name": "附件", "variables": [
      {"code": "没收保证金附件", "name": "没收保证金", "type": "textarea", "required": false},
      {"code": "涉案财物处理附件", "name": "涉案财物处理", "type": "textarea", "required": false}
    ]},
    {"name": "签章", "variables": [
      {"code": "签发年月日", "name": "签发日期", "type": "date", "required": true},
      {"code": "检察官姓名", "name": "检察官", "type": "text", "required": true}
    ]}
  ]
}
""";
    }

    /**
     * 初始化起诉意见书模板
     */
    private void initProsecutionOpinionTemplate() {
        DocumentTemplate template = new DocumentTemplate();
        template.setTemplateCode("PROSECUTION_OPINION");
        template.setTemplateName("起诉意见书");
        template.setTemplateType(DocumentTemplate.TYPE_OPINION);
        template.setCategory("刑事侦查");
        template.setDescription("公安机关使用的起诉意见书模板");
        template.setIsDefault(true);
        template.setSortOrder(3);
        
        template.setContent(getProsecutionOpinionContent());
        template.setVariables(getProsecutionOpinionVariables());
        
        template.setCreateUserId(1L);
        template.setCreateUserName("系统");
        template.setCreateTime(LocalDateTime.now());
        template.setStatus(DocumentTemplate.STATUS_ACTIVE);
        template.setVersion(1);
        
        templateMapper.insert(template);
        log.info("起诉意见书模板初始化完成");
    }

    private String getProsecutionOpinionContent() {
        return """
{{公安局名称}}

起诉意见书

{{文号}}

犯罪嫌疑人{{犯罪嫌疑人姓名}}，{{性别}}，{{出生年月日}}出生，身份证号码{{身份证号码}}，{{民族}}族，{{文化程度}}文化，{{职业}}，{{户籍所在地}}。{{前科信息}}
{{强制措施信息}}。

被害人{{被害人姓名}}，{{性别}}，{{出生年月日}}出生，{{被害人住址}}。

辩护人{{辩护人姓名}}，{{辩护人单位}}。

本案由{{案件来源}}，经依法侦查完毕，现查明：

一、犯罪事实

{{犯罪事实}}

{{多起犯罪事实}}

二、认定上述事实的证据如下

{{证据清单}}

综上所述，犯罪嫌疑人{{犯罪嫌疑人姓名}}的行为已触犯《中华人民共和国刑法》第{{刑法条款}}条之规定，涉嫌{{罪名}}罪。根据《中华人民共和国刑事诉讼法》第一百六十二条的规定，现将本案移送审查起诉，请依法提起公诉。

{{涉案财物处理}}

{{认罪认罚情况}}

{{签发年月日}}

附：
1. 本案卷宗{{卷宗册数}}册
2. 证据清单{{证据清单份数}}份
3. 涉案赃物{{赃物处理}}{{视听资料附件}}

{{公安局名称}}
{{签发年月日}}
（印）
""";
    }

    private String getProsecutionOpinionVariables() {
        return """
{
  "sections": [
    {"name": "基本信息", "variables": [
      {"code": "公安局名称", "name": "公安局名称", "type": "text", "required": true},
      {"code": "文号", "name": "文号", "type": "text", "required": true},
      {"code": "案件来源", "name": "案件来源", "type": "text", "required": true}
    ]},
    {"name": "犯罪嫌疑人信息", "variables": [
      {"code": "犯罪嫌疑人姓名", "name": "姓名", "type": "text", "required": true},
      {"code": "性别", "name": "性别", "type": "select", "options": ["男", "女"], "required": true},
      {"code": "出生年月日", "name": "出生日期", "type": "date", "required": true},
      {"code": "身份证号码", "name": "身份证号", "type": "text", "required": true},
      {"code": "民族", "name": "民族", "type": "text", "required": true},
      {"code": "文化程度", "name": "文化程度", "type": "select", "options": ["文盲", "小学", "初中", "高中", "中专", "大专", "本科", "硕士", "博士"], "required": true},
      {"code": "职业", "name": "职业", "type": "text", "required": false},
      {"code": "户籍所在地", "name": "户籍地", "type": "text", "required": true},
      {"code": "前科信息", "name": "前科", "type": "textarea", "required": false},
      {"code": "强制措施信息", "name": "强制措施", "type": "textarea", "required": true}
    ]},
    {"name": "被害人信息", "variables": [
      {"code": "被害人姓名", "name": "姓名", "type": "text", "required": false},
      {"code": "性别", "name": "性别", "type": "select", "options": ["男", "女"], "required": false},
      {"code": "出生年月日", "name": "出生日期", "type": "date", "required": false},
      {"code": "被害人住址", "name": "住址", "type": "text", "required": false}
    ]},
    {"name": "辩护人信息", "variables": [
      {"code": "辩护人姓名", "name": "辩护人", "type": "text", "required": false},
      {"code": "辩护人单位", "name": "所属单位", "type": "text", "required": false}
    ]},
    {"name": "犯罪事实", "variables": [
      {"code": "罪名", "name": "罪名", "type": "text", "required": true},
      {"code": "刑法条款", "name": "刑法条款", "type": "text", "required": true},
      {"code": "犯罪事实", "name": "犯罪事实", "type": "textarea", "required": true, "multiline": true, "height": 200},
      {"code": "多起犯罪事实", "name": "多起事实", "type": "textarea", "required": false, "multiline": true}
    ]},
    {"name": "证据", "variables": [
      {"code": "证据清单", "name": "证据清单", "type": "textarea", "required": true, "multiline": true}
    ]},
    {"name": "其他信息", "variables": [
      {"code": "涉案财物处理", "name": "涉案财物", "type": "textarea", "required": false},
      {"code": "认罪认罚情况", "name": "认罪认罚", "type": "textarea", "required": false},
      {"code": "卷宗册数", "name": "卷宗册数", "type": "number", "required": false},
      {"code": "证据清单份数", "name": "证据清单份数", "type": "number", "required": false},
      {"code": "赃物处理", "name": "赃物处理", "type": "text", "required": false},
      {"code": "视听资料附件", "name": "视听资料", "type": "text", "required": false}
    ]},
    {"name": "签章", "variables": [
      {"code": "签发年月日", "name": "签发日期", "type": "date", "required": true}
    ]}
  ]
}
""";
    }

    /**
     * 初始化批准逮捕决定书模板
     */
    private void initArrestWarrantTemplate() {
        DocumentTemplate template = new DocumentTemplate();
        template.setTemplateCode("ARREST_WARRANT");
        template.setTemplateName("批准逮捕决定书");
        template.setTemplateType(DocumentTemplate.TYPE_ARREST);
        template.setCategory("刑事检察");
        template.setDescription("检察院批准逮捕决定书模板");
        template.setIsDefault(true);
        template.setSortOrder(4);
        
        template.setContent(getArrestWarrantContent());
        template.setVariables(getArrestWarrantVariables());
        
        template.setCreateUserId(1L);
        template.setCreateUserName("系统");
        template.setCreateTime(LocalDateTime.now());
        template.setStatus(DocumentTemplate.STATUS_ACTIVE);
        template.setVersion(1);
        
        templateMapper.insert(template);
        log.info("批准逮捕决定书模板初始化完成");
    }

    private String getArrestWarrantContent() {
        return """
{{检察院名称}}

批准逮捕决定书

{{文号}}

{{公安局名称}}：

{{申请机关}}于{{申请日期}}提请批准逮捕的{{犯罪嫌疑人姓名}}涉嫌{{罪名}}罪一案，经本院审查，认为{{批准逮捕理由}}。

根据《中华人民共和国刑事诉讼法》第八十九条、第九十条的规定，本院批准逮捕{{犯罪嫌疑人姓名}}。

{{补充证据要求}}

{{签发年月日}}

检察官：{{检察官姓名}}

{{检察院名称}}
{{签发年月日}}
（印）
""";
    }

    private String getArrestWarrantVariables() {
        return """
{
  "sections": [
    {"name": "基本信息", "variables": [
      {"code": "检察院名称", "name": "检察院名称", "type": "text", "required": true},
      {"code": "文号", "name": "文号", "type": "text", "required": true},
      {"code": "公安局名称", "name": "公安局名称", "type": "text", "required": true}
    ]},
    {"name": "案件信息", "variables": [
      {"code": "申请机关", "name": "申请机关", "type": "text", "required": true},
      {"code": "申请日期", "name": "申请日期", "type": "date", "required": true},
      {"code": "犯罪嫌疑人姓名", "name": "犯罪嫌疑人", "type": "text", "required": true},
      {"code": "罪名", "name": "涉嫌罪名", "type": "text", "required": true},
      {"code": "批准逮捕理由", "name": "批准理由", "type": "textarea", "required": true, "description": "说明有证据证明有犯罪事实，可能判处有期徒刑以上刑罚，有逮捕必要"}
    ]},
    {"name": "补充要求", "variables": [
      {"code": "补充证据要求", "name": "补充证据", "type": "textarea", "required": false}
    ]},
    {"name": "签章", "variables": [
      {"code": "签发年月日", "name": "签发日期", "type": "date", "required": true},
      {"code": "检察官姓名", "name": "检察官", "type": "text", "required": true}
    ]}
  ]
}
""";
    }

    /**
     * 初始化审查报告模板
     */
    private void initReviewReportTemplate() {
        DocumentTemplate template = new DocumentTemplate();
        template.setTemplateCode("REVIEW_REPORT");
        template.setTemplateName("审查报告");
        template.setTemplateType(DocumentTemplate.TYPE_REVIEW);
        template.setCategory("刑事检察");
        template.setDescription("案件审查报告模板");
        template.setIsDefault(true);
        template.setSortOrder(5);
        
        template.setContent(getReviewReportContent());
        template.setVariables(getReviewReportVariables());
        
        template.setCreateUserId(1L);
        template.setCreateUserName("系统");
        template.setCreateTime(LocalDateTime.now());
        template.setStatus(DocumentTemplate.STATUS_ACTIVE);
        template.setVersion(1);
        
        templateMapper.insert(template);
        log.info("审查报告模板初始化完成");
    }

    private String getReviewReportContent() {
        return """
{{检察院名称}}

审查报告

案号：{{案号}}

一、犯罪嫌疑人及其他诉讼参与人的基本情况

{{诉讼参与人信息}}

二、案件的由来和侦破经过

{{案件由来}}

三、认定的事实和证据

（一）认定的事实

{{认定事实}}

（二）认定事实的证据

{{证据目录}}

四、需要说明的问题

{{其他问题}}

五、审查意见

{{审查意见}}

六、量刑建议

{{量刑建议}}

承办人：{{承办人}}
{{承办日期}}
""";
    }

    private String getReviewReportVariables() {
        return """
{
  "sections": [
    {"name": "基本信息", "variables": [
      {"code": "检察院名称", "name": "检察院名称", "type": "text", "required": true},
      {"code": "案号", "name": "案号", "type": "text", "required": true}
    ]},
    {"name": "诉讼参与人", "variables": [
      {"code": "诉讼参与人信息", "name": "参与人信息", "type": "textarea", "required": true, "multiline": true}
    ]},
    {"name": "案件情况", "variables": [
      {"code": "案件由来", "name": "案件由来", "type": "textarea", "required": true, "multiline": true},
      {"code": "认定事实", "name": "认定事实", "type": "textarea", "required": true, "multiline": true, "height": 300},
      {"code": "证据目录", "name": "证据目录", "type": "textarea", "required": true, "multiline": true}
    ]},
    {"name": "审查意见", "variables": [
      {"code": "其他问题", "name": "其他问题", "type": "textarea", "required": false},
      {"code": "审查意见", "name": "审查意见", "type": "textarea", "required": true, "multiline": true},
      {"code": "量刑建议", "name": "量刑建议", "type": "textarea", "required": false}
    ]},
    {"name": "签章", "variables": [
      {"code": "承办人", "name": "承办人", "type": "text", "required": true},
      {"code": "承办日期", "name": "承办日期", "type": "date", "required": true}
    ]}
  ]
}
""";
    }

    /**
     * 解析变量定义JSON
     */
    private Map<String, Object> parseVariables(String variablesJson) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 简化解析：实际生产环境应使用Jackson或Gson
            // 这里返回一个占位符Map
            result.put("templateCode", "parsed");
            result.put("rawJson", variablesJson);
        } catch (Exception e) {
            log.error("变量JSON解析失败", e);
        }
        return result;
    }
}
