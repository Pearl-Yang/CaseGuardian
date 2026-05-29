package com.legal.government.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.government.entity.User;
import com.legal.government.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
@CrossOrigin
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 获取用户列表（分页）
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String department) {

        List<User> users = userService.getUserList(page, pageSize, keyword, role, department);
        long total = userService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .like(keyword != null, User::getRealName, keyword)
                .eq(role != null, User::getRole, role)
                .eq(department != null, User::getDepartment, department)
                .eq(User::getDeleted, 0));

        Map<String, Object> result = new HashMap<>();
        result.put("list", users);
        result.put("total", total);
        result.put("page", page);
        result.put("pageSize", pageSize);

        return ResponseEntity.ok(result);
    }

    /**
     * 根据ID获取用户
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    /**
     * 创建用户
     */
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        // 检查密码是否为空
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            // 生成默认密码
            user.setPassword("123456");
        }
        User createdUser = userService.register(user);
        return ResponseEntity.ok(createdUser);
    }

    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    public ResponseEntity<Boolean> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        boolean success = userService.updateUser(user);
        return ResponseEntity.ok(success);
    }

    /**
     * 删除用户（逻辑删除）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteUser(@PathVariable Long id) {
        boolean success = userService.removeById(id);
        return ResponseEntity.ok(success);
    }

    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    public ResponseEntity<Boolean> batchDeleteUsers(@RequestBody List<Long> ids) {
        boolean success = userService.removeByIds(ids);
        return ResponseEntity.ok(success);
    }

    /**
     * 修改密码
     */
    @PostMapping("/change-password")
    public ResponseEntity<Boolean> changePassword(
            @RequestParam Long userId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        boolean success = userService.changePassword(userId, oldPassword, newPassword);
        return ResponseEntity.ok(success);
    }

    /**
     * 重置密码
     */
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestParam Long userId) {
        userService.resetPassword(userId, "123456");
        return ResponseEntity.ok("123456");
    }

    /**
     * 启用/禁用用户
     */
    @PostMapping("/toggle-status")
    public ResponseEntity<Boolean> toggleStatus(@RequestParam Long userId, @RequestParam Boolean enable) {
        boolean success = userService.toggleStatus(userId, enable);
        return ResponseEntity.ok(success);
    }

    /**
     * 获取部门负责人列表
     */
    @GetMapping("/department-heads")
    public ResponseEntity<List<User>> getDepartmentHeads() {
        List<User> heads = userService.getDepartmentHeads();
        return ResponseEntity.ok(heads);
    }

    /**
     * 获取案件受理人列表
     */
    @GetMapping("/case-handlers")
    public ResponseEntity<List<User>> getCaseHandlers() {
        List<User> handlers = userService.getCaseHandlers();
        return ResponseEntity.ok(handlers);
    }

    /**
     * 统计用户数据
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getUserStats() {
        Map<String, Object> stats = new HashMap<>();

        // 各部门用户数量
        List<Map<String, Object>> deptStats = userService.countByDepartment();
        stats.put("departmentStats", deptStats);

        // 各角色用户数量
        List<Map<String, Object>> roleStats = userService.countByRole();
        stats.put("roleStats", roleStats);

        // 总用户数
        long totalUsers = userService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getDeleted, 0));
        stats.put("totalUsers", totalUsers);

        // 正常用户数
        long activeUsers = userService.count(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getDeleted, 0)
                .eq(User::getStatus, User.STATUS_ACTIVE));
        stats.put("activeUsers", activeUsers);

        return ResponseEntity.ok(stats);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public ResponseEntity<User> getCurrentUserInfo() {
        // 从SecurityContext获取当前用户信息
        // 这里简化处理，实际需要从JWT token中解析
        return ResponseEntity.ok(null);
    }
}
