package com.student.management.service;

import com.student.management.dto.LoginRequest;
import com.student.management.dto.LoginResponse;
import com.student.management.entity.Admin;
import com.student.management.exception.BusinessException;
import com.student.management.repository.AdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        Admin admin = adminRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    logger.warn("登录失败: 用户名不存在 - {}", request.getUsername());
                    return new BusinessException("用户名或密码错误");
                });

        if (!passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
            logger.warn("登录失败: 密码错误 - {}", request.getUsername());
            throw new BusinessException("用户名或密码错误");
        }

        // 简化的 token 生成（实际项目应使用 JWT）
        String token = Base64.getEncoder().encodeToString(
                (admin.getUsername() + ":" + System.currentTimeMillis()).getBytes());

        logger.info("用户登录成功: {}", admin.getUsername());
        return new LoginResponse(token, admin.getUsername());
    }
}
