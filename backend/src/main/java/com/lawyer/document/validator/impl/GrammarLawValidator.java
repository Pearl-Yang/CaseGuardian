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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 语病与法条校验器
 * 
 * 检查文书中的语法错误、法条引用准确性、罪名表述规范性等
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GrammarLawValidator implements DocumentValidator {

    private static final String VALIDATION_TYPE = "GRAMMAR_LAW";
    private static final String VALIDATION_TYPE_NAME = "语病与法条校验";

    // 常用法律条文引用模式
    private static final Pattern LAW_REFERENCE_PATTERN = Pattern.compile(
            "(?:《[^》]+》\\s*(?:第\\s*\\d+\\s*[条款章])|" +
            "(?:第\\s*\\d+\\s*[条款章]))"
    );

    // 罪名引用模式
    private static final Pattern CRIME_PATTERN = Pattern.compile(
            "罪[名]?\\s*[:：]?\\s*([^\n，。,.]+)"
    );

    // 常见语病模式
    private static final List<Pattern> GRAMMAR_ERROR_PATTERNS = Arrays.asList(
            // 成分残缺
            Pattern.compile("[的]\\s*[的]"),  // 多余的"的"
            Pattern.compile("[了]\\s*[了]"),  // 多余的"了"
            // 搭配不当
            Pattern.compile("进行\\s*进行"),
            Pattern.compile("因为\\s*所以"),
            // 语序不当
            Pattern.compile("不但\\s*而且\\s*[不且]"),
            // 其他常见错误
            Pattern.compile("\\b\\d+\\s+\\d+\\s+")  // 数字间缺少标点
    );

    // 常见错别字
    private static final Map<String, String> COMMON_MISTAKES = new HashMap<>();
    static {
        COMMON_MISTAKES.put("人民", "人民共和");
        COMMON_MISTAKES.put("检察", "检察刺");
        COMMON_MISTAKES.put("犯罪", "犯罪牢");
        COMMON_MISTAKES.put("依法", "衣法");
        COMMON_MISTAKES.put("审理", "申理");
        COMMON_MISTAKES.put("判决", "判结");
        COMMON_MISTAKES.put("裁定", "裁订");
        COMMON_MISTAKES.put("证据", "怔据");
        COMMON_MISTAKES.put("嫌疑", "谦疑");
        COMMON_MISTAKES.put("侦查", "挣查");
        COMMON_MISTAKES.put("公诉", "公拆");
        COMMON_MISTAKES.put("起诉", "起拆");
    }

    private final ValidationRuleConfigMapper ruleConfigMapper;

    @Override
    public String getCode() {
        return "GRAMMAR_LAW_VALIDATOR";
    }

    @Override
    public String getName() {
        return "语病与法条校验器";
    }

    @Override
    public String getValidationType() {
        return VALIDATION_TYPE;
    }

    @Override
    public int getPriority() {
        return 20;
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

        // 纯文本内容用于校验
        String plainText = stripHtml(content);

        // 1. 法条引用校验
        issues.addAll(validateLawReference(plainText, document, rules));

        // 2. 罪名表述校验
        issues.addAll(validateCrimeName(plainText, document, rules));

        // 3. 语法检查
        issues.addAll(validateGrammar(plainText, document, rules));

        // 4. 错别字检查
        issues.addAll(validateTypos(plainText, document, rules));

        // 5. 法律术语准确性
        issues.addAll(validateLegalTerms(plainText, document, rules));

        return buildResult(document, issues, startTime);
    }

    /**
     * 校验法条引用
     */
    private List<ValidationIssue> validateLawReference(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "GRAM_001");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        Matcher matcher = LAW_REFERENCE_PATTERN.matcher(content);
        int lineNumber = 1;
        String[] lines = content.split("\n");
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            Matcher lineMatcher = LAW_REFERENCE_PATTERN.matcher(line);
            
            while (lineMatcher.find()) {
                String lawRef = lineMatcher.group().trim();
                
                // 检查法条引用格式
                if (!isValidLawReference(lawRef)) {
                    issues.add(createIssue(rule,
                            "法条引用格式不规范: [" + lawRef + "]",
                            "请使用标准格式，如：《中华人民共和国刑法》第XX条",
                            i + 1, i + 1, null, lawRef, null, false));
                }
            }
        }

        return issues;
    }

    /**
     * 校验罪名表述
     */
    private List<ValidationIssue> validateCrimeName(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "GRAM_003");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        Matcher matcher = CRIME_PATTERN.matcher(content);
        int count = 0;
        while (matcher.find() && count < 50) {  // 限制匹配次数
            count++;
            String crimeName = matcher.group(1).trim();
            
            // 检查罪名是否为空或过短
            if (crimeName.length() < 2) {
                continue;
            }
            
            // 检查罪名格式
            if (!isStandardCrimeName(crimeName)) {
                issues.add(createIssue(rule,
                        "罪名表述可能不规范: [" + crimeName + "]",
                        "建议使用标准罪名，如：盗窃罪、抢劫罪",
                        null, null, crimeName, null, false));
            }
        }

        return issues;
    }

    /**
     * 语法检查
     */
    private List<ValidationIssue> validateGrammar(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "GRAM_004");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        String[] lines = content.split("\n");
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            
            for (Pattern pattern : GRAMMAR_ERROR_PATTERNS) {
                Matcher matcher = pattern.matcher(line);
                if (matcher.find()) {
                    String errorText = matcher.group();
                    issues.add(createIssue(rule,
                            "语句疑似存在语病: [" + errorText + "]",
                            "请检查语句是否通顺",
                            i + 1, i + 1, errorText, null, false));
                }
            }
        }

        return issues;
    }

    /**
     * 错别字检查
     */
    private List<ValidationIssue> validateTypos(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "FORMAT_003");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 检查常见的错别字模式
        for (Map.Entry<String, String> entry : COMMON_MISTAKES.entrySet()) {
            String correct = entry.getKey();
            String wrong = entry.getValue();
            
            // 查找可能错误的字
            int index = 0;
            while ((index = content.indexOf(wrong, index)) != -1) {
                // 检查上下文是否是法律用语
                String context = getContext(content, index, wrong.length());
                
                // 简单的启发式判断
                if (isLikelyTypo(context, wrong, correct)) {
                    issues.add(createIssue(rule,
                            "疑似错别字: [" + wrong + "]",
                            "是否应为: [" + correct + "]",
                            getLineNumber(content, index),
                            getLineNumber(content, index + wrong.length()),
                            wrong, correct, false));
                }
                index += wrong.length();
            }
        }

        return issues;
    }

    /**
     * 法律术语准确性
     */
    private List<ValidationIssue> validateLegalTerms(
            String content,
            DocumentInfo document,
            List<ValidationRuleConfig> rules) {
        
        List<ValidationIssue> issues = new ArrayList<>();
        
        ValidationRuleConfig rule = findRule(rules, "GRAM_005");
        if (rule == null || rule.getEnabled() != 1) {
            return issues;
        }

        // 检查混淆的术语
        Map<String, String[]> confusionTerms = new HashMap<>();
        confusionTerms.put("起诉", new String[]{"上诉", "申诉", "控告"});
        confusionTerms.put("被告", new String[]{"被告人", "被上诉人"});
        confusionTerms.put("原告", new String[]{"公诉人", "申诉人"});
        confusionTerms.put("证人", new String[]{"见证人", "第三人"});
        confusionTerms.put("罚款", new String[]{"罚金", "没收违法所得"});

        for (Map.Entry<String, String[]> entry : confusionTerms.entrySet()) {
            String term = entry.getKey();
            String[] alternatives = entry.getValue();
            
            int index = 0;
            while ((index = content.indexOf(term, index)) != -1) {
                String context = getContext(content, index, term.length());
                
                // 检查是否在正确的语境中使用
                for (String alt : alternatives) {
                    if (context.contains(alt)) {
                        issues.add(createIssue(rule,
                                "法律术语[" + term + "]使用可能不准确",
                                "在当前语境中，可能应使用[" + alt + "]",
                                getLineNumber(content, index),
                                getLineNumber(content, index + term.length()),
                                term, alt, false));
                        break;
                    }
                }
                index += term.length();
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
                   .replaceAll("&amp;", "&")
                   .replaceAll("\\s+", " ")
                   .trim();
    }

    /**
     * 验证法条引用格式
     */
    private boolean isValidLawReference(String ref) {
        if (ref == null || ref.isEmpty()) return false;
        // 基本格式检查
        return ref.matches(".*第\\s*\\d+\\s*[条款章].*");
    }

    /**
     * 检查标准罪名格式
     */
    private boolean isStandardCrimeName(String name) {
        if (name == null || name.length() < 2) return false;
        // 标准罪名通常以"罪"结尾
        return name.endsWith("罪");
    }

    /**
     * 获取上下文
     */
    private String getContext(String content, int position, int length) {
        int start = Math.max(0, position - 10);
        int end = Math.min(content.length(), position + length + 10);
        return content.substring(start, end);
    }

    /**
     * 获取行号
     */
    private Integer getLineNumber(String content, int position) {
        if (position < 0 || position > content.length()) return 1;
        String before = content.substring(0, position);
        return before.split("\n").length;
    }

    /**
     * 判断是否为疑似错别字
     */
    private boolean isLikelyTypo(String context, String wrong, String correct) {
        // 简化的启发式判断
        // 在法律文本中，某些词的使用是固定的
        if (context.contains("依法") && wrong.contains("衣")) return true;
        if (context.contains("犯罪") && wrong.contains("牢")) return true;
        if (context.contains("审理") && wrong.contains("申")) return true;
        return false;
    }
}
