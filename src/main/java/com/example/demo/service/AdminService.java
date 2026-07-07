package com.example.demo.service;

import com.example.demo.entity.SysUser;
import com.example.demo.repository.SysUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    private final SysUserRepository userRepository;

    public AdminService(SysUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Page<SysUser> listUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public SysUser updateUser(Long id, SysUser user) {
        SysUser exist = userRepository.findById(id).orElse(null);
        if (exist == null) {
            return null;
        }
        if (user.getNickname() != null) {
            exist.setNickname(user.getNickname());
        }
        if (user.getEmail() != null) {
            exist.setEmail(user.getEmail());
        }
        if (user.getPhone() != null) {
            exist.setPhone(user.getPhone());
        }
        return userRepository.save(exist);
    }

    public SysUser updateStatus(Long id, Integer status) {
        SysUser user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return null;
        }
        user.setStatus(status);
        return userRepository.save(user);
    }
}
