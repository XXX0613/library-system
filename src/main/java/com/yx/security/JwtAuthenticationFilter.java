package com.yx.security;

import com.yx.utils.JwtTokenUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 认证过滤器
 * 继承 OncePerRequestFilter，确保每个请求只执行一次
 * 从请求头 Authorization: Bearer {token} 中提取并校验 JWT
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private LibraryUserDetailsService userDetailsService;

    /**
     * 请求头中的 Token 前缀
     */
    private static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 请求头名称
     */
    private static final String HEADER_NAME = "Authorization";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 1. 从请求头中提取 Token
        String token = extractToken(request);

        // 2. 如果有 Token 且 SecurityContext 中尚无认证信息
        if (StringUtils.hasText(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 3. 解析 Token 获取用户名
            String username = jwtTokenUtil.getUsernameFromToken(token);

            if (StringUtils.hasText(username) && jwtTokenUtil.validateToken(token)) {
                try {
                    // 4. 加载用户信息
                    String userType = jwtTokenUtil.getUserTypeFromToken(token);
                    UserDetails userDetails;
                    if (userType != null) {
                        userDetails = userDetailsService.loadUserByUsernameAndType(username, userType);
                    } else {
                        userDetails = userDetailsService.loadUserByUsername(username);
                    }

                    // 5. 创建认证令牌，设置到 SecurityContext
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities()
                            );
                    authentication.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    log.debug("JWT 认证成功: username={}, userType={}", username, userType);
                } catch (Exception e) {
                    log.warn("JWT 认证失败 - 加载用户异常: {}", e.getMessage());
                    SecurityContextHolder.clearContext();
                }
            } else {
                log.debug("JWT Token 无效或已过期: username={}", username);
            }
        }

        // 6. 继续过滤器链
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头中提取 Bearer Token
     */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(HEADER_NAME);
        if (StringUtils.hasText(header) && header.startsWith(TOKEN_PREFIX)) {
            return header.substring(TOKEN_PREFIX.length());
        }
        return null;
    }
}