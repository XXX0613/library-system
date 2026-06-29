package com.yx.controller;

import com.yx.dto.ApiResponse;
import com.yx.entity.ReaderInfo;
import com.yx.exception.BusinessException;
import com.yx.security.LibraryUserDetails;
import com.yx.security.SecurityUtils;
import com.yx.service.ReaderInfoService;
import com.yx.utils.JwtTokenUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * 读者管理控制器
 * 已从 Session 认证改造为 JWT + Spring Security 认证
 */
@Slf4j
@RestController
@RequestMapping("/api/reader")
public class ReaderInfoController {

    @Autowired
    private ReaderInfoService readerInfoService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    /**
     * 读者登录（兼容旧接口，返回 JWT Token）
     */
    @PostMapping("/login")
    @PreAuthorize("permitAll()")
    public ApiResponse<Map<String, Object>> login(@RequestParam String readerNumber, @RequestParam String password) {
        try {
            ReaderInfo reader = readerInfoService.login(readerNumber, password);
            String accessToken = jwtTokenUtil.generateAccessToken(reader.getId(), reader.getReaderNumber(), "reader");
            String refreshToken = jwtTokenUtil.generateRefreshToken(reader.getId(), reader.getReaderNumber(), "reader");

            Map<String, Object> data = new HashMap<>();
            data.put("accessToken", accessToken);
            data.put("refreshToken", refreshToken);
            data.put("userId", reader.getId());
            data.put("username", reader.getReaderNumber());
            data.put("userType", "reader");
            data.put("user", reader);
            return ApiResponse.ok(data);
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 读者注册
     */
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("permitAll()")
    public ApiResponse<ReaderInfo> registerJson(@RequestBody ReaderInfo readerInfo) {
        try {
            ReaderInfo saved = readerInfoService.add(readerInfo);
            return ApiResponse.ok(saved);
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    @PreAuthorize("permitAll()")
    public ApiResponse<ReaderInfo> registerForm(ReaderInfo readerInfo) {
        try {
            ReaderInfo saved = readerInfoService.add(readerInfo);
            return ApiResponse.ok(saved);
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 获取当前登录读者信息
     */
    @GetMapping("/currentUser")
    @PreAuthorize("hasAuthority('ROLE_READER')")
    public ApiResponse<ReaderInfo> getCurrentUser() {
        LibraryUserDetails currentUser = SecurityUtils.getCurrentUser();
        if (currentUser == null) {
            return ApiResponse.fail(401, "未登录");
        }
        try {
            ReaderInfo fresh = readerInfoService.getById(currentUser.getUserId());
            return ApiResponse.ok(fresh);
        } catch (BusinessException e) {
            return ApiResponse.fail(401, e.getMessage());
        }
    }

    /**
     * 登出（JWT 无状态，客户端删除 Token 即可）
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        return ApiResponse.ok();
    }

    /**
     * 分页查询所有读者
     */
    @GetMapping("/list")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_READER')")
    public ApiResponse<List<ReaderInfo>> list(@RequestParam(defaultValue = "1") Integer page,
                                              @RequestParam(defaultValue = "10") Integer limit) {
        try {
            Page<ReaderInfo> result = readerInfoService.queryAll(page, limit);
            return ApiResponse.ok((long) result.getTotalElements(), result.getContent());
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 搜索读者
     */
    @GetMapping("/search")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<List<ReaderInfo>> search(@RequestParam String keyword,
                                                @RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "10") Integer limit) {
        try {
            Page<ReaderInfo> result = readerInfoService.searchReaders(keyword, page, limit);
            return ApiResponse.ok((long) result.getTotalElements(), result.getContent());
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 获取读者信息
     */
    @GetMapping("/{id}")
    public ApiResponse<ReaderInfo> getById(@PathVariable Long id) {
        try {
            ReaderInfo reader = readerInfoService.getById(id);
            return ApiResponse.ok(reader);
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 修改读者信息
     */
    @PostMapping("/update")
    public ApiResponse<ReaderInfo> update(@RequestBody ReaderInfo readerInfo) {
        try {
            ReaderInfo updated = readerInfoService.update(readerInfo);
            return ApiResponse.ok(updated);
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 删除读者
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        try {
            readerInfoService.delete(id);
            return ApiResponse.ok();
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PostMapping("/updatePassword")
    public ApiResponse<Void> updatePassword(@RequestParam Long id,
                                            @RequestParam String oldPassword,
                                            @RequestParam String newPassword) {
        try {
            readerInfoService.updatePassword(id, oldPassword, newPassword);
            return ApiResponse.ok();
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 支付罚款
     */
    @PostMapping("/payFine")
    public ApiResponse<Void> payFine(@RequestParam Long readerId, @RequestParam Double amount) {
        try {
            readerInfoService.payFine(readerId, amount);
            return ApiResponse.ok();
        } catch (BusinessException e) {
            return ApiResponse.fail(e.getCode(), e.getMessage());
        }
    }

    /**
     * 上传头像
     */
    @PostMapping("/uploadAvatar")
    public ApiResponse<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ApiResponse.fail(400, "文件不能为空");
        }

        try {
            String uploadDir = System.getProperty("user.dir") + "/uploads/avatars/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String originalFilename = file.getOriginalFilename();
            String suffix = "";
            if (originalFilename != null && originalFilename.lastIndexOf(".") > 0) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFilename = UUID.randomUUID().toString() + suffix;

            File dest = new File(dir, newFilename);
            file.transferTo(dest);

            String avatarPath = "/uploads/avatars/" + newFilename;
            return ApiResponse.ok(avatarPath);
        } catch (IOException e) {
            log.error("上传头像失败", e);
            return ApiResponse.fail(500, "上传失败: " + e.getMessage());
        }
    }
}