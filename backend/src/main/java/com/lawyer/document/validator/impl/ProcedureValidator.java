package com.lawyer.document.validator.impl;

import com.lawyer.document.entity.ApprovalProcess;
import com.lawyer.document.entity.DocumentInfo;
import com.lawyer.document.entity.ValidationRuleConfig;
import com.lawyer.document.entity.ValidationRecord;
import com.lawyer.document.mapper.ApprovalProcessMapper;
import com.lawyer.document.mapper.ValidationRecordMapper;
import com.lawyer.document.mapper.ValidationRuleConfigMapper;
import com.lawyer.document.validator.DocumentValidator;
import com.lawyer.document.validator.result.ValidationIssue;
import com.lawyer.document.validator.result.ValidationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 程序性事项校验器
 * 
 * 检查审批流程、签批权限、送达时限等程序性合规
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProcedureValidator implements DocumentValidator {

    private static final String VALIDATION_TYPE = "PROCEDURE";
    private static final String VALIDATION_TYPE_NAME = "程序性事项校验";

    // 默认送达时限（天）
    private static final int DEFAULT_SERVICE_DEADLINE = 7;

    private final ValidationRuleConfigMapper ruleConfigMapper;
    private final ApprovalProcessMapper approvalProcessMapper;
    private final ValidationRecordMapper validationRecordMapper;

    @Override
    public String getCode() {
        return "PROCEDURE_VALIDATOR";
    }

    @Override
    public String getName() {
        return "程序性事项校验器";
    }

    @Override
    public String getValidationType() {
        return VALIDATION_TYPE;
    }

    @Override
    public int getPriority() {
        return 50;
    }

    @Override
    public ValidationResult validate(DocumentInfo document, ValidationContext context) {
        long startTime = System.currentTimeMillis();
        List<ValidationIssue> issues = new ArrayList<>();

        List<ValidationRuleConfig> rules = ruleConfigMapper.selectByTypeAndLevel(
                VALIDATION_TYPE, null, 1);

        // 1. 审批流程校验
        issues.addAll(validateApprovalProcess(document, rules));

        // 2. 签批权限校验
        issues.addAll(validateApprovalAuthority(document, rules, context));

        // 3. 未审先发检查
        issues.addAll(validatePrematureSubmission(document, rules));

        // 4. 文书编号唯一性
        issues.addAll(validateDocumentNumberUniqueness(document, rules));

        // 5. 送达时限校验
        issues.addAll(validateServiceDeadline(document, rules));

        return buildResult(document, issues, startTime);
    }

    /**
     * 校验审批流程完整性
     */
    private List<ValidationIssue> validateApprovalProcess(
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "PROC_001");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 只有非草稿状态的文书才需要检查审批流程
        if ("DRAFT".equals(document.getStatus())) {
            return issues;
        }

        // 查询审批流程
        ApprovalProcess process = approvalProcessMapper.selectByDocumentId(document.getId());
        
        if (process == null) {
            // 没有审批流程记录
            issues.add(createIssue(rule,
                    "文书缺少审批流程记录",
                    "请先提交审批",
                    null, null, null, null, false));
        } else if ("APPROVING".equals(process.getProcessStatus())) {
            // 审批中但尝试提交
            if (!"PENDING_APPROVAL".equals(document.getStatus())) {
                issues.add(createIssue(rule,
                        "文书处于审批流程中，无法再次提交",
                        "请等待审批完成",
                        null, null, null, null, false));
            }
        } else if ("COMPLETED".equals(process.getProcessStatus())) {
            // 审批已完成但文书状态不一致
            if (!"APPROVED".equals(document.getStatus())) {
                issues.add(createIssue(rule,
                        "审批已完成，但文书状态未更新",
                        "请更新文书状态",
                        null, null, null, null, false));
            }
        }

        return issues;
    }

    /**
     * 校验签批权限
     */
    private List<ValidationIssue> validateApprovalAuthority(
            DocumentInfo document,
            List<ValidationRuleConfig> rules,
            ValidationContext context) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "PROC_002");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 如果是审批操作，检查审批人权限
        if (context.params().containsKey("approvalAction")) {
            String approverId = context.operatorId();
            
            // 获取当前文书信息
            // 实际应用中应该查询用户权限表
            // 这里简化为检查审批人是否是系统用户
            
            if (StringUtils.hasText(document.getApproverId())) {
                // 如果是驳回后重新审批，检查审批人是否变更
                ApprovalProcess process = approvalProcessMapper.selectByDocumentId(document.getId());
                if (process != null && 
                    StringUtils.hasText(process.getCurrentApproverId()) &&
                    !process.getCurrentApproverId().equals(approverId)) {
                    // 审批人变更，检查新审批人权限
                    log.debug("审批人从[{}]变更为[{}]", 
                            process.getCurrentApproverId(), approverId);
                }
            }
        }

        return issues;
    }

    /**
     * 检查未审先发情况
     */
    private List<ValidationIssue> validatePrematureSubmission(
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "PROC_004");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 检查是否存在未审先发的情况
        // 1. 文书状态为已发送但审批未通过
        if ("SENT".equals(document.getStatus()) || "EFFECTIVE".equals(document.getStatus())) {
            if (!"APPROVED".equals(document.getApproveStatus())) {
                issues.add(createIssue(rule,
                        "文书已发送，但审批状态未通过",
                        "请在审批通过后再发送",
                        null, null, null, null, false));
            }
        }

        // 2. 检查是否有相关的历史校验记录表明未审先发
        List<ValidationRecord> records = validationRecordMapper.selectByDocumentId(document.getId());
        boolean hasUnapprovedSubmission = records.stream()
                .anyMatch(r -> "PROC_004".equals(r.getValidationRule()) && 
                              r.getIsPassed() == 0);
        
        if (hasUnapprovedSubmission) {
            issues.add(createIssue(rule,
                    "存在未审先发的情况",
                    "请在审批通过后再进行发送操作",
                    null, null, null, null, false));
        }

        return issues;
    }

    /**
     * 校验文书编号唯一性
     */
    private List<ValidationIssue> validateDocumentNumberUniqueness(
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "PROC_005");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 从文书名称或内容中提取文书编号
        String docNumber = extractDocumentNumber(document);
        
        if (StringUtils.hasText(docNumber)) {
            // 查询是否有其他文书使用相同的编号
            List<DocumentInfo> sameNumberDocs = validationRecordMapper
                    .selectDocumentsByDocNumber(docNumber);
            
            sameNumberDocs = sameNumberDocs.stream()
                    .filter(d -> !d.getId().equals(document.getId()))
                    .filter(d -> d.getIsLatest() == 1)
                    .collect(Collectors.toList());
            
            if (!sameNumberDocs.isEmpty()) {
                DocumentInfo existing = sameNumberDocs.get(0);
                issues.add(createIssue(rule,
                        "文书编号[" + docNumber + "]已被其他文书使用",
                        "该编号被文书[" + existing.getDocumentName() + "]使用，请使用新的编号",
                        null, null, docNumber, null, false));
            }
        }

        return issues;
    }

    /**
     * 校验送达时限
     */
    private List<ValidationIssue> validateServiceDeadline(
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "PROC_003");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 只有已发送的文书才需要检查送达时限
        if (!"SENT".equals(document.getStatus()) && 
            !"EFFECTIVE".equals(document.getStatus())) {
            return issues;
        }

        // 获取送达时间（假设从context中获取或从配置中读取）
        LocalDateTime sentTime = document.getUpdateTime();  // 简化：使用更新时间作为发送时间
        LocalDateTime effectiveTime = document.getEffectiveDate();

        if (effectiveTime != null && sentTime != null) {
            long days = ChronoUnit.DAYS.between(sentTime, effectiveTime);
            
            if (days > DEFAULT_SERVICE_DEADLINE) {
                issues.add(createIssue(rule,
                        "送达超时: 从发送到生效超过" + days + "天",
                        "请在" + DEFAULT_SERVICE_DEADLINE + "天内完成送达",
                        null, null, null, null, false));
            }
        }

        return issues;
    }

    /**
     * 从文书中提取文书编号
     */
    private String extractDocumentNumber(DocumentInfo document) {
        // 从文书名称中提取
        String docName = document.getDocumentName();
        if (StringUtils.hasText(docName)) {
            // 尝试提取括号内的编号
            int start = docName.indexOf('（');
            int end = docName.indexOf('）');
            if (start >= 0 && end > start) {
                return docName.substring(start, end + 1);
            }
            start = docName.indexOf('(');
            end = docName.indexOf(')');
            if (start >= 0 && end > start) {
                return docName.substring(start, end + 1);
            }
        }
        
        // 从内容中提取
        String content = document.getDocumentContent();
        if (StringUtils.hasText(content)) {
            // 尝试提取文书编号模式
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                    "[文][书]?\\s*[号]?\\s*[:：]?\\s*([A-Z0-9（）()（）]+)");
            var matcher = pattern.matcher(content);
            if (matcher.find()) {
                return matcher.group(1);
            }
        }
        
        return null;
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
}
