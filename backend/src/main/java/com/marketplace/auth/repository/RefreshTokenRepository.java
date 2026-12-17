package com.marketplace.auth.repository;

import com.marketplace.auth.domain.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {

    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    List<RefreshTokenEntity> findAllByUser_IdAndRevokedAtIsNull(Long userId);

    @Modifying
    @Query("DELETE FROM RefreshTokenEntity t WHERE t.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}