package com.hjy.lab_project1.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider,
                                   UserDetailsService userDetailsService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
    }

    /**
     * 定义不需要 JWT 校验的公开路径
     */
    private static final String[] PUBLIC_PATHS = {
            "/login.html",
            "/api/auth/login",
            "/api/auth/register",
            "/css/",
            "/js/",
            "/images/",
            "/static/",
            "/favicon.ico"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String requestPath = request.getRequestURI();

        // ✅ 1. 公开路径直接放行，不做 JWT 校验
        if (isPublicPath(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        // ✅ 2. 获取 Token
        String token = getTokenFromRequest(request);

        // ✅ 3. 没有 Token 的请求，直接放行（让 Spring Security 的 permitAll/authenticated 来处理）
        // 注意：这里不要返回 403，让后面的 SecurityFilterChain 决定
        if (!StringUtils.hasText(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // ✅ 4. 有 Token 就校验
        try {
            if (jwtTokenProvider.validateToken(token)) {
                String username = jwtTokenProvider.getUsernameFromToken(token);
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities()
                        );
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                // ✅ 关键修复：将用户信息设置到 request 属性中，供 Controller 使用
                if (userDetails instanceof CustomUserDetails) {
                    CustomUserDetails customUser = (CustomUserDetails) userDetails;
                    request.setAttribute("X-User-Id", customUser.getUserId());
                    request.setAttribute("X-User-Name", customUser.getRealName());
                }
            }
        } catch (Exception e) {
            // Token 校验失败，清除上下文
            SecurityContextHolder.clearContext();
            // 不要在这里返回 403，让后面的过滤器处理
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 判断是否是公开路径
     */
    private boolean isPublicPath(String requestPath) {
        for (String publicPath : PUBLIC_PATHS) {
            if (requestPath.startsWith(publicPath) || requestPath.equals(publicPath)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 从请求头中获取 Token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        // 静态资源和登录相关页面无需 JWT 校验（这些路径在 SecurityConfig 中已 permitAll）
        if (path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/images/")
                || path.startsWith("/static/")
                || path.equals("/favicon.ico")
                || path.equals("/login.html")
                || path.equals("/api/auth/login")
                || path.equals("/api/auth/register")) {
            return true;
        }

        // 其他所有请求（包括 /lab/list.html 等业务页面）都需要走 JWT 过滤器
        // 过滤器内部会处理"无 token"的场景：仅放行而不设置 SecurityContext
        return false;
    }
}