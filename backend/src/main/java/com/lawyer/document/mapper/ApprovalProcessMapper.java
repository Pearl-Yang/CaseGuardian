package com.lawyer.document.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lawyer.document.entity.ApprovalProcess;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 审批流程Mapper
 */
@Mapper
public interface ApprovalProcessMapper extends BaseMapper<ApprovalProcess> {

    /**
     * 根据文书ID查询审批流程
     */
    @Select("SELECT * FROM approval_process WHERE document_id = #{documentId}")
    ApprovalProcess selectByDocumentId(@Param("documentId") String documentId);

    /**
     * 根据流程状态查询
     */
    @Select("SELECT * FROM approval_process WHERE process_status = #{processStatus}")
    List<ApprovalProcess> selectByStatus(@Param("processStatus") String processStatus);

    /**
     * 查询待审批的流程
     */
    @Select("SELECT * FROM approval_process WHERE process_status = 'APPROVING'")
    List<ApprovalProcess> selectPending();

    /**
     * 查询当前审批人的待审批流程
     */
    @Select("SELECT * FROM approval_process WHERE current_approver_id = #{approverId} AND process_status = 'APPROVING'")
    List<ApprovalProcess> selectByCurrentApprover(@Param("approverId") String approverId);
}
