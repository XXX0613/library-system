package com.yx.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * Web MVC 配置
 * 旧版 Session 拦截器 AuthenticationInterceptor 已移除，
 * 认证由 Spring Security + JwtAuthenticationFilter 接管
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 配置静态资源映射
     * - uploads/avatars: 头像上传目录
     * - frontend/dist:   Vue SPA 构建产物（生产模式）
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 头像上传目录映射
        String uploadPath = System.getProperty("user.dir") + "/uploads/avatars/";
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        registry.addResourceHandler("/uploads/avatars/**")
                .addResourceLocations("file:" + uploadPath);

        // 前端 SPA 构建产物映射
        String distPath = System.getProperty("user.dir") + "/frontend/dist/";
        File distDir = new File(distPath);
        if (distDir.exists()) {
            registry.addResourceHandler("/assets/**")
                    .addResourceLocations("file:" + distPath + "assets/");
            registry.addResourceHandler("/favicon.svg")
                    .addResourceLocations("file:" + distPath + "favicon.svg");
            registry.addResourceHandler("/index.html")
                    .addResourceLocations("file:" + distPath + "index.html");
        }
    }
}