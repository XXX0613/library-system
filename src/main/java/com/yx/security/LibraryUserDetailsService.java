package com.yx.security;

import com.yx.entity.Admin;
import com.yx.entity.ReaderInfo;
import com.yx.repository.AdminRepository;
import com.yx.repository.ReaderInfoRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 自定义 UserDetailsService
 * 对接现有 Admin 表和 ReaderInfo 表，实现统一认证
 *
 * username 格式约定：
 * - 优先匹配 Admin.username
 * - 其次匹配 ReaderInfo.readerNumber
 * - 前端可通过 "/api/auth/login" 统一入口登录，
 *   也可在请求体中传入 userType 字段明确指定角色
 */
@Slf4j
@Service
public class LibraryUserDetailsService implements UserDetailsService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private ReaderInfoRepository readerInfoRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 先尝试从管理员表查询
        Optional<Admin> adminOpt = adminRepository.findByUsername(username);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            log.debug("从 Admin 表加载用户: username={}", username);
            return new LibraryUserDetails(
                    admin.getId(),
                    admin.getUsername(),
                    admin.getPassword(),
                    "admin"
            );
        }

        // 2. 再尝试从读者表查询（按 readerNumber）
        Optional<ReaderInfo> readerOpt = readerInfoRepository.findByReaderNumber(username);
        if (readerOpt.isPresent()) {
            ReaderInfo reader = readerOpt.get();
            if (reader.getStatus() != null && reader.getStatus() == 1) {
                throw new UsernameNotFoundException("该读者账号已被禁用");
            }
            log.debug("从 Reader 表加载用户: username={}", username);
            return new LibraryUserDetails(
                    reader.getId(),
                    reader.getReaderNumber(),
                    reader.getPassword(),
                    "reader"
            );
        }

        throw new UsernameNotFoundException("用户不存在: " + username);
    }

    /**
     * 根据用户类型加载用户
     *
     * @param username 用户名（admin用username，reader用readerNumber）
     * @param userType admin / reader
     */
    public UserDetails loadUserByUsernameAndType(String username, String userType) throws UsernameNotFoundException {
        if ("admin".equalsIgnoreCase(userType)) {
            Admin admin = adminRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("管理员不存在: " + username));
            return new LibraryUserDetails(
                    admin.getId(),
                    admin.getUsername(),
                    admin.getPassword(),
                    "admin"
            );
        } else if ("reader".equalsIgnoreCase(userType)) {
            ReaderInfo reader = readerInfoRepository.findByReaderNumber(username)
                    .orElseThrow(() -> new UsernameNotFoundException("读者不存在: " + username));
            if (reader.getStatus() != null && reader.getStatus() == 1) {
                throw new UsernameNotFoundException("该读者账号已被禁用");
            }
            return new LibraryUserDetails(
                    reader.getId(),
                    reader.getReaderNumber(),
                    reader.getPassword(),
                    "reader"
            );
        }
        throw new UsernameNotFoundException("不支持的用户类型: " + userType);
    }
}