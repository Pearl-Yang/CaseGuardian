package com.lawyer.document.validator;

import com.lawyer.document.entity.DocumentInfo;
import com.lawyer.document.validator.result.ValidationIssue;
import com.lawyer.document.validator.result.ValidationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 文书校验引擎
 * 
 * 负责协调多个校验器执行校验，并聚合结果
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentValidationEngine {

    private final List<DocumentValidator> validators;

    // 缓存启用的校验器
    private final Map<String, DocumentValidator> validatorMap = new ConcurrentHashMap<>();
    private final Map<String, Integer> validatorPriorityMap = new ConcurrentHashMap<>();

    /**
     * 初始化校验器
     */
    @PostConstruct
    public void init() {
        log.info("初始化文书校验引擎，加载校验器数量: {}", validators.size());
        
        validators.stream()
                .filter(DocumentValidator::isEnabled)
                .sorted(Comparator.comparingInt(DocumentValidator::getPriority))
                .forEach(v -> {
                    validatorMap.put(v.getValidationType(), v);
                    validatorPriorityMap.put(v.getValidationType(), v.getPriority());
                    log.info("注册校验器: {} - {} (优先级: {})", 
                            v.getCode(), v.getName(), v.getPriority());
                });
    }

    /**
     * 执行完整校验
     *
     * @param document 文书信息
     * @param operatorId 操作人ID
     * @param operatorName 操作人姓名
     * @return 校验结果
     */
    public ValidationResult validate(DocumentInfo document, String operatorId, String operatorName) {
        return validate(document, DocumentValidator.ValidationContext.of(operatorId, operatorName));
    }

    /**
     * 执行完整校验
     *
     * @param document 文书信息
     * @param context 校验上下文
     * @return 校验结果
     */
    public ValidationResult validate(DocumentInfo document, DocumentValidator.ValidationContext context) {
        log.info("开始校验文书: {}, 校验器数量: {}", document.getId(), validatorMap.size());
        
        List<ValidationResult> results = new ArrayList<>();
        
        // 按优先级顺序执行所有校验器
        for (Map.Entry<String, DocumentValidator> entry : getValidatorsByPriority()) {
            try {
                DocumentValidator validator = entry.getValue();
                log.debug("执行校验器: {}", validator.getName());
                
                ValidationResult result = validator.validate(document, context);
                results.add(result);
                
            } catch (Exception e) {
                log.error("校验器执行异常: {}", entry.getKey(), e);
            }
        }

        return aggregateResults(results, document, context);
    }

    /**
     * 执行指定类型的校验
     *
     * @param document 文书信息
     * @param context 校验上下文
     * @param validationTypes 校验类型列表
     * @return 校验结果
     */
    public ValidationResult validate(
            DocumentInfo document,
            DocumentValidator.ValidationContext context,
            List<String> validationTypes) {
        
        log.info("开始校验文书: {}, 校验类型: {}", document.getId(), validationTypes);
        
        List<ValidationResult> results = new ArrayList<>();
        
        for (String type : validationTypes) {
            DocumentValidator validator = validatorMap.get(type);
            if (validator != null) {
                try {
                    ValidationResult result = validator.validate(document, context);
                    results.add(result);
                } catch (Exception e) {
                    log.error("校验器[{}]执行异常", type, e);
                }
            }
        }

        return aggregateResults(results, document, context);
    }

    /**
     * 异步执行校验
     *
     * @param document 文书信息
     * @param context 校验上下文
     * @return 校验结果Future
     */
    public CompletableFuture<ValidationResult> validateAsync(
            DocumentInfo document,
            DocumentValidator.ValidationContext context) {
        
        return CompletableFuture.supplyAsync(() -> validate(document, context));
    }

    /**
     * 批量校验
     *
     * @param documents 文书列表
     * @param context 校验上下文
     * @return 校验结果列表
     */
    public List<ValidationResult> batchValidate(
            List<DocumentInfo> documents,
            DocumentValidator.ValidationContext context) {
        
        log.info("批量校验文书数量: {}", documents.size());
        
        return documents.parallelStream()
                .map(doc -> validate(doc, context))
                .collect(Collectors.toList());
    }

    /**
     * 聚合校验结果
     */
    private ValidationResult aggregateResults(
            List<ValidationResult> results,
            DocumentInfo document,
            DocumentValidator.ValidationContext context) {
        
        List<ValidationIssue> allIssues = new ArrayList<>();
        int totalMustFix = 0;
        int totalWarning = 0;
        long totalElapsed = 0;

        for (ValidationResult result : results) {
            allIssues.addAll(result.getIssues());
            totalMustFix += result.getMustFixCount();
            totalWarning += result.getWarningCount();
            totalElapsed += result.getElapsedMs();
        }

        // 按优先级排序问题
        allIssues.sort(Comparator
                .comparing(ValidationIssue::getPriority)
                .thenComparing(i -> "MUST_FIX".equals(i.getRuleLevel()) ? 0 : 1));

        // 构建类型汇总
        List<ValidationResult.TypeSummary> summaries = results.stream()
                .filter(r -> !r.getIssues().isEmpty())
                .map(r -> ValidationResult.TypeSummary.builder()
                        .validationType(r.getValidatorName())
                        .totalCount(r.getTotalIssueCount())
                        .mustFixCount(r.getMustFixCount())
                        .warningCount(r.getWarningCount())
                        .passedCount(r.getIssues().size() - r.getTotalIssueCount())
                        .build())
                .collect(Collectors.toList());

        return ValidationResult.builder()
                .documentId(document.getId())
                .documentVersion(document.getVersion())
                .passed(totalMustFix == 0)
                .mustFixCount(totalMustFix)
                .warningCount(totalWarning)
                .issues(allIssues)
                .typeSummaries(summaries)
                .elapsedMs(totalElapsed)
                .validatedAt(java.time.LocalDateTime.now())
                .validatorName("校验引擎")
                .build();
    }

    /**
     * 获取按优先级排序的校验器
     */
    private LinkedHashMap<String, DocumentValidator> getValidatorsByPriority() {
        return validatorMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(
                        Comparator.comparingInt(DocumentValidator::getPriority)))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new));
    }

    /**
     * 获取所有校验器
     */
    public Map<String, DocumentValidator> getAllValidators() {
        return Collections.unmodifiableMap(validatorMap);
    }

    /**
     * 获取校验类型列表
     */
    public List<String> getValidationTypes() {
        return new ArrayList<>(validatorMap.keySet());
    }

    /**
     * 检查校验器是否存在
     */
    public boolean hasValidator(String validationType) {
        return validatorMap.containsKey(validationType);
    }

    /**
     * 获取校验器
     */
    public DocumentValidator getValidator(String validationType) {
        return validatorMap.get(validationType);
    }
}
