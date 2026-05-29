package com.legal.government.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.government.entity.User;
import com.legal.government.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户服务类
 */
@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    private final PasswordEncoder passwordEncoder;

    public UserService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 根据用户名查询用户
     */
    public User getByUsername(String username) {
        return baseMapper.selectByUsername(username);
    }

    /**
     * 用户注册
     */
    @Transactional
    public User register(User user) {
        // 检查用户名是否已存在
        User existingUser = getByUsername(user.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(User.STATUS_ACTIVE);
        user.setCreateTime(LocalDateTime.now());

        // 默认角色为案件受理人
        if (user.getRole() == null) {
            user.setRole(User.ROLE_CASE_HANDLER);
        }

        save(user);
        return user;
    }

    /**
     * 更新用户信息
     */
    @Transactional
    public boolean updateUser(User user) {
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    /**
     * 修改密码
     */
    @Transactional
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }

        // 更新新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    /**
     * 重置密码
     */
    @Transactional
    public boolean resetPassword(Long userId, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    /**
     * 启用/禁用用户
     */
    @Transactional
    public boolean toggleStatus(Long userId, boolean enable) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setStatus(enable ? User.STATUS_ACTIVE : User.STATUS_INACTIVE);
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    /**
     * 根据部门查询用户
     */
    public List<User> getUsersByDepartment(String department) {
        return baseMapper.selectByDepartment(department);
    }

    /**
     * 根据角色查询用户
     */
    public List<User> getUsersByRole(String role) {
        return baseMapper.selectByRole(role);
    }

    /**
     * 查询所有部门负责人
     */
    public List<User> getDepartmentHeads() {
        return baseMapper.selectDepartmentHeads();
    }

    /**
     * 查询所有案件受理人
     */
    public List<User> getCaseHandlers() {
        return baseMapper.selectCaseHandlers();
    }

    /**
     * 统计各部门用户数量
     */
    public List<Map<String, Object>> countByDepartment() {
        return baseMapper.countByDepartment();
    }

    /**
     * 统计各角色用户数量
     */
    public List<Map<String, Object>> countByRole() {
        return baseMapper.countByRole();
    }

    /**
     * 更新最后登录时间
     */
    public void updateLastLoginTime(Long userId) {
        baseMapper.updateLastLoginTime(userId, LocalDateTime.now());
    }

    /**
     * 获取用户列表（分页）
     */
    public List<User> getUserList(int page, int pageSize, String keyword, String role, String department) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getRealName, keyword)
                   .or()
                   .like(User::getUsername, keyword);
        }
        
        if (role != null && !role.isEmpty()) {
            wrapper.eq(User::getRole, role);
        }
        
        if (department != null && !department.isEmpty()) {
            wrapper.eq(User::getDepartment, department);
        }
        
        wrapper.eq(User::getDeleted, 0);
        wrapper.orderByDesc(User::getCreateTime);
        
        // 分页查询
        int offset = (page - 1) * pageSize;
        return list(wrapper);
    }
}
