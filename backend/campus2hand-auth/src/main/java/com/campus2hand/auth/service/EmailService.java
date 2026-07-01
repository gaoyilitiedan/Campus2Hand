package com.campus2hand.auth.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 邮件服务（暂不启用）。
 * 移除 spring-boot-starter-mail 后，不再依赖 JavaMailSender。
 */
@Slf4j
@Service
public class EmailService {

    public void sendVerifyCode(String toEmail, String code) {
        log.info("[SKIP] Verify code for {}: {}", toEmail, code);
    }

    public void sendVerifyEmail(String toEmail, String token) {
        log.info("[SKIP] Verify email for {}: token={}", toEmail, token);
    }

    public void sendPasswordResetEmail(String toEmail, String token) {
        log.info("[SKIP] Password reset for {}: token={}", toEmail, token);
    }
}
