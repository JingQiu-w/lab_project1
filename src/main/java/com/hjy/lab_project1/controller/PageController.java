package com.hjy.lab_project1.controller;

import org.springframework.stereotype.Controller;

/**
 * 页面跳转控制器（占位，保留文件但不做任何映射）
 *
 * 所有 .html 页面均作为静态资源直接访问（resources/static 目录下），
 * 由 Spring Boot 默认的静态资源处理机制提供。
 *
 * - SecurityConfig 中已配置 permitAll 放行所有静态页面
 * - 前端权限由 static/js/auth.js 的 PAGE_PERMISSIONS 控制
 * - 真正的接口权限由 @RestController 上的 @PreAuthorize 控制
 */
@Controller
public class PageController {
    // 不做任何 @GetMapping 映射，避免与静态资源冲突
}
