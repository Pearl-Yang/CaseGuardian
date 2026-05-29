package com.lawyer.document.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lawyer.document.entity.PartyInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 当事人信息Mapper
 */
@Mapper
public interface PartyInfoMapper extends BaseMapper<PartyInfo> {

    /**
     * 根据案件ID查询所有当事人
     */
    @Select("SELECT * FROM party_info WHERE case_id = #{caseId} AND is_deleted = 0")
    List<PartyInfo> selectByCaseId(@Param("caseId") String caseId);

    /**
     * 根据案件ID和当事人类型查询
     */
    @Select("SELECT * FROM party_info WHERE case_id = #{caseId} AND party_type = #{partyType} AND is_deleted = 0")
    List<PartyInfo> selectByCaseIdAndType(@Param("caseId") String caseId, @Param("partyType") String partyType);

    /**
     * 根据当事人姓名模糊查询
     */
    @Select("SELECT * FROM party_info WHERE party_name LIKE CONCAT('%', #{partyName}, '%') AND is_deleted = 0")
    List<PartyInfo> searchByName(@Param("partyName") String partyName);
}
