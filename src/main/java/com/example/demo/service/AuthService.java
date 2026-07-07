package com.example.demo.service;

import com.example.demo.entity.SysUser;
import com.example.demo.repository.SysUserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final SysUserRepository userRepository;

    public AuthService(SysUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public SysUser login(String username, String password) {
        SysUser user = userRepository.findByUsername(username);
        if (user == null || user.getStatus() != 1) return null;
        // 简单密码比较，实际项目应使用 BCrypt
        if (!password.equals(user.getPassword())) return null;
        return user;
    }

    public SysUser register(SysUser user) {
        if (userRepository.findByUsername(user.getUsername()) != null) return null;
        user.setRole(0);
        user.setStatus(1);
        return userRepository.save(user);
    }

    public SysUser findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
}
