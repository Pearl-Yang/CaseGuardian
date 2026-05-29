package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

/**
 * Card correction feedback entity
 */
@TableName("card_correction_feedback")
public class CardCorrectionFeedback {
    
    // 纠正类型常量
    public static final String TYPE_WRONG_EXTRACTION = "WRONG_EXTRACTION";
    public static final String TYPE_MISSING_EXTRACTION = "MISSING_EXTRACTION";
    public static final String TYPE_FORMAT_ERROR = "FORMAT_ERROR";
    
    // 训练状态常量
    public static final String TRAINING_PENDING = "PENDING";
    public static final String TRAINING_PROCESSING = "PROCESSING";
    public static final String TRAINING_COMPLETED = "COMPLETED";
    public static final String TRAINING_FAILED = "FAILED";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("fill_record_id")
    private Long fillRecordId;

    @TableField("document_id")
    private Long documentId;

    @TableField("case_id")
    private Long caseId;

    @TableField("card_code")
    private String cardCode;

    @TableField("card_name")
    private String cardName;

    @TableField("original_value")
    private String originalValue;

    @TableField("corrected_value")
    private String correctedValue;

    @TableField("correction_reason")
    private String correctionReason;

    @TableField("correction_type")
    private String correctionType;

    @TableField("correction_detail")
    private String correctionDetail;

    @TableField("corrected_by")
    private String correctedBy;

    @TableField("corrected_at")
    private LocalDateTime correctedAt;

    @TableField("is_used_for_training")
    private Boolean isUsedForTraining;

    @TableField("training_status")
    private String trainingStatus;

    @TableField("trained_at")
    private LocalDateTime trainedAt;

    @TableField("training_batch")
    private String trainingBatch;
    
    @TableField("original_confidence")
    private Double originalConfidence;

    @TableField("deleted")
    @TableLogic
    private Integer deleted;

    // Getter and Setter methods
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFillRecordId() { return fillRecordId; }
    public void setFillRecordId(Long fillRecordId) { this.fillRecordId = fillRecordId; }

    public Long getDocumentId() { return documentId; }
    public void setDocumentId(Long documentId) { this.documentId = documentId; }

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }

    public String getCardCode() { return cardCode; }
    public void setCardCode(String cardCode) { this.cardCode = cardCode; }

    public String getCardName() { return cardName; }
    public void setCardName(String cardName) { this.cardName = cardName; }

    public String getOriginalValue() { return originalValue; }
    public void setOriginalValue(String originalValue) { this.originalValue = originalValue; }

    public String getCorrectedValue() { return correctedValue; }
    public void setCorrectedValue(String correctedValue) { this.correctedValue = correctedValue; }

    public String getCorrectionReason() { return correctionReason; }
    public void setCorrectionReason(String correctionReason) { this.correctionReason = correctionReason; }

    public String getCorrectionType() { return correctionType; }
    public void setCorrectionType(String correctionType) { this.correctionType = correctionType; }

    public String getCorrectionDetail() { return correctionDetail; }
    public void setCorrectionDetail(String correctionDetail) { this.correctionDetail = correctionDetail; }

    public String getCorrectedBy() { return correctedBy; }
    public void setCorrectedBy(String correctedBy) { this.correctedBy = correctedBy; }

    public LocalDateTime getCorrectedAt() { return correctedAt; }
    public void setCorrectedAt(LocalDateTime correctedAt) { this.correctedAt = correctedAt; }

    public Boolean getIsUsedForTraining() { return isUsedForTraining; }
    public void setIsUsedForTraining(Boolean isUsedForTraining) { this.isUsedForTraining = isUsedForTraining; }

    public String getTrainingStatus() { return trainingStatus; }
    public void setTrainingStatus(String trainingStatus) { this.trainingStatus = trainingStatus; }

    public LocalDateTime getTrainedAt() { return trainedAt; }
    public void setTrainedAt(LocalDateTime trainedAt) { this.trainedAt = trainedAt; }

    public String getTrainingBatch() { return trainingBatch; }
    public void setTrainingBatch(String trainingBatch) { this.trainingBatch = trainingBatch; }

    public Double getOriginalConfidence() { return originalConfidence; }
    public void setOriginalConfidence(Double originalConfidence) { this.originalConfidence = originalConfidence; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
}
