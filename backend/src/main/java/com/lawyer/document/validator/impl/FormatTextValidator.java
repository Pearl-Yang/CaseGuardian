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
import java.util.regex.Pattern;

/**
 * 格式与文字校验器
 * 
 * 检查文书格式、文字错误、标点符号规范性等
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FormatTextValidator implements DocumentValidator {

    private static final String VALIDATION_TYPE = "FORMAT_TEXT";
    private static final String VALIDATION_TYPE_NAME = "格式与文字校验";

    // 标题格式正则（常见检察院文书标题）
    private static final Pattern TITLE_PATTERN = Pattern.compile(
            "^[\\u4e00-\\u9fa5]{2,10}[关于]?[\\u4e00-\\u9fa5a-zA-Z0-9]+[的]?[\\u4e00-\\u9fa5]+$",
            Pattern.MULTILINE
    );

    // 落款格式正则
    private static final Pattern SIGNATURE_PATTERN = Pattern.compile(
            "(?:\\n|^)[\\u4e00-\\u9fa5]{2,10}分院?|检察院|人民检察院",
            Pattern.MULTILINE
    );

    // 日期落款正则
    private static final Pattern DATE_SIGN_PATTERN = Pattern.compile(
            "\\d{4}年\\d{1,2}月\\d{1,2}日",
            Pattern.MULTILINE
    );

    // 页码格式正则
    private static final Pattern PAGE_NUMBER_PATTERN = Pattern.compile(
            "第\\s*\\d+\\s*页|\\d+\\s*/\\s*\\d+|-\\s*\\d+\\s*-",
            Pattern.MULTILINE
    );

    // 常见标点错误
    private static final List<String[]> PUNCTUATION_ERRORS = Arrays.asList(
            new String[]{"，", "，"},      // 连续逗号
            new String[]{"。", "。。"},    // 连续句号
            new String[]{"、", "、、"},    // 连续顿号
            new String[]{"；", "；；"}      // 连续分号
    );

    private final ValidationRuleConfigMapper ruleConfigMapper;

    @Override
    public String getCode() {
        return "FORMAT_TEXT_VALIDATOR";
    }

    @Override
    public String getName() {
        return "格式与文字校验器";
    }

    @Override
    public String getValidationType() {
        return VALIDATION_TYPE;
    }

    @Override
    public int getPriority() {
        return 30;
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

        String plainText = stripHtml(content);

        // 1. 标题格式校验
        issues.addAll(validateTitleFormat(plainText, document, rules));

        // 2. 落款格式校验
        issues.addAll(validateSignatureFormat(plainText, document, rules));

        // 3. 标点符号校验
        issues.addAll(validatePunctuation(plainText, document, rules));

        // 4. 空格和缩进校验
        issues.addAll(validateSpacing(plainText, document, rules));

        // 5. 页码格式校验
        issues.addAll(validatePageNumber(plainText, document, rules));

        // 6. 文字重复检查
        issues.addAll(validateTextRepeat(plainText, document, rules));

        return buildResult(document, issues, startTime);
    }

    /**
     * 校验标题格式
     */
    private List<ValidationIssue> validateTitleFormat(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "FORMAT_001");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        String[] lines = content.split("\n");
        
        // 检查第一行是否为标题
        if (lines.length > 0) {
            String firstLine = lines[0].trim();
            
            // 标题不应该太短
            if (firstLine.length() < 5) {
                issues.add(createIssue(rule,
                        "标题长度过短，可能格式不正确",
                        "请检查标题是否符合规范格式",
                        1, 1, firstLine, null, false));
            }
            
            // 标题通常以特定词语开头
            String[] commonPrefixes = {"关于", "起诉", "检察", "审查", "决定"};
            boolean hasPrefix = Arrays.stream(commonPrefixes)
                    .anyMatch(firstLine::startsWith);
            
            if (!hasPrefix && firstLine.length() > 0) {
                issues.add(createIssue(rule,
                        "标题格式可能不规范",
                        "建议使用'关于XXX的XXX'格式",
                        1, 1, firstLine, null, false));
            }
            
            // 标题不应该有标点结尾
            if (firstLine.length() > 0 && 
                (firstLine.endsWith("。") || firstLine.endsWith("，"))) {
                issues.add(createIssue(rule,
                        "标题不应以标点符号结尾",
                        "请删除标题末尾的标点",
                        1, 1, firstLine, 
                        firstLine.substring(0, firstLine.length() - 1), true));
            }
        }

        return issues;
    }

    /**
     * 校验落款格式
     */
    private List<ValidationIssue> validateSignatureFormat(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "FORMAT_002");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 检查是否有单位落款
        if (!SIGNATURE_PATTERN.matcher(content).find()) {
            issues.add(createIssue(rule,
                    "未找到单位落款",
                    "请在文书末尾添加正确的单位落款",
                    null, null, null, null, false));
        }

        // 检查是否有日期落款
        if (!DATE_SIGN_PATTERN.matcher(content).find()) {
            issues.add(createIssue(rule,
                    "未找到日期落款",
                    "请在文书末尾添加日期落款，格式：XXXX年XX月XX日",
                    null, null, null, null, false));
        }

        // 检查落款位置（应在文档末尾）
        String[] lines = content.split("\n");
        int lastNonEmptyLine = -1;
        for (int i = lines.length - 1; i >= 0; i--) {
            if (!lines[i].trim().isEmpty()) {
                lastNonEmptyLine = i;
                break;
            }
        }

        // 检查日期落款是否在最后
        if (lastNonEmptyLine >= 0) {
            String lastLine = lines[lastNonEmptyLine].trim();
            if (!DATE_SIGN_PATTERN.matcher(lastLine).find() && 
                !SIGNATURE_PATTERN.matcher(lastLine).find()) {
                issues.add(createIssue(rule,
                        "落款可能不在正确位置",
                        "请确保日期和单位落款在文书末尾",
                        lastNonEmptyLine + 1, lastNonEmptyLine + 1, 
                        lastLine, null, false));
            }
        }

        return issues;
    }

    /**
     * 校验标点符号
     */
    private List<ValidationIssue> validatePunctuation(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "FORMAT_004");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 检查连续标点
        String[] lines = content.split("\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            
            for (String[] error : PUNCTUATION_ERRORS) {
                if (line.contains(error[1])) {
                    int index = line.indexOf(error[1]);
                    issues.add(createIssue(rule,
                            "存在连续标点符号: [" + error[1] + "]",
                            "请删除多余的标点",
                            i + 1, i + 1, error[1], error[0], true));
                }
            }
            
            // 检查引号配对
            long leftQuotes = line.chars().filter(c -> c == '"' || c == '"').count();
            long rightQuotes = line.chars().filter(c -> c == '"' || c == '"').count();
            if ((leftQuotes + rightQuotes) % 2 != 0) {
                issues.add(createIssue(rule,
                        "引号可能未配对",
                        "请检查引号是否配对完整",
                        i + 1, i + 1, line, null, false));
            }
            
            // 检查括号配对
            long leftParen = line.chars().filter(c -> c == '(' || c == '（').count();
            long rightParen = line.chars().filter(c -> c == ')' || c == '）').count();
            if ((leftParen + rightParen) % 2 != 0) {
                issues.add(createIssue(rule,
                        "括号可能未配对",
                        "请检查括号是否配对完整",
                        i + 1, i + 1, line, null, false));
            }
        }

        return issues;
    }

    /**
     * 校验空格和缩进
     */
    private List<ValidationIssue> validateSpacing(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        // 特殊处理：段落首行缩进
        String[] lines = content.split("\n");
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            String trimmed = line.replaceAll("\\s+", "");
            
            if (trimmed.isEmpty()) continue;
            
            // 跳过标题行
            if (i <= 3 && line.trim().length() < 20) continue;
            
            // 检查是否有多余空格（中文行首不应有空格）
            if (line.length() > 0 && line.charAt(0) == ' ' && 
                trimmed.length() > 0 && isChinese(trimmed.charAt(0))) {
                issues.add(ValidationIssue.builder()
                        .issueId(UUID.randomUUID().toString())
                        .ruleCode("FORMAT_SPACING")
                        .ruleName("行首空格检查")
                        .validationType(VALIDATION_TYPE)
                        .validationTypeName(VALIDATION_TYPE_NAME)
                        .ruleLevel("WARNING")
                        .passed(false)
                        .errorCode("W_SPACING")
                        .errorMessage("段落首行不应以空格开头")
                        .errorLineStart(i + 1)
                        .errorLineEnd(i + 1)
                        .suggestion("删除行首空格")
                        .originalText(line.substring(0, Math.min(10, line.length())))
                        .autoFixable(true)
                        .priority(60)
                        .processed(false)
                        .build());
            }
        }

        return issues;
    }

    /**
     * 校验页码格式
     */
    private List<ValidationIssue> validatePageNumber(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "FORMAT_005");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 如果是长文档，检查页码
        int lineCount = content.split("\n").length;
        if (lineCount < 50) {
            return issues;  // 短文档不需要页码
        }

        // 检查是否有页码格式
        if (!PAGE_NUMBER_PATTERN.matcher(content).find()) {
            issues.add(createIssue(rule,
                    "长文档建议添加页码",
                    "建议在页面底部添加页码",
                    null, null, null, null, false));
        }

        return issues;
    }

    /**
     * 校验文字重复
     */
    private List<ValidationIssue> validateTextRepeat(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "FORMAT_003");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 检查连续重复字符
        String[] lines = content.split("\n");
        Pattern repeatPattern = Pattern.compile("(.)\\1{2,}");
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            Matcher matcher = repeatPattern.matcher(line);
            
            while (matcher.find()) {
                String repeated = matcher.group();
                if (!isChinese(repeated.charAt(0))) {
                    // 跳过中文重复（如"学习学习"），只检查无意义重复
                    issues.add(createIssue(rule,
                            "发现连续重复字符: [" + repeated + "]",
                            "请检查是否为输入错误",
                            i + 1, i + 1, repeated, 
                            String.valueOf(repeated.charAt(0)), true));
                }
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
     * 去除HTML标签
     */
    private String stripHtml(String html) {
        if (html == null) return "";
        return html.replaceAll("<[^>]+>", " ")
                   .replaceAll("&nbsp;", " ")
                   .replaceAll("&lt;", "<")
                   .replaceAll("&gt;", ">")
                   .replaceAll("\\s+", " ")
                   .trim();
    }

    /**
     * 判断是否为中文字符
     */
    private boolean isChinese(char c) {
        return c >= '\u4e00' && c <= '\u9fa5';
    }
}
