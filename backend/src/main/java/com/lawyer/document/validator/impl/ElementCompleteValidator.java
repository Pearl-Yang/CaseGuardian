package com.lawyer.document.validator.impl;

import com.lawyer.document.entity.DocumentInfo;
import com.lawyer.document.entity.ValidationRuleConfig;
import com.lawyer.document.mapper.ValidationRuleConfigMapper;
import com.lawyer.document.validator.DocumentValidator;
import com.lawyer.document.validator.result.ValidationIssue;
import com.lawyer.document.validator.result.ValidationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 要素完整性校验器
 * 
 * 检查文书是否包含所有法定必备要素
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ElementCompleteValidator implements DocumentValidator {

    private static final String VALIDATION_TYPE = "ELEMENT_COMPLETE";
    private static final String VALIDATION_TYPE_NAME = "要素完整性校验";

    // 起诉书必备要素
    private static final List<String> INDICTMENT_ELEMENTS = Arrays.asList(
            "被告", "犯罪", "证据", "认定", "起诉", "检察院"
    );

    // 审查报告必备要素
    private static final List<String> REVIEW_REPORT_ELEMENTS = Arrays.asList(
            "案件", "审查", "事实", "证据", "法律", "意见"
    );

    // 检察建议必备要素
    private static final List<String> PROSECUTION_SUGGESTION_ELEMENTS = Arrays.asList(
            "检察建议", "问题", "建议", "依据"
    );

    // 权利告知要素
    private static final List<String> RIGHTS_NOTIFICATION_ELEMENTS = Arrays.asList(
            "权利", "申诉", "上诉", "期限"
    );

    private final ValidationRuleConfigMapper ruleConfigMapper;

    @Override
    public String getCode() {
        return "ELEMENT_COMPLETE_VALIDATOR";
    }

    @Override
    public String getName() {
        return "要素完整性校验器";
    }

    @Override
    public String getValidationType() {
        return VALIDATION_TYPE;
    }

    @Override
    public int getPriority() {
        return 40;
    }

    @Override
    public ValidationResult validate(DocumentInfo document, ValidationContext context) {
        long startTime = System.currentTimeMillis();
        List<ValidationIssue> issues = new ArrayList<>();

        List<ValidationRuleConfig> rules = ruleConfigMapper.selectByTypeAndLevel(
                VALIDATION_TYPE, null, 1);

        String content = document.getDocumentContent();
        if (!StringUtils.hasText(content)) {
            return buildResult(document, issues, startTime);
        }

        String plainText = stripHtml(content).toLowerCase();
        String docType = document.getDocumentType();

        // 根据文书类型校验必备要素
        issues.addAll(validateTypeSpecificElements(plainText, document, rules, docType));

        // 校验权利告知要素
        issues.addAll(validateRightsNotification(plainText, document, rules));

        // 校验证据说明要素
        issues.addAll(validateEvidenceDescription(plainText, document, rules));

        // 校验监督事项要素（如果是监督类文书）
        issues.addAll(validateSupervisionMatter(plainText, document, rules, docType));

        return buildResult(document, issues, startTime);
    }

    /**
     * 校验特定文书类型的必备要素
     */
    private List<ValidationIssue> validateTypeSpecificElements(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules,
            String docType) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = getElementRule(rules, docType);
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        List<String> requiredElements;
        String ruleCode;
        
        switch (docType) {
            case "INDICTMENT":
            case "SUPPLEMENTARY_INDICTMENT":
                requiredElements = INDICTMENT_ELEMENTS;
                ruleCode = "ELEM_001";
                break;
            case "REVIEW_REPORT":
                requiredElements = REVIEW_REPORT_ELEMENTS;
                ruleCode = "ELEM_002";
                break;
            case "PROSECUTION_SUGGESTION":
                requiredElements = PROSECUTION_SUGGESTION_ELEMENTS;
                ruleCode = "ELEM_005";
                break;
            default:
                return issues;
        }

        List<String> missingElements = new ArrayList<>();
        
        for (String element : requiredElements) {
            if (!content.contains(element.toLowerCase()) && 
                !content.contains(element)) {
                missingElements.add(element);
            }
        }

        if (!missingElements.isEmpty()) {
            issues.add(createIssue(rule,
                    "文书缺少必要要素: " + String.join("、", missingElements),
                    "请补充完整必要要素后再提交",
                    null, null, null, null, false));
        }

        return issues;
    }

    /**
     * 校验权利告知要素
     */
    private List<ValidationIssue> validateRightsNotification(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "ELEM_003");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 根据文书类型判断是否需要权利告知
        String docType = document.getDocumentType();
        boolean needsRightsNotification = isLitigationDocument(docType);

        if (needsRightsNotification) {
            boolean hasRights = false;
            for (String element : RIGHTS_NOTIFICATION_ELEMENTS) {
                if (content.contains(element)) {
                    hasRights = true;
                    break;
                }
            }

            if (!hasRights) {
                issues.add(createIssue(rule,
                        "缺少必要的权利告知内容",
                        "请添加当事人享有的诉讼权利及期限告知",
                        null, null, null, null, false));
            }
        }

        return issues;
    }

    /**
     * 校验证据说明要素
     */
    private List<ValidationIssue> validateEvidenceDescription(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "ELEM_004");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 需要证据说明的文书类型
        Set<String> evidenceRequiredTypes = new HashSet<>(Arrays.asList(
                "INDICTMENT", "SUPPLEMENTARY_INDICTMENT", "REVIEW_REPORT"
        ));

        if (evidenceRequiredTypes.contains(document.getDocumentType())) {
            // 检查是否有证据相关内容
            boolean hasEvidence = content.contains("证据") || 
                                  content.contains("证人") ||
                                  content.contains("物证") ||
                                  content.contains("书证") ||
                                  content.contains("鉴定");
            
            if (!hasEvidence) {
                issues.add(createIssue(rule,
                        "证据说明不完整",
                        "请补充证据相关说明",
                        null, null, null, null, false));
            }
        }

        return issues;
    }

    /**
     * 校验监督事项要素
     */
    private List<ValidationIssue> validateSupervisionMatter(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules,
            String docType) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "ELEM_005");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 需要监督事项的文书类型
        Set<String> supervisionRequiredTypes = new HashSet<>(Arrays.asList(
                "PROSECUTION_SUGGESTION", "PROSECUTION_OPINION", "SUPERVISION_LETTER"
        ));

        if (supervisionRequiredTypes.contains(docType)) {
            // 检查监督事项四要件
            String[] requiredMatters = {"问题", "依据", "建议", "反馈"};
            List<String> missing = new ArrayList<>();
            
            for (String matter : requiredMatters) {
                if (!content.contains(matter)) {
                    missing.add(matter);
                }
            }

            if (missing.size() > 0) {
                issues.add(createIssue(rule,
                        "监督事项不完整，缺少: " + String.join("、", missing),
                        "请补充完整的监督事项",
                        null, null, null, null, false));
            }
        }

        return issues;
    }

    /**
     * 构建校验结果
     */
    private ValidationResult buildResult(DocumentInfo document, List<ValidationIssue> issues, long startTime) {
        int mustFixCount = (int) issues.stream()
                .filter(i -> "MUST_FIX".equals(i.getRuleLevel()))
                .count();
        int warningCount = issues.size() - mustFixCount;

        return ValidationResult.builder()
                .documentId(document.getId())
                .documentVersion(document.getVersion())
                .passed(mustFixCount == 0)
                .mustFixCount(mustFixCount)
                .warningCount(warningCount)
                .issues(issues)
                .elapsedMs(System.currentTimeMillis() - startTime)
                .validatedAt(LocalDateTime.now())
                .validatorName(getName())
                .build();
    }

    /**
     * 获取文书类型对应的规则
     */
    private ValidationRuleConfig getElementRule(List<ValidationRuleConfig> rules, String docType) {
        String ruleCode;
        switch (docType) {
            case "INDICTMENT":
            case "SUPPLEMENTARY_INDICTMENT":
                ruleCode = "ELEM_001";
                break;
            case "REVIEW_REPORT":
                ruleCode = "ELEM_002";
                break;
            case "PROSECUTION_SUGGESTION":
            case "PROSECUTION_OPINION":
                ruleCode = "ELEM_005";
                break;
            default:
                return findRule(rules, "ELEM_001");
        }
        return findRule(rules, ruleCode);
    }

    /**
     * 查找规则
     */
    private ValidationRuleConfig findRule(List<ValidationRuleConfig> rules, String ruleCode) {
        return rules.stream()
                .filter(r -> r.getRuleCode().equals(ruleCode))
                .findFirst()
                .orElse(null);
    }

    /**
     * 创建校验问题
     */
    private ValidationIssue createIssue(
            ValidationRuleConfig rule,
            String errorMessage,
            String suggestion,
            Integer lineStart,
            Integer lineEnd,
            String originalText,
            String suggestedText,
            boolean autoFixable) {
        
        return ValidationIssue.builder()
                .issueId(UUID.randomUUID().toString())
                .ruleCode(rule.getRuleCode())
                .ruleName(rule.getRuleName())
                .validationType(VALIDATION_TYPE)
                .validationTypeName(VALIDATION_TYPE_NAME)
                .ruleLevel(rule.getRuleLevel())
                .passed(false)
                .errorCode(rule.getErrorCode())
                .errorMessage(errorMessage)
                .errorLineStart(lineStart)
                .errorLineEnd(lineEnd)
                .suggestion(suggestion)
                .originalText(originalText)
                .suggestedText(suggestedText)
                .autoFixable(autoFixable)
                .priority(rule.getPriority())
                .processed(false)
                .build();
    }

    /**
     * 判断是否为诉讼类文书
     */
    private boolean isLitigationDocument(String docType) {
        Set<String> litigationTypes = new HashSet<>(Arrays.asList(
                "INDICTMENT", "SUPPLEMENTARY_INDICTMENT", 
                "ARREST_OPINION", "REVIEW_REPORT"
        ));
        return litigationTypes.contains(docType);
    }

    /**
     * 去除HTML标签
     */
    private String stripHtml(String html) {
        if (html == null) return "";
        return html.replaceAll("<[^>]+>", " ")
                   .replaceAll("&nbsp;", " ")
                   .replaceAll("\\s+", " ")
                   .trim();
    }
}
