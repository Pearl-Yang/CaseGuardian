package com.lawyer.document.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lawyer.document.entity.CaseInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 案件信息Mapper
 */
@Mapper
public interface CaseInfoMapper extends BaseMapper<CaseInfo> {

    /**
     * 根据案件编号查询
     */
    @Select("SELECT * FROM case_info WHERE case_number = #{caseNumber} AND is_deleted = 0")
    CaseInfo selectByCaseNumber(@Param("caseNumber") String caseNumber);

    /**
     * 根据承办人ID查询
     */
    @Select("SELECT * FROM case_info WHERE handled_by = #{handledBy} AND is_deleted = 0 ORDER BY create_time DESC")
    List<CaseInfo> selectByHandler(@Param("handledBy") String handledBy);

    /**
     * 根据案件状态查询
     */
    @Select("SELECT * FROM case_info WHERE case_status = #{caseStatus} AND is_deleted = 0 ORDER BY create_time DESC")
    List<CaseInfo> selectByStatus(@Param("caseStatus") String caseStatus);

    /**
     * 关键词搜索
     */
    @Select("<script>" +
            "SELECT * FROM case_info " +
            "WHERE is_deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND (case_number LIKE CONCAT('%', #{keyword}, '%') " +
            " OR case_name LIKE CONCAT('%', #{keyword}, '%'))" +
            "</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    List<CaseInfo> searchByKeyword(@Param("keyword") String keyword);
}
