package com.legal.government.util;

import com.legal.government.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * 安全工具类 - 获取当前登录用户信息
 */
@Component
public class SecurityUtils {

    // 默认用户信息（用于开发环境或未登录情况）
    private static final Long DEFAULT_USER_ID = 1L;
    private static final String DEFAULT_USER_NAME = "admin";

    /**
     * 从 Session 中获取当前登录用户
     */
    public User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object userObj = session.getAttribute("currentUser");
            if (userObj instanceof User) {
                return (User) userObj;
            }
        }
        return null;
    }

    /**
     * 获取当前用户角色
     */
    public String getCurrentUserRole(HttpServletRequest request) {
        User user = getCurrentUser(request);
        return user != null ? user.getRole() : null;
    }

    /**
     * 获取当前用户部门ID
     */
    public Long getCurrentUserDepartmentId(HttpServletRequest request) {
        User user = getCurrentUser(request);
        return user != null ? user.getDepartmentId() : null;
    }

    /**
     * 获取当前用户ID（需要request参数）
     */
    public Long getCurrentUserId(HttpServletRequest request) {
        User user = getCurrentUser(request);
        return user != null ? user.getId() : null;
    }

    /**
     * 获取当前用户ID（静态方法，无需request）
     */
    public static Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            Object principal = auth.getPrincipal();
            if (principal instanceof User) {
                return ((User) principal).getId();
            }
        }
        return DEFAULT_USER_ID;
    }

    /**
     * 获取当前用户名（静态方法，无需request）
     */
    public static String getCurrentUserName() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            Object principal = auth.getPrincipal();
            if (principal instanceof User) {
                return ((User) principal).getUsername();
            }
        }
        return DEFAULT_USER_NAME;
    }

    /**
     * 获取当前用户角色（静态方法）
     */
    public static String getCurrentUserRoleStatic() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            Object principal = auth.getPrincipal();
            if (principal instanceof User) {
                return ((User) principal).getRole();
            }
        }
        return "CASE_HANDLER";
    }

    /**
     * 判断是否为案件管理部门
     */
    public boolean isCaseManager(HttpServletRequest request) {
        String role = getCurrentUserRole(request);
        return User.ROLE_CASE_MANAGER.equals(role) || User.ROLE_ADMIN.equals(role);
    }

    /**
     * 判断是否为部门负责人
     */
    public boolean isDeptHead(HttpServletRequest request) {
        String role = getCurrentUserRole(request);
        return User.ROLE_DEPT_HEAD.equals(role) || User.ROLE_ADMIN.equals(role);
    }

    /**
     * 判断是否为承办人
     */
    public boolean isCaseHandler(HttpServletRequest request) {
        String role = getCurrentUserRole(request);
        return User.ROLE_CASE_HANDLER.equals(role);
    }

    /**
     * 判断是否为系统管理员
     */
    public boolean isAdmin(HttpServletRequest request) {
        String role = getCurrentUserRole(request);
        return User.ROLE_ADMIN.equals(role);
    }
}
