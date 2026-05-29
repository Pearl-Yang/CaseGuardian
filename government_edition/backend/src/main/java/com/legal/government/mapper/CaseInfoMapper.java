package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.CaseInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * CaseInfo Mapper接口扩展
 */
@Mapper
public interface CaseInfoMapper extends BaseMapper<CaseInfo> {

    /**
     * 根据承办人ID查询案件
     */
    List<CaseInfo> selectByHandlerId(@Param("handlerId") Long handlerId);

    /**
     * 根据承办人姓名模糊查询
     */
    List<CaseInfo> selectByHandlerName(@Param("handlerName") String handlerName);

    /**
     * 根据部门ID查询案件
     */
    List<CaseInfo> selectByDepartmentId(@Param("departmentId") Long departmentId);

    /**
     * 根据案件分类统计数量
     */
    List<Map<String, Object>> countByCategory(@Param("departmentId") Long departmentId);

    /**
     * 根据承办人ID查询案件
     */
    CaseInfo selectByCaseNo(@Param("caseNo") String caseNo);

    /**
     * 根据状态统计数量
     */
    Long countByStatus(@Param("status") String status, @Param("departmentId") Long departmentId);

    /**
     * 统计各状态案件数量
     */
    List<Map<String, Object>> countByAllStatus(@Param("departmentId") Long departmentId);
}
