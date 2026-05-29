package com.legal.government.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.LegalDocument;
import com.legal.government.mapper.LegalDocumentMapper;
import com.legal.government.service.DocumentUploadService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 文书上传服务实现类
 */
@Slf4j
@Service
@Transactional
public class DocumentUploadServiceImpl extends ServiceImpl<LegalDocumentMapper, LegalDocument>
        implements DocumentUploadService {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    // 配置文件存储目录（可配置）
    private static final String UPLOAD_DIR = System.getProperty("user.home") + "/legal_documents/";

    // 支持的文档类型
    private static final String[] ALLOWED_EXTENSIONS = {".pdf", ".docx", ".doc", ".jpg", ".jpeg", ".png"};

    @Override
    public Long uploadDocument(String caseId, String fileName, byte[] fileBytes, String uploadedBy) {
        try {
            // 1. 验证文件格式
            if (!validateFileFormat(fileName)) {
                throw new IllegalArgumentException("不支持的文件格式: " + fileName);
            }

            // 2. 计算文件MD5（去重）
            String md5 = DigestUtils.md5Hex(fileBytes);

            // 3. 检查重复文件
            LegalDocument existing = this.baseMapper.selectByMd5(md5);
            if (existing != null && existing.getDeleted() == 0) {
                log.warn("检测到重复文件，跳过上传: md5={}", md5);
                return existing.getId();
            }

            // 4. 创建存储目录（如果不存在）
            Path uploadPath = Paths.get(UPLOAD_DIR, caseId);
            Files.createDirectories(uploadPath);

            // 5. 保存文件
            String storedFileName = System.currentTimeMillis() + "_" + fileName;
            Path filePath = uploadPath.resolve(storedFileName);
            try (FileOutputStream fos = new FileOutputStream(filePath.toFile())) {
                fos.write(fileBytes);
            }

            // 6. 创建文书记录
            LegalDocument document = new LegalDocument();
            document.setCaseId(Long.parseLong(caseId));
            document.setDocumentType(detectDocumentType(fileName));
            document.setFileName(fileName);
            document.setFilePath(filePath.toString());
            document.setFileSize((long) fileBytes.length);
            document.setFileMd5(md5);
            document.setFileExtension(getFileExtension(fileName));
            document.setPageCount(0); // 后续解析时更新
            document.setParseStatus(LegalDocument.PARSE_STATUS_PENDING);
            document.setIsScanned(false);
            document.setUploadedBy(uploadedBy);
            document.setUploadedAt(LocalDateTime.now());
            document.setVersion(1);

            this.save(document);
            log.info("文书上传成功: id={}, caseId={}, fileName={}", document.getId(), caseId, fileName);

            // 7. TODO: 异步触发解析任务（消息队列）
            // documentParseTaskService.scheduleParse(document.getId());

            return document.getId();

        } catch (IOException e) {
            log.error("文件上传失败: caseId={}, fileName={}", caseId, fileName, e);
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public List<Long> batchUploadDocuments(String caseId, List<File> files, String uploadedBy) {
        List<Long> documentIds = new ArrayList<>();
        for (File file : files) {
            try {
                byte[] fileBytes = java.nio.file.Files.readAllBytes(file.toPath());
                Long docId = this.uploadDocument(caseId, file.getName(), fileBytes, uploadedBy);
                documentIds.add(docId);
            } catch (IOException e) {
                log.error("批量上传失败: caseId={}, fileName={}", caseId, file.getName(), e);
            }
        }
        return documentIds;
    }

    @Override
    public boolean validateFileFormat(String fileName) {
        String ext = getFileExtension(fileName).toLowerCase();
        for (String allowed : ALLOWED_EXTENSIONS) {
            if (allowed.equals(ext)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String calculateFileMD5(byte[] fileBytes) {
        return DigestUtils.md5Hex(fileBytes);
    }

    @Override
    public boolean isDuplicateFile(String md5) {
        LegalDocument doc = this.baseMapper.selectByMd5(md5);
        return doc != null && doc.getDeleted() == 0;
    }

    /**
     * 根据文件名推断文书类型（简单实现）
     */
    private String detectDocumentType(String fileName) {
        String name = fileName.toLowerCase();
        if (name.contains("起诉书")) {
            return "起诉书";
        } else if (name.contains("判决书")) {
            return "判决书";
        } else if (name.contains("起诉意见书") || name.contains("意见书")) {
            return "起诉意见书";
        } else if (name.contains("不起诉")) {
            return "不起诉决定书";
        } else {
            return "其他";
        }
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
}
