package com.legal.government.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 增强版文本差异对比工具类
 * 用于对比两个版本之间的文本差异，支持行号跟踪
 * 基于检察院文书制作规范的"无一字无证据"原则设计
 */
public class TextDiffUtil {
    
    /**
     * 文本差异结果
     */
    public static class DiffResult {
        private List<DiffSegment> segments;
        private int totalChanges;
        private int added;
        private int removed;
        private int addedLines;
        private int removedLines;
        private int unchangedLines;
        
        public DiffResult() {
            this.segments = new ArrayList<>();
            this.totalChanges = 0;
            this.added = 0;
            this.removed = 0;
            this.addedLines = 0;
            this.removedLines = 0;
            this.unchangedLines = 0;
        }
        
        public void addSegment(DiffSegment segment) {
            segments.add(segment);
            if (segment.getType() == DiffSegment.Type.ADDED) {
                added += segment.getContent().length();
                addedLines += segment.getContent().split("\n").length;
            }
            if (segment.getType() == DiffSegment.Type.REMOVED) {
                removed += segment.getContent().length();
                removedLines += segment.getContent().split("\n").length;
            }
            if (segment.getType() == DiffSegment.Type.UNCHANGED) {
                unchangedLines += segment.getContent().split("\n").length;
            }
            totalChanges = added + removed;
        }
        
        public List<DiffSegment> getSegments() { return segments; }
        public int getTotalChanges() { return totalChanges; }
        public int getAdded() { return added; }
        public int getRemoved() { return removed; }
        public int getAddedLines() { return addedLines; }
        public int getRemovedLines() { return removedLines; }
        public int getUnchangedLines() { return unchangedLines; }
    }
    
    /**
     * 差异片段
     */
    public static class DiffSegment {
        public enum Type { UNCHANGED, ADDED, REMOVED }
        
        private Type type;
        private String content;
        private int startIndex;
        private int endIndex;
        private int startLine;
        private int endLine;
        private int lineNumber;  // 起始行号
        
        public DiffSegment(Type type, String content, int startIndex) {
            this.type = type;
            this.content = content;
            this.startIndex = startIndex;
            this.endIndex = startIndex + content.length();
            this.startLine = 1;
            this.endLine = 1;
            this.lineNumber = 1;
        }
        
        public DiffSegment(Type type, String content, int startIndex, int lineNumber) {
            this.type = type;
            this.content = content;
            this.startIndex = startIndex;
            this.endIndex = startIndex + content.length();
            this.lineNumber = lineNumber;
            
            // 计算结束行号
            int lineCount = content.split("\n").length;
            this.startLine = lineNumber;
            this.endLine = lineNumber + lineCount - 1;
        }
        
        public Type getType() { return type; }
        public String getContent() { return content; }
        public int getStartIndex() { return startIndex; }
        public int getEndIndex() { return endIndex; }
        public int getStartLine() { return startLine; }
        public int getEndLine() { return endLine; }
        public int getLineNumber() { return lineNumber; }
        
        /**
         * 获取差异类型的中文描述
         */
        public String getTypeName() {
            switch (type) {
                case ADDED: return "新增";
                case REMOVED: return "删除";
                case UNCHANGED: return "未变";
                default: return "未知";
            }
        }
        
        /**
         * 获取HTML格式的高亮内容
         */
        public String getHighlightedHtml() {
            switch (type) {
                case ADDED: return "<span class='diff-added'>" + escapeHtml(content) + "</span>";
                case REMOVED: return "<span class='diff-removed'>" + escapeHtml(content) + "</span>";
                case UNCHANGED: return escapeHtml(content);
                default: return escapeHtml(content);
            }
        }
        
        private String escapeHtml(String text) {
            if (text == null) return "";
            return text.replace("&", "&amp;")
                      .replace("<", "&lt;")
                      .replace(">", "&gt;")
                      .replace("\"", "&quot;")
                      .replace("\n", "<br/>");
        }
    }
    
    /**
     * 对比两个字符串的差异（增强版LCS算法）
     * 返回包含所有差异片段的列表
     */
    public static DiffResult computeDiff(String oldText, String newText) {
        DiffResult result = new DiffResult();
        
        if (oldText == null) oldText = "";
        if (newText == null) newText = "";
        
        List<String> oldLines = new ArrayList<>();
        List<String> newLines = new ArrayList<>();
        
        // 按行分割
        String[] oldLinesArr = oldText.split("\n");
        String[] newLinesArr = newText.split("\n");
        for (String line : oldLinesArr) oldLines.add(line);
        for (String line : newLinesArr) newLines.add(line);
        
        // 使用最长公共子序列(LCS)算法
        int m = oldLines.size();
        int n = newLines.size();
        int[][] lcs = new int[m + 1][n + 1];
        
        // 计算LCS长度矩阵
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (oldLines.get(i - 1).equals(newLines.get(j - 1))) {
                    lcs[i][j] = lcs[i - 1][j - 1] + 1;
                } else {
                    lcs[i][j] = Math.max(lcs[i - 1][j], lcs[i][j - 1]);
                }
            }
        }
        
        // 回溯构建差异
        int i = m, j = n;
        List<DiffSegment> segments = new ArrayList<>();
        int currentLine = 1;
        
        while (i > 0 || j > 0) {
            if (i > 0 && j > 0 && oldLines.get(i - 1).equals(newLines.get(j - 1))) {
                // 相同的行
                segments.add(0, new DiffSegment(DiffSegment.Type.UNCHANGED, 
                        oldLines.get(i - 1) + "\n", 
                        segments.size(),
                        currentLine));
                i--;
                j--;
            } else if (j > 0 && (i == 0 || lcs[i][j - 1] >= lcs[i - 1][j])) {
                // 新增的行
                segments.add(0, new DiffSegment(DiffSegment.Type.ADDED, 
                        newLines.get(j - 1) + "\n", 
                        segments.size(),
                        currentLine));
                j--;
            } else if (i > 0 && (j == 0 || lcs[i][j - 1] < lcs[i - 1][j])) {
                // 删除的行
                segments.add(0, new DiffSegment(DiffSegment.Type.REMOVED, 
                        oldLines.get(i - 1) + "\n", 
                        segments.size(),
                        currentLine));
                i--;
            }
        }
        
        // 合并相邻的相同类型片段
        mergeSegments(segments, result);
        
        return result;
    }
    
    /**
     * 对比两个字符串的差异（基于Word的diff-match-patch算法简化版）
     * 更适合检测较小的文本编辑
     */
    public static DiffResult computeWordDiff(String oldText, String newText) {
        DiffResult result = new DiffResult();
        
        if (oldText == null) oldText = "";
        if (newText == null) newText = "";
        
        // 使用简单的字符级差异计算
        char[] oldChars = oldText.toCharArray();
        char[] newChars = newText.toCharArray();
        
        // 简化的LCS实现
        int m = oldChars.length;
        int n = newChars.length;
        int[][] dp = new int[m + 1][n + 1];
        
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (oldChars[i - 1] == newChars[j - 1]) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        
        // 回溯构建差异
        StringBuilder added = new StringBuilder();
        StringBuilder removed = new StringBuilder();
        StringBuilder unchanged = new StringBuilder();
        int i = m, j = n;
        
        while (i > 0 || j > 0) {
            if (i > 0 && j > 0 && oldChars[i - 1] == newChars[j - 1]) {
                // 保持未变
                if (added.length() > 0) {
                    result.addSegment(new DiffSegment(DiffSegment.Type.ADDED, added.toString(), result.getSegments().size()));
                    added.setLength(0);
                }
                if (removed.length() > 0) {
                    result.addSegment(new DiffSegment(DiffSegment.Type.REMOVED, removed.toString(), result.getSegments().size()));
                    removed.setLength(0);
                }
                unchanged.append(oldChars[i - 1]);
                i--;
                j--;
            } else if (j > 0 && (i == 0 || dp[i][j - 1] >= dp[i - 1][j])) {
                // 新增字符
                if (unchanged.length() > 0) {
                    result.addSegment(new DiffSegment(DiffSegment.Type.UNCHANGED, unchanged.toString(), result.getSegments().size()));
                    unchanged.setLength(0);
                }
                if (removed.length() > 0) {
                    result.addSegment(new DiffSegment(DiffSegment.Type.REMOVED, removed.toString(), result.getSegments().size()));
                    removed.setLength(0);
                }
                added.append(newChars[j - 1]);
                j--;
            } else if (i > 0) {
                // 删除字符
                if (unchanged.length() > 0) {
                    result.addSegment(new DiffSegment(DiffSegment.Type.UNCHANGED, unchanged.toString(), result.getSegments().size()));
                    unchanged.setLength(0);
                }
                if (added.length() > 0) {
                    result.addSegment(new DiffSegment(DiffSegment.Type.ADDED, added.toString(), result.getSegments().size()));
                    added.setLength(0);
                }
                removed.append(oldChars[i - 1]);
                i--;
            }
        }
        
        // 处理剩余内容
        if (added.length() > 0) {
            result.addSegment(new DiffSegment(DiffSegment.Type.ADDED, added.toString(), result.getSegments().size()));
        }
        if (removed.length() > 0) {
            result.addSegment(new DiffSegment(DiffSegment.Type.REMOVED, removed.toString(), result.getSegments().size()));
        }
        if (unchanged.length() > 0) {
            result.addSegment(new DiffSegment(DiffSegment.Type.UNCHANGED, unchanged.toString(), result.getSegments().size()));
        }
        
        return result;
    }
    
    /**
     * 合并相邻的相同类型片段
     */
    private static void mergeSegments(List<DiffSegment> segments, DiffResult result) {
        if (segments.isEmpty()) return;
        
        DiffSegment current = segments.get(0);
        StringBuilder mergedContent = new StringBuilder(current.getContent());
        int mergedStartLine = current.getLineNumber();
        
        for (int i = 1; i < segments.size(); i++) {
            DiffSegment next = segments.get(i);
            if (current.getType() == next.getType()) {
                mergedContent.append(next.getContent());
            } else {
                result.addSegment(new DiffSegment(current.getType(), 
                        mergedContent.toString(), 
                        current.getStartIndex(),
                        mergedStartLine));
                current = next;
                mergedContent = new StringBuilder(current.getContent());
                mergedStartLine = current.getLineNumber();
            }
        }
        result.addSegment(new DiffSegment(current.getType(), 
                mergedContent.toString(), current.getStartIndex(), mergedStartLine));
    }
    
    /**
     * 计算MD5哈希
     */
    public static String computeHash(String content) {
        if (content == null) return "";
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(content.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
    
    /**
     * 计算SHA-256哈希（更安全）
     */
    public static String computeSha256(String content) {
        if (content == null) return "";
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(content.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
    
    /**
     * 计算文本相似度（0-1之间）
     */
    public static double computeSimilarity(String text1, String text2) {
        if (text1 == null && text2 == null) return 1.0;
        if (text1 == null || text2 == null) return 0.0;
        if (text1.equals(text2)) return 1.0;
        
        DiffResult diff = computeDiff(text1, text2);
        int maxLen = Math.max(text1.length(), text2.length());
        if (maxLen == 0) return 1.0;
        
        int unchangedChars = diff.getSegments().stream()
                .filter(s -> s.getType() == DiffSegment.Type.UNCHANGED)
                .mapToInt(s -> s.getContent().length())
                .sum();
        
        return (double) unchangedChars / maxLen;
    }
    
    /**
     * 生成侧边栏风格的差异HTML
     * 适合展示起诉书等长文书的对比
     */
    public static String generateSideBySideHtml(String oldText, String newText) {
        DiffResult diff = computeDiff(oldText, newText);
        
        StringBuilder left = new StringBuilder();
        StringBuilder right = new StringBuilder();
        StringBuilder gutter = new StringBuilder();
        
        int lineNum = 1;
        for (DiffSegment segment : diff.getSegments()) {
            String[] lines = segment.getContent().split("\n");
            for (String line : lines) {
                if (line.isEmpty() && lines.length == 1) continue;
                
                gutter.append("<div class='gutter'>").append(lineNum).append("</div>");
                
                switch (segment.getType()) {
                    case UNCHANGED:
                        left.append("<div class='line unchanged'>").append(escapeHtml(line)).append("</div>");
                        right.append("<div class='line unchanged'>").append(escapeHtml(line)).append("</div>");
                        break;
                    case REMOVED:
                        left.append("<div class='line removed'>").append(escapeHtml(line)).append("</div>");
                        right.append("<div class='line empty'></div>");
                        break;
                    case ADDED:
                        left.append("<div class='line empty'></div>");
                        right.append("<div class='line added'>").append(escapeHtml(line)).append("</div>");
                        break;
                }
                lineNum++;
            }
        }
        
        return String.format("""
            <div class='diff-container'>
                <div class='diff-left'>%s</div>
                <div class='diff-gutter'>%s</div>
                <div class='diff-right'>%s</div>
            </div>
            """, left.toString(), gutter.toString(), right.toString());
    }
    
    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace(" ", "&nbsp;");
    }
}
