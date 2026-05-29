package com.legal.university.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 权限不足处理器
 * 当用户已认证但无权限访问资源时返回403
 */
@Component
@Slf4j
public class AccessDeniedHandler implements org.springframework.security.web.access.AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        String requestURI = request.getRequestURI();
        String method = request.getMethod();
        String username = request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous";
        
        log.warn("权限不足：{} {}，用户[{}]无访问权限", method, requestURI, username);
        
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
            "{\"code\":403,\"message\":\"权限不足，无法访问该资源\",\"data\":null}"
        );
    }
}
