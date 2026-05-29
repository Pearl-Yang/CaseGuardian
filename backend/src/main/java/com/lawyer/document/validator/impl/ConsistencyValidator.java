package com.lawyer.document.validator;

import com.lawyer.document.entity.CaseInfo;
import com.lawyer.document.entity.DocumentInfo;
import com.lawyer.document.entity.PartyInfo;
import com.lawyer.document.entity.ValidationRuleConfig;
import com.lawyer.document.mapper.CaseInfoMapper;
import com.lawyer.document.mapper.PartyInfoMapper;
import com.lawyer.document.mapper.ValidationRuleConfigMapper;
import com.lawyer.document.validator.result.ValidationIssue;
import com.lawyer.document.validator.result.ValidationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 内容一致性校验器
 * 
 * 检查文书中的内容是否与关联案件信息一致
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConsistencyValidator implements DocumentValidator {

    private static final String VALIDATION_TYPE = "CONSISTENCY";
    private static final String VALIDATION_TYPE_NAME = "内容一致性校验";
    private static final Pattern DATE_PATTERN = Pattern.compile("\\d{4}年\\d{1,2}月\\d{1,2}日");
    private static final Pattern CASE_NUMBER_PATTERN = Pattern.compile("\\([\\u4e00-\\u9fa5a-zA-Z0-9]+\\)\\S*[刑民行执等民初重再终]+[初重再终]字第\\d+号");

    private final ValidationRuleConfigMapper ruleConfigMapper;
    private final CaseInfoMapper caseInfoMapper;
    private final PartyInfoMapper partyInfoMapper;

    @Override
    public String getCode() {
        return "CONSISTENCY_VALIDATOR";
    }

    @Override
    public String getName() {
        return "内容一致性校验器";
    }

    @Override
    public String getValidationType() {
        return VALIDATION_TYPE;
    }

    @Override
    public int getPriority() {
        return 10;
    }

    @Override
    public ValidationResult validate(DocumentInfo document, ValidationContext context) {
        long startTime = System.currentTimeMillis();
        List<ValidationIssue> issues = new ArrayList<>();

        // 获取关联案件信息
        CaseInfo caseInfo = caseInfoMapper.selectById(document.getCaseId());
        if (caseInfo == null) {
            log.warn("文书[{}]关联的案件[{}]不存在", document.getId(), document.getCaseId());
        }

        // 获取案件当事人信息
        List<PartyInfo> parties = caseInfo != null 
                ? partyInfoMapper.selectByCaseId(caseInfo.getId()) 
                : List.of();

        // 获取启用的校验规则
        List<ValidationRuleConfig> rules = ruleConfigMapper.selectByTypeAndLevel(
                VALIDATION_TYPE, null, 1);

        String content = document.getDocumentContent();
        if (!StringUtils.hasText(content)) {
            return ValidationResult.builder()
                    .documentId(document.getId())
                    .documentVersion(document.getVersion())
                    .passed(true)
                    .mustFixCount(0)
                    .warningCount(0)
                    .issues(List.of())
                    .elapsedMs(System.currentTimeMillis() - startTime)
                    .validatedAt(LocalDateTime.now())
                    .validatorName(getName())
                    .build();
        }

        // 执行各类一致性校验
        issues.addAll(validateCaseNumberConsistency(content, document, caseInfo, rules));
        issues.addAll(validatePartyInfoConsistency(content, document, parties, rules));
        issues.addAll(validateDateConsistency(content, document, caseInfo, rules));
        issues.addAll(validateAmountConsistency(content, document, caseInfo, rules));

        // 统计结果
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
     * 校验案件编号一致性
     */
    private List<ValidationIssue> validateCaseNumberConsistency(
            String content, 
            DocumentInfo document, 
            CaseInfo caseInfo,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "CONSIST_001");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 从文书内容中提取案件编号
        var matcher = CASE_NUMBER_PATTERN.matcher(content);
        List<String> foundCaseNumbers = new ArrayList<>();
        while (matcher.find()) {
            foundCaseNumbers.add(matcher.group());
        }

        if (caseInfo != null && !foundCaseNumbers.isEmpty()) {
            // 检查文书中的案件编号是否与关联案件一致
            boolean found = foundCaseNumbers.stream()
                    .anyMatch(cn -> cn.equals(caseInfo.getCaseNumber()) || 
                                   cn.contains(caseInfo.getCaseNumber()));
            
            if (!found && !foundCaseNumbers.isEmpty()) {
                // 使用最相似的作为提示
                String foundNumber = foundCaseNumbers.get(0);
                issues.add(createIssue(rule, 
                        "文书中的案件编号[" + foundNumber + "]与关联案件[" + 
                        caseInfo.getCaseNumber() + "]不一致",
                        "请将案件编号修改为: " + caseInfo.getCaseNumber(),
                        null, null, foundNumber, caseInfo.getCaseNumber(), false));
            }
        }

        return issues;
    }

    /**
     * 校验当事人信息一致性
     */
    private List<ValidationIssue> validatePartyInfoConsistency(
            String content,
            DocumentInfo document,
            List<PartyInfo> parties,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "CONSIST_002");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        for (PartyInfo party : parties) {
            if (!StringUtils.hasText(party.getPartyName())) {
                continue;
            }

            // 检查当事人姓名是否在文书中出现
            if (!content.contains(party.getPartyName())) {
                // 可能是遗漏了当事人
                log.debug("当事人[{}]未在文书[{}]中找到", party.getPartyName(), document.getId());
            }

            // 检查身份证号一致性
            if (StringUtils.hasText(party.getIdCard()) && content.contains(party.getIdCard())) {
                // 验证身份证号格式
                if (!isValidIdCard(party.getIdCard())) {
                    issues.add(createIssue(rule,
                            "当事人[" + party.getPartyName() + "]的身份证号格式可能不正确",
                            "请核实身份证号: " + party.getIdCard(),
                            null, null, party.getIdCard(), null, false));
                }
            }
        }

        return issues;
    }

    /**
     * 校验日期逻辑一致性
     */
    private List<ValidationIssue> validateDateConsistency(
            String content,
            DocumentInfo document,
            CaseInfo caseInfo,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "CONSIST_003");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 提取所有日期
        var matcher = DATE_PATTERN.matcher(content);
        List<String> dates = new ArrayList<>();
        while (matcher.find()) {
            dates.add(matcher.group());
        }

        if (dates.size() > 1) {
            // 检查日期顺序
            for (int i = 0; i < dates.size() - 1; i++) {
                String date1 = dates.get(i);
                String date2 = dates.get(i + 1);
                if (date1.compareTo(date2) > 0) {
                    issues.add(createIssue(rule,
                            "日期顺序错误: [" + date1 + "] 晚于 [" + date2 + "]",
                            "请检查日期的先后顺序",
                            i + 1, i + 2, null, null, false));
                }
            }
        }

        // 检查案件日期逻辑
        if (caseInfo != null) {
            // 案发日期不应晚于立案日期
            if (caseInfo.getOccurredDate() != null && caseInfo.getFilingDate() != null) {
                if (caseInfo.getOccurredDate().isAfter(caseInfo.getFilingDate())) {
                    issues.add(createIssue(rule,
                            "案发日期[" + caseInfo.getOccurredDate() + "]晚于立案日期[" + 
                            caseInfo.getFilingDate() + "]",
                            "请核实案件日期",
                            null, null, null, null, false));
                }
            }
        }

        return issues;
    }

    /**
     * 校验金额一致性
     */
    private List<ValidationIssue> validateAmountConsistency(
            String content,
            DocumentInfo document,
            CaseInfo caseInfo,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "CONSIST_004");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 提取金额（简化版）
        Pattern amountPattern = Pattern.compile("(?:人民币)?\\s*([\\d,\\.]+)\\s*(?:元|万元|万元整|元人民币)");
        var matcher = amountPattern.matcher(content);
        List<String> amounts = new ArrayList<>();
        while (matcher.find()) {
            amounts.add(matcher.group(1).replace(",", ""));
        }

        if (caseInfo != null && caseInfo.getCaseAmount() != null) {
            String caseAmount = caseInfo.getCaseAmount().toString();
            // 检查文书中的金额是否与案件金额一致
            boolean found = amounts.stream()
                    .anyMatch(a -> a.equals(caseAmount) || 
                                   a.replace(".", "").equals(caseAmount));
            
            if (!found && !amounts.isEmpty()) {
                issues.add(createIssue(rule,
                        "涉案金额[" + amounts.get(0) + "]与案件记录[" + caseAmount + "]不一致",
                        "请核实涉案金额",
                        null, null, amounts.get(0), caseAmount, false));
            }
        }

        return issues;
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
     * 验证身份证号格式
     */
    private boolean isValidIdCard(String idCard) {
        if (idCard == null || (idCard.length() != 15 && idCard.length() != 18)) {
            return false;
        }
        // 简单的格式校验
        if (idCard.length() == 18) {
            return idCard.matches("\\d{17}[\\dXx]");
        } else {
            return idCard.matches("\\d{15}");
        }
    }
}
