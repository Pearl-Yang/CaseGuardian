package com.legal.government.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.government.entity.DocumentTypeConfig;
import com.legal.government.entity.LegalDocument;
import com.legal.government.mapper.DocumentTypeConfigMapper;
import com.legal.government.mapper.LegalDocumentMapper;
import com.legal.government.service.DocumentParseService;
import com.legal.government.service.NlpExtractionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 文档解析服务实现
 */
@Slf4j
@Service
public class DocumentParseServiceImpl implements DocumentParseService {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private LegalDocumentMapper documentMapper;

    @Autowired
    private DocumentTypeConfigMapper typeConfigMapper;

    @Autowired
    private NlpExtractionService nlpExtractionService;

    @Override
    public CompletableFuture<Map<String, Object>> parseDocumentAsync(Long documentId) {
        return CompletableFuture.supplyAsync(() -> parseDocument(documentId));
    }

    @Override
    public Map<String, Object> parseDocument(Long documentId) {
        long startTime = System.currentTimeMillis();

        // 1. 查询文书记录
        LegalDocument document = documentMapper.selectById(documentId);
        if (document == null) {
            throw new IllegalArgumentException("文书不存在: " + documentId);
        }

        try {
            // 2. 更新状态为解析中
            updateParseStatus(documentId, LegalDocument.PARSE_STATUS_PARSING, null);

            // 3. 读取文件内容
            String text = readFileContent(document.getFilePath());

            // 4. 识别文书类型
            String detectedType = classifyDocumentType(text);
            if (detectedType != null && !detectedType.equals(document.getDocumentType())) {
                document.setDocumentType(detectedType);
                log.info("自动识别文书类型: {} -> {}", document.getFileName(), detectedType);
            }

            // 5. 获取文书类型配置
            DocumentTypeConfig config = typeConfigMapper.selectByDocCode(detectedType);

            // 6. NLP提取
            Map<String, Object> extractedData = nlpExtractionService.extract(text, detectedType, config);

            // 7. 更新文书记录
            document.setExtractedData(toJson(extractedData));
            document.setExtractionSummary(toJson(buildExtractionSummary(extractedData)));
            document.setParsedAt(LocalDateTime.now());
            document.setParseStatus(LegalDocument.PARSE_STATUS_PARSED);
            documentMapper.updateById(document);

            long duration = System.currentTimeMillis() - startTime;
            log.info("文档解析完成: id={}, type={}, duration={}ms", documentId, detectedType, duration);

            return extractedData;

        } catch (Exception e) {
            log.error("文档解析失败: id={}", documentId, e);
            updateParseStatus(documentId, LegalDocument.PARSE_STATUS_FAILED, e.getMessage());
            throw new RuntimeException("文档解析失败", e);
        }
    }

    @Override
    public Map<String, Object> extractFromText(String text, String documentType) {
        DocumentTypeConfig config = typeConfigMapper.selectByDocCode(documentType);
        return nlpExtractionService.extract(text, documentType, config);
    }

    @Override
    public String classifyDocumentType(String text) {
        if (text == null || text.isEmpty()) {
            return "其他";
        }

        // 基于关键词识别文书类型
        if (containsAny(text, "起诉书", "提起公诉", "本院认为", "公诉机关")) {
            if (containsAny(text, "判决如下", "判处", "刑事判决")) {
                return "判决书";
            }
            return "起诉书";
        }

        if (containsAny(text, "起诉意见书", "移送审查起诉", "侦查终结")) {
            return "起诉意见书";
        }

        if (containsAny(text, "不起诉", "不起诉决定书")) {
            return "不起诉决定书";
        }

        return "其他";
    }

    @Override
    public void updateParseStatus(Long documentId, String status, String error) {
        LegalDocument document = new LegalDocument();
        document.setId(documentId);
        document.setParseStatus(status);
        if (error != null) {
            document.setParseError(error);
        }
        documentMapper.updateById(document);
    }

    // ==================== 私有方法 ====================

    /**
     * 读取文件内容
     */
    private String readFileContent(String filePath) throws Exception {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException("文件不存在: " + filePath);
        }

        String extension = getFileExtension(filePath).toLowerCase();

        switch (extension) {
            case ".pdf":
                return extractPdfText(file);
            case ".docx":
                return extractDocxText(file);
            case ".doc":
                return extractDocText(file); // 需要额外处理
            case ".jpg":
            case ".jpeg":
            case ".png":
                return extractImageText(file); // 需要OCR
            default:
                return new String(Files.readAllBytes(Paths.get(filePath)), "UTF-8");
        }
    }

    /**
     * 提取PDF文本
     */
    private String extractPdfText(File file) throws Exception {
        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(document);
        }
    }

    /**
     * 提取DOCX文本
     */
    private String extractDocxText(File file) throws Exception {
        StringBuilder text = new StringBuilder();
        try (FileInputStream fis = new FileInputStream(file);
             XWPFDocument document = new XWPFDocument(fis)) {
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                text.append(paragraph.getText()).append("\n");
            }
        }
        return text.toString();
    }

    /**
     * 提取DOC文本（简化实现）
     */
    private String extractDocText(File file) {
        // TODO: 使用Apache POI的HWPF处理.doc文件
        log.warn("DOC格式解析需要额外依赖，当前仅返回基础文本");
        return "";
    }

    /**
     * 提取图片文本（OCR）
     */
    private String extractImageText(File file) {
        // TODO: 集成Tesseract OCR或云服务OCR
        log.warn("图片OCR功能待实现");
        return "";
    }

    /**
     * 检查文本是否包含任意关键词
     */
    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
    }

    /**
     * 构建提取摘要
     */
    private Map<String, Object> buildExtractionSummary(Map<String, Object> data) {
        Map<String, Object> summary = new HashMap<>();
        summary.put("total_fields", data.size());
        summary.put("filled_fields", data.size());
        summary.put("missing_fields", 0);
        summary.put("extract_time", System.currentTimeMillis());
        return summary;
    }

    /**
     * 简单JSON序列化（可替换为Jackson）
     */
    private String toJson(Object obj) {
        // 简化实现，生产环境应使用Jackson
        return obj.toString();
    }

    private static class FileNotFoundException extends Exception {
        public FileNotFoundException(String message) {
            super(message);
        }
    }
}
