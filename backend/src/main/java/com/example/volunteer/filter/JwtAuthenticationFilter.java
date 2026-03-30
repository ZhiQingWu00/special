package com.example.volunteer.filter;

import com.example.volunteer.utils.JwtUtils;
import com.example.volunteer.service.UserDetailsServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * JWT认证过滤器，用于拦截请求并验证JWT令牌
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;

        private static final Set<String> ADMIN_ROLE_CODES = new HashSet<>(Arrays.asList("SUPER_ADMIN", "OPS_ADMIN", "ADMIN"));

        private static final Set<String> WEB_ADMIN_EXACT_PATHS = new HashSet<>(Arrays.asList(
                "/api/admin/user/admin-create"
        ));

        private static final Set<String> MINIAPP_ONLY_EXACT_PATHS = new HashSet<>(Arrays.asList(
                "/api/app/auth/wechat"
        ));

    public JwtAuthenticationFilter(JwtUtils jwtUtils, UserDetailsServiceImpl userDetailsService) {
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
    }

    private boolean isWebAdminPath(String path) {
        if (path == null) {
            return false;
        }
        return path.startsWith("/api/admin/") || WEB_ADMIN_EXACT_PATHS.contains(path);
    }

    private boolean isMiniappOnlyPath(String path) {
        if (path == null) {
            return false;
        }
        return path.startsWith("/api/app/") || MINIAPP_ONLY_EXACT_PATHS.contains(path);
    }

    private boolean hasAdminRole(UserDetails userDetails) {
        if (userDetails == null || userDetails.getAuthorities() == null) {
            return false;
        }
        return userDetails.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(role -> role != null && role.startsWith("ROLE_"))
                .map(role -> role.substring(5))
                .anyMatch(ADMIN_ROLE_CODES::contains);
    }

    private void reject(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"success\":false,\"message\":\"" + message + "\"}");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 从请求头中获取Authorization字段
        String authorizationHeader = request.getHeader("Authorization");

        // 检查Authorization字段是否存在且以"Bearer "开头
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            // 提取JWT令牌
            String token = authorizationHeader.substring(7);
            try {
                // 从JWT令牌中获取主题（可以是openid或用户名）
                String subject = jwtUtils.getSubjectFromToken(token);

                // 如果主题存在且当前安全上下文中没有认证信息
                if (subject != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // 加载用户信息
                    UserDetails userDetails = userDetailsService.loadUserByUsername(subject);

                    // 验证JWT令牌是否有效
                    if (jwtUtils.validateToken(token, subject)) {
                        String requestPath = request.getRequestURI();
                        String loginChannel = jwtUtils.getLoginChannelFromToken(token);
                        String roleSummary = userDetails.getAuthorities() == null
                                ? "[]"
                                : userDetails.getAuthorities().toString();

                        if (JwtUtils.CHANNEL_WEB.equalsIgnoreCase(loginChannel) && isMiniappOnlyPath(requestPath)) {
                            logger.warn("AUTHZ_DENY subject={} channel={} path={} roles={} reason=WEB_TO_APP_PATH", subject, loginChannel, requestPath, roleSummary);
                            reject(response, "WEB令牌不能访问小程序专属接口");
                            return;
                        }

                        if (JwtUtils.CHANNEL_MINIAPP.equalsIgnoreCase(loginChannel) && isWebAdminPath(requestPath)) {
                            logger.warn("AUTHZ_DENY subject={} channel={} path={} roles={} reason=APP_TO_ADMIN_PATH", subject, loginChannel, requestPath, roleSummary);
                            reject(response, "MINIAPP令牌不能访问后台管理接口");
                            return;
                        }

                        if (isWebAdminPath(requestPath) && !hasAdminRole(userDetails)) {
                            logger.warn("AUTHZ_DENY subject={} channel={} path={} roles={} reason=NOT_ADMIN_ROLE", subject, loginChannel, requestPath, roleSummary);
                            reject(response, "没有后台管理权限");
                            return;
                        }

                        // 创建认证对象
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                userDetails, token, userDetails.getAuthorities());
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        // 设置认证信息到安全上下文
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } catch (Exception e) {
                // JWT令牌无效，不设置认证信息，继续执行过滤链
                // 这样后面的控制器会处理未认证的情况
                logger.debug("Invalid JWT token: {}", e.getMessage());
            }
        }

        // 继续执行过滤链
        filterChain.doFilter(request, response);
    }
}