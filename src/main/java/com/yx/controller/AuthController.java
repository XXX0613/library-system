package com.yx.controller;

import com.yx.dto.ApiResponse;
import com.yx.security.LibraryUserDetails;
import com.yx.security.LibraryUserDetailsService;
import com.yx.utils.JwtTokenUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一认证控制器
 * 替换原有的 /api/admin/login 和 /api/reader/login
 * 提供统一的 JWT Token 颁发入口
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private LibraryUserDetailsService userDetailsService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 统一登录接口
     *
     * 请求体：
     * {
     *   "username": "admin用户名 或 读者学号",
     *   "password": "密码",
     *   "userType": "admin" 或 "reader"（可选，不填则自动尝试匹配）
     * }
     *
     * 响应：
     * {
     *   "code": 0,
     *   "msg": "登录成功",
     *   "data": {
     *     "accessToken": "...",
     *     "refreshToken": "...",
     *     "userId": 1,
     *     "username": "admin",
     *     "userType": "admin",
     *     "realName": "张三"
     *   }
     * }
     */
    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();
        String userType = loginRequest.getUserType();

        // 参数校验
        if (username == null || username.trim().isEmpty()) {
            return ApiResponse.fail(400, "用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return ApiResponse.fail(400, "密码不能为空");
        }

        username = username.trim();

        try {
            // 1. 加载用户信息
            UserDetails userDetails;
            if (userType != null && !userType.trim().isEmpty()) {
                userDetails = userDetailsService.loadUserByUsernameAndType(username, userType.trim());
            } else {
                userDetails = userDetailsService.loadUserByUsername(username);
            }

            // 2. 验证密码
            if (!passwordEncoder.matches(password, userDetails.getPassword())) {
                return ApiResponse.fail(401, "密码错误");
            }

            // 3. 类型转换
            LibraryUserDetails libraryUser = (LibraryUserDetails) userDetails;

            // 4. 生成 Token
            String accessToken = jwtTokenUtil.generateAccessToken(
                    libraryUser.getUserId(),
                    libraryUser.getUsername(),
                    libraryUser.getUserType()
            );
            String refreshToken = jwtTokenUtil.generateRefreshToken(
                    libraryUser.getUserId(),
                    libraryUser.getUsername(),
                    libraryUser.getUserType()
            );

            // 5. 构建响应
            Map<String, Object> data = new HashMap<>();
            data.put("accessToken", accessToken);
            data.put("refreshToken", refreshToken);
            data.put("userId", libraryUser.getUserId());
            data.put("username", libraryUser.getUsername());
            data.put("userType", libraryUser.getUserType());

            log.info("用户登录成功: username={}, userType={}", libraryUser.getUsername(), libraryUser.getUserType());
            return ApiResponse.ok(data);

        } catch (UsernameNotFoundException e) {
            return ApiResponse.fail(404, e.getMessage());
        } catch (BadCredentialsException e) {
            return ApiResponse.fail(401, "密码错误");
        } catch (Exception e) {
            log.error("登录异常", e);
            return ApiResponse.fail(500, "服务器内部错误");
        }
    }

    /**
     * 刷新 Token
     * 使用 Refresh Token 换取新的 Access Token
     */
    @PostMapping("/refresh")
    public ApiResponse<Map<String, Object>> refreshToken(@RequestBody RefreshRequest refreshRequest) {
        String refreshToken = refreshRequest.getRefreshToken();

        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            return ApiResponse.fail(400, "Refresh Token 不能为空");
        }

        try {
            String newAccessToken = jwtTokenUtil.refreshAccessToken(refreshToken.trim());
            if (newAccessToken == null) {
                return ApiResponse.fail(401, "Refresh Token 无效或已过期");
            }

            Map<String, Object> data = new HashMap<>();
            data.put("accessToken", newAccessToken);
            return ApiResponse.ok(data);
        } catch (Exception e) {
            log.error("刷新 Token 异常", e);
            return ApiResponse.fail(500, "Token 刷新失败");
        }
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/currentUser")
    public ApiResponse<Map<String, Object>> getCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ApiResponse.fail(401, "未提供认证信息");
        }

        String token = authHeader.substring(7);
        String username = jwtTokenUtil.getUsernameFromToken(token);
        String userType = jwtTokenUtil.getUserTypeFromToken(token);
        Long userId = jwtTokenUtil.getUserIdFromToken(token);

        if (username == null || !jwtTokenUtil.validateToken(token)) {
            return ApiResponse.fail(401, "Token 无效或已过期");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("userId", userId);
        data.put("username", username);
        data.put("userType", userType);
        return ApiResponse.ok(data);
    }

    // ========== 内部类 ==========

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
        private String userType;   // admin / reader（可选）
    }

    @Data
    public static class RefreshRequest {
        private String refreshToken;
    }
}