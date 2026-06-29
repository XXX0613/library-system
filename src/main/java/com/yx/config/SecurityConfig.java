package com.yx.config;

import com.yx.security.JwtAuthenticationFilter;
import com.yx.utils.CommonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 配置类
 * 替换原有的 Session + Interceptor 认证机制为 JWT 无状态认证
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * 密码编码器
     * 使用 MD5 编码以兼容现有数据库中的密码（与 CommonUtils.encodPassword 一致）
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return CommonUtils.encodPassword(rawPassword.toString());
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                if (rawPassword == null || encodedPassword == null) {
                    return false;
                }
                return CommonUtils.encodPassword(rawPassword.toString()).equals(encodedPassword);
            }
        };
    }

    /**
     * 安全过滤链配置
     * - 禁用 CSRF（前后端分离，无 Cookie/Session）
     * - 设置无状态会话（不创建 HttpSession）
     * - 注册 JWT 认证过滤器
     * - 配置公开接口和受保护接口的访问规则
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF（前后端分离架构下不需要）
            .csrf().disable()

            // 禁用 Session，使用无状态 JWT 认证
            .sessionManagement()
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)

            .and()
            // 配置接口访问权限
            .authorizeRequests()
            // 公开接口和前端静态资源
            .antMatchers(
                "/api/auth/**",
                "/api/admin/login",
                "/api/reader/login",
                "/api/reader/register",
                "/api/notice/published",
                "/uploads/**",
                "/assets/**",
                "/favicon.svg",
                "/index.html",
                "/error"
            ).permitAll()
            // 管理员接口
            .antMatchers("/api/admin/**").hasAuthority("ROLE_ADMIN")
            // 读者接口
            .antMatchers("/api/reader/**").hasAuthority("ROLE_READER")
            // 其他 API 需要认证
            .antMatchers("/api/**").authenticated()
            // 静态资源放行
            .anyRequest().permitAll()

            .and()
            // 禁用表单登录和 HTTP Basic（使用 JWT Filter）
            .formLogin().disable()
            .httpBasic().disable();

        // 注册 JWT 认证过滤器（在 UsernamePasswordAuthenticationFilter 之前执行）
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}