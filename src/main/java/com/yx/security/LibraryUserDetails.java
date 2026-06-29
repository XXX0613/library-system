package com.yx.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * 自定义 UserDetails 实现
 * 统一封装 Admin 和 Reader 两种用户类型
 */
@Getter
public class LibraryUserDetails implements UserDetails {
    private static final long serialVersionUID = 1L;

    private final Long userId;
    private final String username;
    private final String password;
    private final String userType;       // "admin" 或 "reader"
    private final Collection<? extends GrantedAuthority> authorities;

    public LibraryUserDetails(Long userId, String username, String password, String userType) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.userType = userType;
        // admin → ROLE_ADMIN, reader → ROLE_READER
        String role = "admin".equals(userType) ? "ROLE_ADMIN" : "ROLE_READER";
        this.authorities = Collections.singletonList(new SimpleGrantedAuthority(role));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        // Reader 状态为1（禁用）时不可用
        return true;
    }
}