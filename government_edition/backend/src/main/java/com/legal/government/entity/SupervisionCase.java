package com.legal.government.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 协同监督案件实体
 * 存储需要跨部门协同监督的案件信息
 */
@TableName("supervision_case")
public class SupervisionCase {
    
    public static final String STATUS_NORMAL = "NORMAL";
    public static final String STATUS_ATTENTION = "ATTENTION";
    public static final String STATUS_WARNING = "WARNING";
    public static final String STATUS_OVERDUE = "OVERDUE";
    
    public static final String WARNING_GREEN = "GREEN";
    public static final String WARNING_YELLOW = "YELLOW";
    public static final String WARNING_ORANGE = "ORANGE";
    public static final String WARNING_RED = "RED";
    
    public static final String STAGE_STATUS_PENDING = "PENDING";
    public static final String STAGE_STATUS_PROCESSING = "PROCESSING";
    public static final String STAGE_STATUS_COMPLETED = "COMPLETED";
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /** 本院案件ID */
    private Long caseId;
    
    /** 案件编号 */
    private String caseNo;
    
    /** 案件名称 */
    private String caseName;
    
    /** 案件类型 */
    private String caseType;
    
    /** 承办人ID */
    private Long handlerId;
    
    /** 承办人姓名 */
    private String handlerName;
    
    /** 所属部门ID */
    private Long deptId;
    
    /** 所属部门名称 */
    private String deptName;
    
    // 公安阶段信息
    private String policeCaseNo;
    private String policeOrgCode;
    private String policeOrgName;
    private LocalDate policeFilingDate;
    private LocalDate policeInvestigationEndDate;
    private LocalDate policeSupplementaryDate;
    private String policeStatus;
    private Integer policeProgress;
    
    // 检察院阶段信息
    private LocalDate prosecutionArrestDate;
    private LocalDate prosecutionArrestDeadline;
    private LocalDate prosecutionProsecutionDate;
    private LocalDate prosecutionProsecutionDeadline;
    private String prosecutionStatus;
    private Integer prosecutionProgress;
    
    // 法院阶段信息
    private String courtCaseNo;
    private String courtOrgCode;
    private String courtOrgName;
    private LocalDate courtTrialDate;
    private LocalDate courtJudgmentDate;
    private LocalDate courtTrialDeadline;
    private String courtStatus;
    private Integer courtProgress;
    
    // 综合预警
    private String overallStatus;
    private String warningLevel;
    private String warningReasons;
    private LocalDateTime lastWarningTime;
    private String supervisionLevel;
    private Integer isSupervised;
    private LocalDateTime supervisionStartTime;
    private LocalDateTime supervisionEndTime;
    private String supervisionNote;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    /** 阶段节点列表（非数据库字段） */
    private transient List<SupervisionStageNode> stageNodes;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }

    public String getCaseNo() { return caseNo; }
    public void setCaseNo(String caseNo) { this.caseNo = caseNo; }

    public String getCaseName() { return caseName; }
    public void setCaseName(String caseName) { this.caseName = caseName; }

    public String getCaseType() { return caseType; }
    public void setCaseType(String caseType) { this.caseType = caseType; }

    public Long getHandlerId() { return handlerId; }
    public void setHandlerId(Long handlerId) { this.handlerId = handlerId; }

    public String getHandlerName() { return handlerName; }
    public void setHandlerName(String handlerName) { this.handlerName = handlerName; }

    public Long getDeptId() { return deptId; }
    public void setDeptId(Long deptId) { this.deptId = deptId; }

    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }

    public String getPoliceCaseNo() { return policeCaseNo; }
    public void setPoliceCaseNo(String policeCaseNo) { this.policeCaseNo = policeCaseNo; }

    public String getPoliceOrgCode() { return policeOrgCode; }
    public void setPoliceOrgCode(String policeOrgCode) { this.policeOrgCode = policeOrgCode; }

    public String getPoliceOrgName() { return policeOrgName; }
    public void setPoliceOrgName(String policeOrgName) { this.policeOrgName = policeOrgName; }

    public LocalDate getPoliceFilingDate() { return policeFilingDate; }
    public void setPoliceFilingDate(LocalDate policeFilingDate) { this.policeFilingDate = policeFilingDate; }

    public LocalDate getPoliceInvestigationEndDate() { return policeInvestigationEndDate; }
    public void setPoliceInvestigationEndDate(LocalDate policeInvestigationEndDate) { this.policeInvestigationEndDate = policeInvestigationEndDate; }

    public LocalDate getPoliceSupplementaryDate() { return policeSupplementaryDate; }
    public void setPoliceSupplementaryDate(LocalDate policeSupplementaryDate) { this.policeSupplementaryDate = policeSupplementaryDate; }

    public String getPoliceStatus() { return policeStatus; }
    public void setPoliceStatus(String policeStatus) { this.policeStatus = policeStatus; }

    public Integer getPoliceProgress() { return policeProgress; }
    public void setPoliceProgress(Integer policeProgress) { this.policeProgress = policeProgress; }

    public LocalDate getProsecutionArrestDate() { return prosecutionArrestDate; }
    public void setProsecutionArrestDate(LocalDate prosecutionArrestDate) { this.prosecutionArrestDate = prosecutionArrestDate; }

    public LocalDate getProsecutionArrestDeadline() { return prosecutionArrestDeadline; }
    public void setProsecutionArrestDeadline(LocalDate prosecutionArrestDeadline) { this.prosecutionArrestDeadline = prosecutionArrestDeadline; }

    public LocalDate getProsecutionProsecutionDate() { return prosecutionProsecutionDate; }
    public void setProsecutionProsecutionDate(LocalDate prosecutionProsecutionDate) { this.prosecutionProsecutionDate = prosecutionProsecutionDate; }

    public LocalDate getProsecutionProsecutionDeadline() { return prosecutionProsecutionDeadline; }
    public void setProsecutionProsecutionDeadline(LocalDate prosecutionProsecutionDeadline) { this.prosecutionProsecutionDeadline = prosecutionProsecutionDeadline; }

    public String getProsecutionStatus() { return prosecutionStatus; }
    public void setProsecutionStatus(String prosecutionStatus) { this.prosecutionStatus = prosecutionStatus; }

    public Integer getProsecutionProgress() { return prosecutionProgress; }
    public void setProsecutionProgress(Integer prosecutionProgress) { this.prosecutionProgress = prosecutionProgress; }

    public String getCourtCaseNo() { return courtCaseNo; }
    public void setCourtCaseNo(String courtCaseNo) { this.courtCaseNo = courtCaseNo; }

    public String getCourtOrgCode() { return courtOrgCode; }
    public void setCourtOrgCode(String courtOrgCode) { this.courtOrgCode = courtOrgCode; }

    public String getCourtOrgName() { return courtOrgName; }
    public void setCourtOrgName(String courtOrgName) { this.courtOrgName = courtOrgName; }

    public LocalDate getCourtTrialDate() { return courtTrialDate; }
    public void setCourtTrialDate(LocalDate courtTrialDate) { this.courtTrialDate = courtTrialDate; }

    public LocalDate getCourtJudgmentDate() { return courtJudgmentDate; }
    public void setCourtJudgmentDate(LocalDate courtJudgmentDate) { this.courtJudgmentDate = courtJudgmentDate; }

    public LocalDate getCourtTrialDeadline() { return courtTrialDeadline; }
    public void setCourtTrialDeadline(LocalDate courtTrialDeadline) { this.courtTrialDeadline = courtTrialDeadline; }

    public String getCourtStatus() { return courtStatus; }
    public void setCourtStatus(String courtStatus) { this.courtStatus = courtStatus; }

    public Integer getCourtProgress() { return courtProgress; }
    public void setCourtProgress(Integer courtProgress) { this.courtProgress = courtProgress; }

    public String getOverallStatus() { return overallStatus; }
    public void setOverallStatus(String overallStatus) { this.overallStatus = overallStatus; }

    public String getWarningLevel() { return warningLevel; }
    public void setWarningLevel(String warningLevel) { this.warningLevel = warningLevel; }

    public String getWarningReasons() { return warningReasons; }
    public void setWarningReasons(String warningReasons) { this.warningReasons = warningReasons; }

    public LocalDateTime getLastWarningTime() { return lastWarningTime; }
    public void setLastWarningTime(LocalDateTime lastWarningTime) { this.lastWarningTime = lastWarningTime; }

    public String getSupervisionLevel() { return supervisionLevel; }
    public void setSupervisionLevel(String supervisionLevel) { this.supervisionLevel = supervisionLevel; }

    public Integer getIsSupervised() { return isSupervised; }
    public void setIsSupervised(Integer isSupervised) { this.isSupervised = isSupervised; }

    public LocalDateTime getSupervisionStartTime() { return supervisionStartTime; }
    public void setSupervisionStartTime(LocalDateTime supervisionStartTime) { this.supervisionStartTime = supervisionStartTime; }

    public LocalDateTime getSupervisionEndTime() { return supervisionEndTime; }
    public void setSupervisionEndTime(LocalDateTime supervisionEndTime) { this.supervisionEndTime = supervisionEndTime; }

    public String getSupervisionNote() { return supervisionNote; }
    public void setSupervisionNote(String supervisionNote) { this.supervisionNote = supervisionNote; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }

    public List<SupervisionStageNode> getStageNodes() { return stageNodes; }
    public void setStageNodes(List<SupervisionStageNode> stageNodes) { this.stageNodes = stageNodes; }
}
