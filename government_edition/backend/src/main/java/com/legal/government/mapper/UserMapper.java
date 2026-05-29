package com.legal.government.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.government.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 根据部门查询用户列表
     */
    List<User> selectByDepartment(@Param("department") String department);

    /**
     * 根据角色查询用户列表
     */
    List<User> selectByRole(@Param("role") String role);

    /**
     * 统计各部门用户数量
     */
    List<Map<String, Object>> countByDepartment();

    /**
     * 统计各角色用户数量
     */
    List<Map<String, Object>> countByRole();

    /**
     * 查询部门负责人列表
     */
    List<User> selectDepartmentHeads();

    /**
     * 查询案件受理人列表
     */
    List<User> selectCaseHandlers();

    /**
     * 更新用户最后登录时间
     */
    int updateLastLoginTime(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);

    /**
     * 根据案件ID查询处理人信息
     */
    User selectHandlerByCaseId(@Param("caseId") Long caseId);
}
