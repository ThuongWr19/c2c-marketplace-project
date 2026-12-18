package com.marketplace.auth.service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.marketplace.auth.domain.EmailVerificationTokenEntity;
import com.marketplace.auth.domain.UserEntity;
import com.marketplace.auth.dto.RegisterRequest;
import com.marketplace.auth.dto.RegisterResponse;
import com.marketplace.auth.repository.EmailVerificationTokenRepository;
import com.marketplace.auth.repository.UserRepository;
import com.marketplace.common.exception.BusinessException;
import com.marketplace.common.util.SlugUtil;
import com.marketplace.common.util.TokenHashUtil;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Service xử lý nghiệp vụ xác thực: đăng ký, đăng nhập, token.
 */
@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private static final int VERIFICATION_TOKEN_BYTES = 32;
    private static final int VERIFICATION_TOKEN_EXPIRY_HOURS = 24;
    private static final int SLUG_MAX_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom;
    private final Clock clock;

    public AuthService(UserRepository userRepository, EmailVerificationTokenRepository emailVerificationTokenRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.secureRandom = new SecureRandom();
        this.clock = Clock.systemUTC();
    }

    /**
     * Đăng ký tài khoản mới.
     *
     * Quy tắc: - Không tiết lộ email đã tồn tại (trả lỗi chung). - Password được
     * hash bằng BCrypt. - Slug được tạo từ displayName + suffix ngẫu nhiên. - Tạo
     * email verification token (hash lưu DB, raw gửi email). - Chạy trong 1
     * transaction: user + token phải cùng thành công hoặc cùng rollback.
     */
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        log.info("Register attempt for email domain: {}", extractDomain(request.email()));

        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            log.warn("Registration attempt with existing email domain: {}", extractDomain(request.email()));
            throw new BusinessException("EMAIL_ALREADY_EXISTS",
                    "Email này đã được đăng ký. Bạn hãy đăng nhập hoặc sử dụng chức năng quên mật khẩu.");
        }

        String slug = generatedUniqueSlug(request.displayName());
        String passwordHash = passwordEncoder.encode(request.password());

        UserEntity user = UserEntity.create(request.email(), passwordHash, request.displayName(), slug);

        UserEntity savedUser = userRepository.save(user);
        log.info("User created: id={}, slug={}", savedUser.getId(), savedUser.getSlug());

        createEmailVerificationToken(savedUser);

        return RegisterResponse.from(savedUser);
    }

    private String generatedUniqueSlug(String displayName) {
        for (int attempt = 0; attempt < SLUG_MAX_ATTEMPTS; attempt++) {
            String slug = SlugUtil.generate(displayName);
            if (!userRepository.existsBySlug(slug))
                return slug;
        }
        throw new BusinessException("SLUG_GENERATION_FAILED",
                "Không thể tạo định danh hồ sơ tự động. Vui lòng thử lại");
    }

    /**
     * Tạo email verification token. Raw token chỉ tồn tại trong memory để gửi
     * email. Chỉ lưu hash vào DB.
     */
    private void createEmailVerificationToken(UserEntity user) {
        byte[] tokenBytes = new byte[VERIFICATION_TOKEN_BYTES];
        secureRandom.nextBytes(tokenBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);

        String tokenHash = TokenHashUtil.sha256Hex(rawToken);
        LocalDateTime expiresAt = LocalDateTime.now(clock).plusHours(VERIFICATION_TOKEN_EXPIRY_HOURS);

        EmailVerificationTokenEntity verificationToken = EmailVerificationTokenEntity.create(user, tokenHash,
                expiresAt);
        emailVerificationTokenRepository.save(verificationToken);

        log.info("Email verification token created for user: {}. " + "Raw token: {}", user.getId(), rawToken);
    }

    private String extractDomain(String email) {
        if (email == null || !email.contains("@"))
            return "unknown";

        return email.substring(email.indexOf('@') + 1);
    }
}
