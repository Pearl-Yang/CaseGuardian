package com.legal.government.service.impl;

import com.legal.government.entity.CaseDocumentVersion;
import com.legal.government.entity.DocumentContradiction;
import com.legal.government.entity.LegalDocument;
import com.legal.government.mapper.CaseDocumentVersionMapper;
import com.legal.government.mapper.DocumentContradictionMapper;
import com.legal.government.mapper.LegalDocumentMapper;
import com.legal.government.service.DocumentComparisonService;
import com.legal.government.util.TextDiffUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 文档对比服务实现类 - 增强版
 * 基于最高检《人民检察院刑事诉讼法律文书格式样本（2020年版）》要求
 * 支持起诉书、不起诉决定书等文书的智能对比与矛盾检测
 */
@Service
public class DocumentComparisonServiceImpl implements DocumentComparisonService {

    @Autowired
    private CaseDocumentVersionMapper versionMapper;

    @Autowired
    private DocumentContradictionMapper contradictionMapper;

    @Autowired
    private LegalDocumentMapper legalDocumentMapper;

    // 金额匹配模式
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("([¥￥$]?[\\d,]+(?:\\.[\\d]{1,2})?)\\s*(?:元|万元|万)?");
    
    // 日期匹配模式（支持多种格式）
    private static final Pattern DATE_PATTERN = Pattern.compile("(\\d{4}[年\\-]\\d{1,2}[月\\-]\\d{1,2}[日]?)");
    
    // 当事人匹配模式（支持被告人、犯罪嫌疑人等）
    private static final Pattern DEFENDANT_PATTERN = Pattern.compile("(被告[人单位]|犯罪嫌疑[人单位]|上诉[人、被上诉人]|原[告被告]|申请人|被申请人)[：:]?\\s*([^，。,;\\n]+)");
    
    // 罪名匹配模式
    private static final Pattern CRIME_PATTERN = Pattern.compile("(涉嫌|触犯|触犯了)(《[^》]+》)?\\s*第?([一二三四五六七八九十百]+|\\d+)条(?:之\\d)?\\s*(?:规定,?\\s*)?(?:构成|涉嫌)?\\s*([\\u4e00-\\u9fa5]+)罪");
    
    // 证据匹配模式
    private static final Pattern EVIDENCE_PATTERN = Pattern.compile("(\\d+)[.、]([^，。,;\\n]+?)(?:证据|材料|书证|证人|鉴定)");
    
    // 法律条文引用模式
    private static final Pattern LAW_ARTICLE_PATTERN = Pattern.compile("《([^》]+)》\\s*第\\s*([一二三四五六七八九十百\\d]+)\\s*条");

    // 检察院文书特有要素（七何要素）
    private static final String[] CRIME_ELEMENTS = {"时间", "地点", "人物", "行为", "方法", "目的", "结果"};

    // 风险关键词
    private static final Map<String, Integer> RISK_KEYWORDS = new HashMap<>();
    static {
        RISK_KEYWORDS.put("伪造", 2);
        RISK_KEYWORDS.put("变造", 2);
        RISK_KEYWORDS.put("毁灭", 2);
        RISK_KEYWORDS.put("隐匿", 2);
        RISK_KEYWORDS.put("窜改", 2);
        RISK_KEYWORDS.put("增加", 1);
        RISK_KEYWORDS.put("减少", 1);
        RISK_KEYWORDS.put("删除", 1);
        RISK_KEYWORDS.put("修改", 1);
    }

    @Override
    public Map<String, Object> compareVersions(Long documentId, Integer versionFrom, Integer versionTo) {
        CaseDocumentVersion fromVersion = versionMapper.selectVersionByDocumentIdAndVersion(documentId, versionFrom);
        CaseDocumentVersion toVersion = versionMapper.selectVersionByDocumentIdAndVersion(documentId, versionTo);
        
        if (fromVersion == null || toVersion == null) {
            return Collections.emptyMap();
        }

        // 计算差异
        TextDiffUtil.DiffResult diffResult = TextDiffUtil.computeDiff(
                fromVersion.getContent(), 
                toVersion.getContent()
        );

        // 获取文书信息
        LegalDocument legalDoc = legalDocumentMapper.selectByDocumentId(documentId);
        String docType = legalDoc != null ? legalDoc.getDocumentType() : null;

        // 生成智能变更摘要
        String changeSummary = generateChangeSummary(fromVersion, toVersion);
        
        // 分析变更风险
        Map<String, Object> riskAnalysis = analyzeChangeRisk(fromVersion.getContent(), toVersion.getContent(), docType);

        // 提取关键要素变化
        Map<String, Object> keyElementsChanges = extractKeyElementsChanges(
                fromVersion.getContent(), 
                toVersion.getContent(),
                docType
        );

        Map<String, Object> result = new HashMap<>();
        result.put("fromVersion", fromVersion);
        result.put("toVersion", toVersion);
        result.put("diffSegments", diffResult.getSegments());
        result.put("changeSummary", changeSummary);
        result.put("summary", Map.of(
                "totalChanges", diffResult.getTotalChanges(),
                "added", diffResult.getAdded(),
                "removed", diffResult.getRemoved(),
                "addedLines", countLines(toVersion.getContent()),
                "removedLines", countLines(fromVersion.getContent()),
                "changeRate", calculateChangeRate(fromVersion.getContent(), toVersion.getContent())
        ));
        result.put("riskAnalysis", riskAnalysis);
        result.put("keyElementsChanges", keyElementsChanges);

        return result;
    }

    @Override
    public Object getDiffDetails(String contentFrom, String contentTo) {
        TextDiffUtil.DiffResult diffResult = TextDiffUtil.computeDiff(contentFrom, contentTo);
        
        List<Map<String, Object>> segments = new ArrayList<>();
        for (TextDiffUtil.DiffSegment segment : diffResult.getSegments()) {
            segments.add(Map.of(
                    "type", segment.getType().name(),
                    "content", segment.getContent(),
                    "startIndex", segment.getStartIndex(),
                    "endIndex", segment.getEndIndex(),
                    "lineNumber", segment.getLineNumber()
            ));
        }

        return Map.of(
                "segments", segments,
                "statistics", Map.of(
                        "totalChanges", diffResult.getTotalChanges(),
                        "added", diffResult.getAdded(),
                        "removed", diffResult.getRemoved(),
                        "netChange", diffResult.getAdded() - diffResult.getRemoved()
                ),
                "changeSummary", generateDetailedSummary(contentFrom, contentTo)
        );
    }

    @Override
    public String generateChangeSummary(CaseDocumentVersion oldVersion, CaseDocumentVersion newVersion) {
        if (oldVersion == null || newVersion == null) {
            return "版本信息不完整";
        }
        return generateDetailedSummary(
                oldVersion.getContent() != null ? oldVersion.getContent() : "",
                newVersion.getContent() != null ? newVersion.getContent() : ""
        );
    }

    /**
     * 生成详细变更摘要（符合起诉书制作规范）
     */
    private String generateDetailedSummary(String oldContent, String newContent) {
        StringBuilder summary = new StringBuilder();
        List<String> changes = new ArrayList<>();

        // 1. 金额变化（无一字不精确原则）
        Map<String, List<String>> oldAmounts = extractStructuredAmounts(oldContent);
        Map<String, List<String>> newAmounts = extractStructuredAmounts(newContent);
        if (!oldAmounts.equals(newAmounts)) {
            List<String> amountChanges = compareAmounts(oldAmounts, newAmounts);
            if (!amountChanges.isEmpty()) {
                changes.add("金额要素变化：" + String.join("；", amountChanges));
            }
        }

        // 2. 日期变化（影响时间要素）
        Map<String, String> oldDates = extractStructuredDates(oldContent);
        Map<String, String> newDates = extractStructuredDates(newContent);
        List<String> dateChanges = compareDates(oldDates, newDates);
        if (!dateChanges.isEmpty()) {
            changes.add("时间要素变化：" + String.join("；", dateChanges));
        }

        // 3. 当事人/被告人变化（主体要素）
        Map<String, String> oldParties = extractStructuredParties(oldContent);
        Map<String, String> newParties = extractStructuredParties(newContent);
        if (!oldParties.equals(newParties)) {
            List<String> partyChanges = compareParties(oldParties, newParties);
            if (!partyChanges.isEmpty()) {
                changes.add("当事人要素变化：" + String.join("；", partyChanges));
            }
        }

        // 4. 罪名变化（法律评价）
        String oldCrime = extractCrime(oldContent);
        String newCrime = extractCrime(newContent);
        if (!Objects.equals(oldCrime, newCrime)) {
            changes.add("指控罪名变化：" + (oldCrime != null ? oldCrime : "无") + " → " + (newCrime != null ? newCrime : "无"));
        }

        // 5. 证据变化
        List<String> oldEvidence = extractEvidence(oldContent);
        List<String> newEvidence = extractEvidence(newContent);
        if (!oldEvidence.equals(newEvidence)) {
            int added = newEvidence.size() - oldEvidence.size();
            if (added > 0) {
                changes.add("新增证据" + added + "项");
            } else if (added < 0) {
                changes.add("减少证据" + Math.abs(added) + "项");
            }
        }

        // 6. 内容长度统计
        int oldLen = oldContent != null ? oldContent.length() : 0;
        int newLen = newContent != null ? newContent.length() : 0;
        int diff = newLen - oldLen;
        summary.append(String.format("内容长度：%d字符 → %d字符（%s%d字符，变化率%.1f%%）",
                oldLen, newLen, diff >= 0 ? "+" : "", diff, 
                oldLen > 0 ? (double) Math.abs(diff) / oldLen * 100 : 0));

        if (!changes.isEmpty()) {
            summary.insert(0, "【关键要素变更】\n");
            for (int i = 0; i < changes.size(); i++) {
                summary.insert(7 + i * 20, (i + 1) + ". " + changes.get(i) + "\n");
            }
            summary.append("\n").append(changes.size()).append("项关键要素发生变化");
        } else {
            summary.append("\n仅文字编辑修改，无关键要素变更");
        }

        return summary.toString();
    }

    @Override
    public Object detectContradictions(Long caseId) {
        List<CaseDocumentVersion> latestVersions = versionMapper.selectLatestVersionsByCaseId(caseId);
        List<DocumentContradiction> contradictions = new ArrayList<>();

        // 获取该案件的所有上传文书
        List<LegalDocument> legalDocuments = legalDocumentMapper.selectByCaseId(caseId);

        // 合并所有文书内容进行对比
        Map<String, String> allContents = new HashMap<>();
        for (CaseDocumentVersion v : latestVersions) {
            allContents.put("version_" + String.valueOf(v.getDocumentId()) + "_" + v.getVersionNumber(), v.getContent());
        }
        for (LegalDocument doc : legalDocuments) {
            if (doc.getExtractedData() != null) {
                allContents.put("legal_" + String.valueOf(doc.getId()), doc.getExtractedData());
            }
        }

        // 两两对比检测矛盾
        List<String> keys = new ArrayList<>(allContents.keySet());
        for (int i = 0; i < keys.size(); i++) {
            for (int j = i + 1; j < keys.size(); j++) {
                String key1 = keys.get(i);
                String key2 = keys.get(j);
                String content1 = allContents.get(key1);
                String content2 = allContents.get(key2);

                // 金额矛盾检测
                detectAmountContradictions(caseId, key1, key2, content1, content2, contradictions);

                // 日期矛盾检测（符合起诉书七何要素）
                detectDateContradictions(caseId, key1, key2, content1, content2, contradictions);

                // 当事人矛盾检测
                detectPartyContradictions(caseId, key1, key2, content1, content2, contradictions);

                // 罪名矛盾检测
                detectCrimeContradictions(caseId, key1, key2, content1, content2, contradictions);

                // 证据矛盾检测
                detectEvidenceContradictions(caseId, key1, key2, content1, content2, contradictions);
            }
        }

        // 保存检测到的矛盾
        for (DocumentContradiction c : contradictions) {
            try {
                contradictionMapper.insert(c);
            } catch (Exception e) {
                // 可能已存在，跳过
            }
        }

        return buildContradictionResult(contradictions);
    }

    @Override
    public Object analyzeChangeRisk(Long documentId, Integer versionFrom, Integer versionTo) {
        CaseDocumentVersion fromVersion = versionMapper.selectVersionByDocumentIdAndVersion(documentId, versionFrom);
        CaseDocumentVersion toVersion = versionMapper.selectVersionByDocumentIdAndVersion(documentId, versionTo);
        
        if (fromVersion == null || toVersion == null) {
            return Collections.emptyMap();
        }

        // 获取文书类型
        LegalDocument legalDoc = legalDocumentMapper.selectByDocumentId(documentId);
        String docType = legalDoc != null ? legalDoc.getDocumentType() : null;

        return analyzeChangeRisk(fromVersion.getContent(), toVersion.getContent(), docType);
    }

    /**
     * 分析变更风险 - 增强版
     */
    private Map<String, Object> analyzeChangeRisk(String oldContent, String newContent, String docType) {
        Map<String, Object> risk = new HashMap<>();
        List<Map<String, Object>> warnings = new ArrayList<>();
        int riskLevel = 0; // 0-低风险 1-中风险 2-高风险

        String oldC = oldContent != null ? oldContent : "";
        String newC = newContent != null ? newContent : "";

        // 1. 金额重大变更检测（高风险）
        Map<String, List<String>> oldAmounts = extractStructuredAmounts(oldC);
        Map<String, List<String>> newAmounts = extractStructuredAmounts(newC);
        for (String context : oldAmounts.keySet()) {
            if (newAmounts.containsKey(context)) {
                List<String> oldVals = oldAmounts.get(context);
                List<String> newVals = newAmounts.get(context);
                for (int i = 0; i < Math.min(oldVals.size(), newVals.size()); i++) {
                    if (!oldVals.get(i).equals(newVals.get(i))) {
                        BigDecimal oldVal = parseAmount(oldVals.get(i));
                        BigDecimal newVal = parseAmount(newVals.get(i));
                        if (oldVal != null && newVal != null) {
                            double changeRate = Math.abs(newVal.subtract(oldVal).divide(oldVal, 4, BigDecimal.ROUND_HALF_UP).doubleValue());
                            if (changeRate > 0.1) { // 超过10%变化
                                warnings.add(Map.of(
                                        "type", "amount",
                                        "level", changeRate > 0.5 ? "high" : "medium",
                                        "message", "金额变更：" + oldVals.get(i) + " → " + newVals.get(i),
                                        "context", context,
                                        "changeRate", String.format("%.1f%%", changeRate * 100)
                                ));
                                riskLevel = Math.max(riskLevel, changeRate > 0.5 ? 2 : 1);
                            }
                        }
                    }
                }
            }
        }

        // 2. 日期逻辑矛盾检测
        List<String> oldDates = extractDates(oldC);
        List<String> newDates = extractDates(newC);
        
        // 检查案件时间线矛盾
        if (!oldDates.isEmpty() && !newDates.isEmpty()) {
            // 新版本中出现旧版本没有的日期
            Set<String> addedDates = new HashSet<>(newDates);
            addedDates.removeAll(oldDates);
            if (!addedDates.isEmpty()) {
                warnings.add(Map.of(
                        "type", "date",
                        "level", "medium",
                        "message", "新增日期要素：" + String.join(", ", addedDates)
                ));
            }
            
            // 检查日期顺序矛盾
            String earliestOld = findEarliestDate(oldDates);
            String earliestNew = findEarliestDate(newDates);
            if (earliestOld != null && earliestNew != null && !earliestOld.equals(earliestNew)) {
                riskLevel = Math.max(riskLevel, 1);
            }
        }

        // 3. 当事人信息变更检测（高风险）
        Map<String, String> oldParties = extractStructuredParties(oldC);
        Map<String, String> newParties = extractStructuredParties(newC);
        for (String role : oldParties.keySet()) {
            if (newParties.containsKey(role) && !oldParties.get(role).equals(newParties.get(role))) {
                warnings.add(Map.of(
                        "type", "party",
                        "level", "high",
                        "message", "当事人变更：" + role + " - " + oldParties.get(role) + " → " + newParties.get(role)
                ));
                riskLevel = 2;
            }
        }

        // 4. 罪名变更检测（高风险）
        String oldCrime = extractCrime(oldC);
        String newCrime = extractCrime(newC);
        if (oldCrime != null && newCrime != null && !oldCrime.equals(newCrime)) {
            warnings.add(Map.of(
                    "type", "crime",
                    "level", "high",
                    "message", "指控罪名变更：" + oldCrime + " → " + newCrime
            ));
            riskLevel = 2;
        }

        // 5. 内容长度异常检测
        int oldLen = oldC.length();
        int newLen = newC.length();
        if (oldLen > 0) {
            double changeRatio = Math.abs((double)(newLen - oldLen) / oldLen);
            if (changeRatio > 0.5) {
                warnings.add(Map.of(
                        "type", "length",
                        "level", "medium",
                        "message", "内容长度变化超过50%",
                        "changeRate", String.format("%.1f%%", changeRatio * 100)
                ));
                riskLevel = Math.max(riskLevel, 1);
            }
        }

        // 6. 风险关键词检测
        for (String keyword : RISK_KEYWORDS.keySet()) {
            if (newC.contains(keyword) && !oldC.contains(keyword)) {
                int level = RISK_KEYWORDS.get(keyword);
                warnings.add(Map.of(
                        "type", "keyword",
                        "level", level == 2 ? "high" : "low",
                        "message", "新增敏感词：" + keyword
                ));
                riskLevel = Math.max(riskLevel, level);
            }
        }

        // 7. 基于文书类型的专项检测
        if ("INDICTMENT".equals(docType)) {
            // 起诉书专项检测
            detectIndictmentSpecificRisks(oldC, newC, warnings);
        }

        risk.put("riskLevel", riskLevel);
        risk.put("riskLevelName", riskLevel == 0 ? "无风险" : (riskLevel == 1 ? "中风险" : "高风险"));
        risk.put("riskLevelColor", riskLevel == 0 ? "#67c23a" : (riskLevel == 1 ? "#e6a23c" : "#f56c6c"));
        risk.put("warnings", warnings);
        risk.put("summary", Map.of(
                "totalWarnings", warnings.size(),
                "highRisk", warnings.stream().filter(w -> "high".equals(w.get("level"))).count(),
                "mediumRisk", warnings.stream().filter(w -> "medium".equals(w.get("level"))).count(),
                "lowRisk", warnings.stream().filter(w -> "low".equals(w.get("level"))).count()
        ));

        return risk;
    }

    /**
     * 起诉书专项风险检测
     */
    private void detectIndictmentSpecificRisks(String oldContent, String newContent, List<Map<String, Object>> warnings) {
        // 检测事实要素变化
        String[] factPatterns = {"经依法审查查明", "本院认为", "犯罪事实"};
        for (String pattern : factPatterns) {
            boolean oldHas = oldContent.contains(pattern);
            boolean newHas = newContent.contains(pattern);
            if (!oldHas && newHas) {
                warnings.add(Map.of(
                        "type", "structure",
                        "level", "medium",
                        "message", "新增核心段落：" + pattern
                ));
            }
        }

        // 检测证据变化
        List<String> oldEvidence = extractEvidence(oldContent);
        List<String> newEvidence = extractEvidence(newContent);
        if (oldEvidence.size() != newEvidence.size()) {
            warnings.add(Map.of(
                    "type", "evidence",
                    "level", "medium",
                    "message", "证据数量变化：" + oldEvidence.size() + " → " + newEvidence.size()
            ));
        }
    }

    // ==================== 矛盾检测方法 ====================

    /**
     * 检测金额矛盾
     */
    private void detectAmountContradictions(Long caseId, String docKey1, String docKey2, 
            String content1, String content2, List<DocumentContradiction> contradictions) {
        Map<String, List<String>> amounts1 = extractStructuredAmounts(content1);
        Map<String, List<String>> amounts2 = extractStructuredAmounts(content2);

        for (String context : amounts1.keySet()) {
            if (amounts2.containsKey(context)) {
                List<String> vals1 = amounts1.get(context);
                List<String> vals2 = amounts2.get(context);
                for (int i = 0; i < Math.min(vals1.size(), vals2.size()); i++) {
                    if (!vals1.get(i).equals(vals2.get(i))) {
                        BigDecimal v1 = parseAmount(vals1.get(i));
                        BigDecimal v2 = parseAmount(vals2.get(i));
                        if (v1 != null && v2 != null && v1.compareTo(v2) != 0) {
                            DocumentContradiction c = createContradiction(caseId, docKey1, docKey2, 
                                    DocumentContradiction.TYPE_AMOUNT,
                                    "金额矛盾（" + context + "）：" + vals1.get(i) + " ≠ " + vals2.get(i),
                                    DocumentContradiction.SEVERITY_ERROR,
                                    "相同金额要素存在差异"
                            );
                            contradictions.add(c);
                        }
                    }
                }
            }
        }
    }

    /**
     * 检测日期矛盾
     */
    private void detectDateContradictions(Long caseId, String docKey1, String docKey2,
            String content1, String content2, List<DocumentContradiction> contradictions) {
        List<String> dates1 = extractDates(content1);
        List<String> dates2 = extractDates(content2);

        for (String d1 : dates1) {
            for (String d2 : dates2) {
                // 检查是否是同一事件的不同日期
                if (!d1.equals(d2) && isSameYear(d1, d2)) {
                    DocumentContradiction c = createContradiction(caseId, docKey1, docKey2,
                            DocumentContradiction.TYPE_DATE,
                            "日期矛盾：" + d1 + " ≠ " + d2,
                            DocumentContradiction.SEVERITY_WARNING,
                            "同一要素日期不一致"
                    );
                    contradictions.add(c);
                }
            }
        }
    }

    /**
     * 检测当事人矛盾
     */
    private void detectPartyContradictions(Long caseId, String docKey1, String docKey2,
            String content1, String content2, List<DocumentContradiction> contradictions) {
        Map<String, String> parties1 = extractStructuredParties(content1);
        Map<String, String> parties2 = extractStructuredParties(content2);

        for (String role : parties1.keySet()) {
            if (parties2.containsKey(role)) {
                String p1 = parties1.get(role);
                String p2 = parties2.get(role);
                if (!p1.equals(p2)) {
                    DocumentContradiction c = createContradiction(caseId, docKey1, docKey2,
                            DocumentContradiction.TYPE_PARTY,
                            "当事人矛盾（" + role + "）：" + p1 + " ≠ " + p2,
                            DocumentContradiction.SEVERITY_ERROR,
                            "同一角色当事人信息不一致"
                    );
                    contradictions.add(c);
                }
            }
        }
    }

    /**
     * 检测罪名矛盾
     */
    private void detectCrimeContradictions(Long caseId, String docKey1, String docKey2,
            String content1, String content2, List<DocumentContradiction> contradictions) {
        String crime1 = extractCrime(content1);
        String crime2 = extractCrime(content2);

        if (crime1 != null && crime2 != null && !crime1.equals(crime2)) {
            DocumentContradiction c = createContradiction(caseId, docKey1, docKey2,
                    DocumentContradiction.TYPE_CRIME,
                    "罪名矛盾：" + crime1 + " ≠ " + crime2,
                    DocumentContradiction.SEVERITY_ERROR,
                    "指控罪名不一致"
            );
            contradictions.add(c);
        }
    }

    /**
     * 检测证据矛盾
     */
    private void detectEvidenceContradictions(Long caseId, String docKey1, String docKey2,
            String content1, String content2, List<DocumentContradiction> contradictions) {
        List<String> evidence1 = extractEvidence(content1);
        List<String> evidence2 = extractEvidence(content2);

        if (evidence1.size() != evidence2.size()) {
            DocumentContradiction c = createContradiction(caseId, docKey1, docKey2,
                    DocumentContradiction.TYPE_EVIDENCE,
                    "证据数量矛盾：" + evidence1.size() + " ≠ " + evidence2.size(),
                    DocumentContradiction.SEVERITY_WARNING,
                    "证据数量不一致"
            );
            contradictions.add(c);
        }
    }

    /**
     * 创建矛盾记录
     */
    private DocumentContradiction createContradiction(Long caseId, String docKey1, String docKey2,
            String type, String content, String severity, String detail) {
        DocumentContradiction c = new DocumentContradiction();
        c.setCaseId(caseId);
        c.setContradictionType(type);
        c.setContradictionContent(content);
        c.setSeverity(severity);
        c.setDetail(detail);
        c.setDetectedBy(DocumentContradiction.DETECTED_AUTO);
        c.setStatus(DocumentContradiction.STATUS_DETECTED);
        c.setCreateTime(java.time.LocalDateTime.now());
        return c;
    }

    /**
     * 构建矛盾检测结果
     */
    private Map<String, Object> buildContradictionResult(List<DocumentContradiction> contradictions) {
        return Map.of(
                "totalCount", contradictions.size(),
                "contradictions", contradictions,
                "severitySummary", Map.of(
                        "error", contradictions.stream().filter(c -> DocumentContradiction.SEVERITY_ERROR.equals(c.getSeverity())).count(),
                        "warning", contradictions.stream().filter(c -> DocumentContradiction.SEVERITY_WARNING.equals(c.getSeverity())).count(),
                        "info", contradictions.stream().filter(c -> DocumentContradiction.SEVERITY_INFO.equals(c.getSeverity())).count()
                ),
                "typeSummary", buildTypeSummary(contradictions),
                "recommendations", generateRecommendations(contradictions)
        );
    }

    private Map<String, Long> buildTypeSummary(List<DocumentContradiction> contradictions) {
        Map<String, Long> summary = new HashMap<>();
        for (DocumentContradiction c : contradictions) {
            summary.merge(c.getContradictionType(), 1L, Long::sum);
        }
        return summary;
    }

    private List<String> generateRecommendations(List<DocumentContradiction> contradictions) {
        List<String> recommendations = new ArrayList<>();
        
        if (contradictions.stream().anyMatch(c -> DocumentContradiction.TYPE_AMOUNT.equals(c.getContradictionType()))) {
            recommendations.add("金额存在矛盾，请核实相关证据材料");
        }
        if (contradictions.stream().anyMatch(c -> DocumentContradiction.TYPE_DATE.equals(c.getContradictionType()))) {
            recommendations.add("日期存在矛盾，请核对事实要素");
        }
        if (contradictions.stream().anyMatch(c -> DocumentContradiction.TYPE_PARTY.equals(c.getContradictionType()))) {
            recommendations.add("当事人信息存在矛盾，请核实身份信息");
        }
        if (contradictions.stream().anyMatch(c -> DocumentContradiction.TYPE_CRIME.equals(c.getContradictionType()))) {
            recommendations.add("罪名指控存在矛盾，请重新审查案件定性");
        }
        if (contradictions.stream().anyMatch(c -> DocumentContradiction.TYPE_EVIDENCE.equals(c.getContradictionType()))) {
            recommendations.add("证据存在矛盾，请核对证据清单");
        }
        
        if (recommendations.isEmpty()) {
            recommendations.add("未检测到明显矛盾，建议继续审查");
        }
        
        return recommendations;
    }

    // ==================== 数据提取辅助方法 ====================

    /**
     * 提取结构化金额
     */
    private Map<String, List<String>> extractStructuredAmounts(String content) {
        Map<String, List<String>> result = new HashMap<>();
        if (content == null) return result;

        // 按上下文分类提取
        String[] contexts = {"盗窃", "诈骗", "受贿", "行贿", "损失", "赔偿", "金额", "数额", "共计"};
        for (String ctx : contexts) {
            if (content.contains(ctx)) {
                Pattern p = Pattern.compile(ctx + "[^0-9]*([¥￥$]?[\\d,]+(?:\\.[\\d]{1,2})?)\\s*(?:元|万元|万)?");
                Matcher m = p.matcher(content);
                List<String> amounts = new ArrayList<>();
                while (m.find()) {
                    amounts.add(m.group(1));
                }
                if (!amounts.isEmpty()) {
                    result.put(ctx, amounts);
                }
            }
        }

        // 全局提取（兜底）
        if (result.isEmpty()) {
            List<String> allAmounts = extractAmounts(content);
            if (!allAmounts.isEmpty()) {
                result.put("全局", allAmounts);
            }
        }

        return result;
    }

    /**
     * 提取金额列表
     */
    private List<String> extractAmounts(String content) {
        List<String> amounts = new ArrayList<>();
        if (content == null) return amounts;
        
        Matcher matcher = AMOUNT_PATTERN.matcher(content);
        while (matcher.find()) {
            amounts.add(matcher.group(1));
        }
        return amounts;
    }

    /**
     * 提取结构化日期
     */
    private Map<String, String> extractStructuredDates(String content) {
        Map<String, String> result = new HashMap<>();
        if (content == null) return result;

        String[] dateTypes = {"犯罪时间", "案发时间", "立案时间", "拘留时间", "逮捕时间", "起诉时间"};
        for (String type : dateTypes) {
            Pattern p = Pattern.compile(type + "[：:]?\\s*(\\d{4}[年\\-]\\d{1,2}[月\\-]\\d{1,2}[日]?)");
            Matcher m = p.matcher(content);
            if (m.find()) {
                result.put(type, m.group(1));
            }
        }

        // 兜底：提取第一个日期
        if (result.isEmpty()) {
            List<String> dates = extractDates(content);
            if (!dates.isEmpty()) {
                result.put("首要日期", dates.get(0));
            }
        }

        return result;
    }

    /**
     * 提取日期列表
     */
    private List<String> extractDates(String content) {
        List<String> dates = new ArrayList<>();
        if (content == null) return dates;
        
        Matcher matcher = DATE_PATTERN.matcher(content);
        while (matcher.find()) {
            dates.add(matcher.group(1));
        }
        return dates;
    }

    /**
     * 提取结构化当事人
     */
    private Map<String, String> extractStructuredParties(String content) {
        Map<String, String> parties = new HashMap<>();
        if (content == null) return parties;

        String[] roles = {"被告人", "犯罪嫌疑人", "上诉人", "被上诉人", "原告", "被告", "被害人"};
        for (String role : roles) {
            Pattern p = Pattern.compile(role + "\\s*([\\u4e00-\\u9fa5]{2,4})(?:，|,|。|\\n|$)");
            Matcher m = p.matcher(content);
            if (m.find()) {
                parties.put(role, m.group(1));
            }
        }

        return parties;
    }

    /**
     * 提取罪名
     */
    private String extractCrime(String content) {
        if (content == null) return null;
        
        Matcher matcher = CRIME_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group(5);
        }
        return null;
    }

    /**
     * 提取证据列表
     */
    private List<String> extractEvidence(String content) {
        List<String> evidence = new ArrayList<>();
        if (content == null) return evidence;
        
        Matcher matcher = EVIDENCE_PATTERN.matcher(content);
        while (matcher.find()) {
            evidence.add(matcher.group(2).trim());
        }
        return evidence;
    }

    /**
     * 提取关键要素变化
     */
    private Map<String, Object> extractKeyElementsChanges(String oldContent, String newContent, String docType) {
        Map<String, Object> changes = new HashMap<>();

        // 金额要素
        Map<String, List<String>> oldAmounts = extractStructuredAmounts(oldContent);
        Map<String, List<String>> newAmounts = extractStructuredAmounts(newContent);
        changes.put("amountChanges", compareStructuredDataList(oldAmounts, newAmounts));

        // 日期要素
        Map<String, String> oldDates = extractStructuredDates(oldContent);
        Map<String, String> newDates = extractStructuredDates(newContent);
        changes.put("dateChanges", compareStructuredDataMap(oldDates, newDates));

        // 当事人要素
        Map<String, String> oldParties = extractStructuredParties(oldContent);
        Map<String, String> newParties = extractStructuredParties(newContent);
        changes.put("partyChanges", compareStructuredDataMap(oldParties, newParties));

        // 罪名要素
        String oldCrime = extractCrime(oldContent);
        String newCrime = extractCrime(newContent);
        changes.put("crimeChange", Map.of("old", oldCrime, "new", newCrime, "changed", !Objects.equals(oldCrime, newCrime)));

        // 证据要素
        List<String> oldEvidence = extractEvidence(oldContent);
        List<String> newEvidence = extractEvidence(newContent);
        changes.put("evidenceChange", Map.of(
                "old", oldEvidence, "new", newEvidence,
                "added", difference(newEvidence, oldEvidence),
                "removed", difference(oldEvidence, newEvidence)
        ));

        return changes;
    }

    private List<String> compareAmounts(Map<String, List<String>> oldMap, Map<String, List<String>> newMap) {
        List<String> result = new ArrayList<>();
        for (String key : newMap.keySet()) {
            if (oldMap.containsKey(key)) {
                List<String> oldVals = oldMap.get(key);
                List<String> newVals = newMap.get(key);
                for (int i = 0; i < Math.min(oldVals.size(), newVals.size()); i++) {
                    if (!oldVals.get(i).equals(newVals.get(i))) {
                        result.add(key + "：" + oldVals.get(i) + " → " + newVals.get(i));
                    }
                }
            } else {
                result.add("新增" + key + "：" + String.join("、", newMap.get(key)));
            }
        }
        return result;
    }

    private List<String> compareDates(Map<String, String> oldMap, Map<String, String> newMap) {
        List<String> result = new ArrayList<>();
        for (String key : newMap.keySet()) {
            if (oldMap.containsKey(key)) {
                if (!oldMap.get(key).equals(newMap.get(key))) {
                    result.add(key + "：" + oldMap.get(key) + " → " + newMap.get(key));
                }
            } else {
                result.add("新增" + key + "：" + newMap.get(key));
            }
        }
        return result;
    }

    private List<String> compareParties(Map<String, String> oldMap, Map<String, String> newMap) {
        List<String> result = new ArrayList<>();
        for (String key : newMap.keySet()) {
            if (oldMap.containsKey(key)) {
                if (!oldMap.get(key).equals(newMap.get(key))) {
                    result.add(key + "：" + oldMap.get(key) + " → " + newMap.get(key));
                }
            } else {
                result.add("新增" + key + "：" + newMap.get(key));
            }
        }
        return result;
    }

    private <T> Map<String, Object> compareStructuredDataList(Map<?, List<T>> oldMap, Map<?, List<T>> newMap) {
        return Map.of(
                "old", oldMap,
                "new", newMap,
                "changed", !oldMap.equals(newMap)
        );
    }

    private <T> Map<String, Object> compareStructuredDataMap(Map<?, T> oldMap, Map<?, T> newMap) {
        return Map.of(
                "old", oldMap,
                "new", newMap,
                "changed", !oldMap.equals(newMap)
        );
    }

    private <T> List<T> difference(List<T> list1, List<T> list2) {
        List<T> result = new ArrayList<>(list1);
        result.removeAll(list2);
        return result;
    }

    private BigDecimal parseAmount(String amount) {
        if (amount == null) return null;
        try {
            String cleaned = amount.replaceAll("[¥￥$,，]", "");
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean isSameYear(String date1, String date2) {
        try {
            String year1 = date1.substring(0, 4);
            String year2 = date2.substring(0, 4);
            return year1.equals(year2);
        } catch (Exception e) {
            return false;
        }
    }

    private String findEarliestDate(List<String> dates) {
        if (dates == null || dates.isEmpty()) return null;
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
        LocalDate earliest = null;
        
        for (String date : dates) {
            try {
                // 标准化日期格式
                String normalized = date.replaceAll("[\\-]", "年").replace("日", "日");
                if (!normalized.contains("年")) {
                    normalized = "2024年" + normalized;
                }
                LocalDate d = LocalDate.parse(normalized, formatter);
                if (earliest == null || d.isBefore(earliest)) {
                    earliest = d;
                }
            } catch (DateTimeParseException e) {
                // 忽略解析失败的日期
            }
        }
        
        return earliest != null ? earliest.format(formatter) : null;
    }

    private double calculateChangeRate(String oldContent, String newContent) {
        int oldLen = oldContent != null ? oldContent.length() : 0;
        int newLen = newContent != null ? newContent.length() : 0;
        if (oldLen == 0) return 0;
        return (double) (newLen - oldLen) / oldLen * 100;
    }

    private int countLines(String content) {
        if (content == null || content.isEmpty()) return 0;
        return content.split("\n").length;
    }
}
