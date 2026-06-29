package com.yx.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 页面控制器 - SPA 回退路由
 * Vue Router 使用 History 模式，所有非 API 路径的深层链接
 * 都需要回退到 index.html，由前端路由接管
 */
@Controller
public class PageController {

    /**
     * 根路径 → 前端入口
     */
    @GetMapping("/")
    public String index() {
        return "forward:/index.html";
    }

    /**
     * SPA 深层链接回退
     * /login、/admin/**、/reader/** 等前端路由均回退到 index.html
     */
    @GetMapping({
        "/login",
        "/admin/**",
        "/reader/**"
    })
    public String spaFallback() {
        return "forward:/index.html";
    }
}