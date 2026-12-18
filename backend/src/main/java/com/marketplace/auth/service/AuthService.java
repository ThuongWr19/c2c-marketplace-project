package com.marketplace.auth.service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.marketplace.auth.domain.EmailVerificationTokenEntity;
import com.marketplace.auth.domain.RefreshTokenEntity;
import com.marketplace.auth.domain.UserEntity;
import com.marketplace.auth.domain.UserStatus;
import com.marketplace.auth.dto.LoginRequest;
import com.marketplace.auth.dto.LoginResponse;
import com.marketplace.auth.dto.RefreshTokenResponse;
import com.marketplace.auth.dto.RegisterRequest;
import com.marketplace.auth.dto.RegisterResponse;
import com.marketplace.auth.repository.EmailVerificationTokenRepository;
import com.marketplace.auth.repository.RefreshTokenRepository;
import com.marketplace.auth.repository.UserRepository;
import com.marketplace.common.exception.BusinessException;
import com.marketplace.common.util.JwtUtil;
import com.marketplace.common.util.SlugUtil;
import com.marketplace.common.util.TokenHashUtil;

/**
 * Service xử lý nghiệp vụ xác thực: đăng ký, đăng nhập, token.
 */
@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private static final int VERIFICATION_TOKEN_BYTES = 32;
    private static final int VERIFICATION_TOKEN_EXPIRY_HOURS = 24;
    private static final int REFRESH_TOKEN_BYTES = 48;
    private static final int REFRESH_TOKEN_EXPIRY_DAYS = 30;
    private static final int SLUG_MAX_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final SecureRandom secureRandom;
    private final Clock clock;

    public AuthService(UserRepository userRepository, EmailVerificationTokenRepository emailVerificationTokenRepository,
            PasswordEncoder passwordEncoder, JwtUtil jwtUtil, RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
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

    @Transactional
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for email domain: {}", extractDomain(request.email()));

        UserEntity user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BusinessException("INVALID_CREDENTIALS", "Email hoặc mật khẩu không đúng"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            log.warn("Login failed: invalid password for email doman: {}", extractDomain(request.email()));
            throw new BusinessException("INVALID_CREDENTIALS", "Email hoặc mật khẩu không đúng");
        }

        if (user.getStatus() != UserStatus.ACTIVE)
            throw new BusinessException("ACCOUNT_INACTIVE", "Tài khoản của bạn đã bị khóa hoặc chưa kích hoạt");
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());

        String refreshToken = createRefreshToken(user);

        log.info("User logged in: id={}", user.getId());

        return new LoginResponse(accessToken, refreshToken, LoginResponse.UserResponse.from(user));
    }

    @Transactional
    public RefreshTokenResponse refreshToken(String rawRefreshToken) {
        String tokenHash = TokenHashUtil.sha256Hex(rawRefreshToken);

        RefreshTokenEntity tokenEntity = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BusinessException("INVALID_REFRESH_TOKEN", "Refresh token không hợp lệ"));

        tokenEntity.useClock(clock);

        if (tokenEntity.isRevoked()) {
            throw new BusinessException("INVALID_REFRESH_TOKEN", "Refresh token đã hết hạn hoặc bị thu hồi");
        }
        if (tokenEntity.isExpired()) {
            throw new BusinessException("INVALID_REFRESH_TOKEN", "Refresh token đã hết hạn hoặc bị thu hồi");
        }
        if (!tokenEntity.isActive()) {
            throw new BusinessException("INVALID_REFRESH_TOKEN", "Refresh token không hợp lệ");
        }

        UserEntity user = tokenEntity.getUser();
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException("ACCOUNT_INACTIVE", "Tài khoản của bạn đã bị khóa hoặc chưa kích hoạt");
        }

        tokenEntity.revoke();
        refreshTokenRepository.save(tokenEntity);

        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());
        String newRefreshToken = createRefreshToken(user);

        log.info("Token refreshed for user: id={}", user.getId());
        return new RefreshTokenResponse(newAccessToken, newRefreshToken);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        String tokenHash = TokenHashUtil.sha256Hex(rawRefreshToken);

        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            token.revoke();
            refreshTokenRepository.save(token);
            log.info("Token revoked for user: id={}", token.getUser().getId());
        });
    }

    @Transactional
    public void logoutAll(Long userId) {
        List<RefreshTokenEntity> tokens = refreshTokenRepository.findAllByUser_IdAndRevokedAtIsNull(userId);

        tokens.forEach(token -> {
            token.revoke();
            refreshTokenRepository.save(token);
        });

        log.info("All tokens revoked for user: id={}", userId);
    }

    private String createRefreshToken(UserEntity user) {
        byte[] tokenBytes = new byte[REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(tokenBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        String tokenHash = TokenHashUtil.sha256Hex(rawToken);
        LocalDateTime expiresAt = LocalDateTime.now(clock).plusDays(REFRESH_TOKEN_EXPIRY_DAYS);

        RefreshTokenEntity refreshToken = RefreshTokenEntity.create(user, tokenHash, expiresAt);
        refreshTokenRepository.save(refreshToken);

        log.info("Refresh tokeen created for user: id={}", user.getId());

        return rawToken;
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
