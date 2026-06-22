package cn.edu.cuc.airenpy.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

/**
 * 全局 JWT 认证过滤器
 * 对所有 /api/** 请求统一校验 token，白名单接口放行。
 * 校验通过后将 userId 和 role 存入 request attribute，供 Controller 使用。
 */
public class JwtAuthFilter implements Filter {

    private static final Set<String> PUBLIC_PATHS = Set.of(
        "/api/auth/login",
        "/api/auth/register",
        "/api/assets/gallery",
        "/api/nodes/project/1",
        "/api/assets/project/1",
        "/api/characters/project/1",
        "/api/choices/project/1"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = httpRequest.getRequestURI();

        // 非 /api 开头的请求直接放行（静态资源、H2 Console 等）
        if (!path.startsWith("/api")) {
            chain.doFilter(request, response);
            return;
        }

        // 白名单接口放行
        if (PUBLIC_PATHS.contains(path)) {
            chain.doFilter(request, response);
            return;
        }

        // OPTIONS 预检请求放行
        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        // 解析 Authorization header
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendError(httpResponse, 401, "未登录，请先登录");
            return;
        }

        String token = authHeader.substring(7);
        try {
            Long userId = JwtUtil.getUserId(token);
            String role = JwtUtil.getRole(token);
            if (userId == null) {
                sendError(httpResponse, 401, "无效的 Token");
                return;
            }
            // 将用户信息存入 request attribute
            httpRequest.setAttribute("userId", userId);
            httpRequest.setAttribute("role", role);
            chain.doFilter(request, response);
        } catch (Exception e) {
            sendError(httpResponse, 401, "Token 已过期或无效");
        }
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}
