package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Legal document entity
 */
@TableName("legal_document")
public class LegalDocument {
    
    // 解析状态常量
    public static final String PARSE_STATUS_PENDING = "PENDING";
    public static final String PARSE_STATUS_PARSING = "PARSING";
    public static final String PARSE_STATUS_PARSED = "PARSED";
    public static final String PARSE_STATUS_FAILED = "FAILED";
    
    // 文档类型常量
    public static final String DOCUMENT_TYPE_INDICTMENT = "INDICTMENT";
    public static final String DOCUMENT_TYPE_JUDGMENT = "JUDGMENT";
    public static final String DOCUMENT_TYPE_RULING = "RULING";
    public static final String DOCUMENT_TYPE_DECISION = "DECISION";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("case_id")
    private Long caseId;

    @TableField("case_name")
    private String caseName;

    @TableField("document_no")
    private String documentNo;

    @TableField("document_type")
    private String documentType;

    @TableField("document_category")
    private String documentCategory;

    @TableField("file_name")
    private String fileName;

    @TableField("file_path")
    private String filePath;

    @TableField("file_size")
    private Long fileSize;

    @TableField("file_md5")
    private String fileMd5;

    @TableField("file_extension")
    private String fileExtension;

    @TableField("page_count")
    private Integer pageCount;

    @TableField("parse_status")
    private String parseStatus;

    @TableField("parsed_at")
    private LocalDateTime parsedAt;

    @TableField("parse_error")
    private String parseError;

    @TableField("is_scanned")
    private Boolean isScanned;

    @TableField("extracted_data")
    private String extractedData;

    @TableField("extraction_summary")
    private String extractionSummary;

    @TableField("version")
    private Integer version;

    @TableField("previous_version")
    private Integer previousVersion;

    @TableField("uploaded_by")
    private String uploadedBy;

    @TableField("uploaded_at")
    private LocalDateTime uploadedAt;

    @TableField("update_time")
    private LocalDateTime updateTime;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    // Getter and Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }

    public String getCaseName() { return caseName; }
    public void setCaseName(String caseName) { this.caseName = caseName; }

    public String getDocumentNo() { return documentNo; }
    public void setDocumentNo(String documentNo) { this.documentNo = documentNo; }

    public String getDocumentType() { return documentType; }
    public void setDocumentType(String documentType) { this.documentType = documentType; }

    public String getDocumentCategory() { return documentCategory; }
    public void setDocumentCategory(String documentCategory) { this.documentCategory = documentCategory; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public String getFileMd5() { return fileMd5; }
    public void setFileMd5(String fileMd5) { this.fileMd5 = fileMd5; }

    public String getFileExtension() { return fileExtension; }
    public void setFileExtension(String fileExtension) { this.fileExtension = fileExtension; }

    public Integer getPageCount() { return pageCount; }
    public void setPageCount(Integer pageCount) { this.pageCount = pageCount; }

    public String getParseStatus() { return parseStatus; }
    public void setParseStatus(String parseStatus) { this.parseStatus = parseStatus; }

    public LocalDateTime getParsedAt() { return parsedAt; }
    public void setParsedAt(LocalDateTime parsedAt) { this.parsedAt = parsedAt; }

    public String getParseError() { return parseError; }
    public void setParseError(String parseError) { this.parseError = parseError; }

    public Boolean getIsScanned() { return isScanned; }
    public void setIsScanned(Boolean isScanned) { this.isScanned = isScanned; }

    public String getExtractedData() { return extractedData; }
    public void setExtractedData(String extractedData) { this.extractedData = extractedData; }

    public String getExtractionSummary() { return extractionSummary; }
    public void setExtractionSummary(String extractionSummary) { this.extractionSummary = extractionSummary; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public Integer getPreviousVersion() { return previousVersion; }
    public void setPreviousVersion(Integer previousVersion) { this.previousVersion = previousVersion; }

    public String getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}
