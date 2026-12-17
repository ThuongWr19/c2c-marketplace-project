package com.marketplace.auth.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marketplace.auth.domain.DeviceTokenEntity;

public interface DeviceTokenRepository extends JpaRepository<DeviceTokenEntity, Long> {

    Optional<DeviceTokenEntity> findByTokenHash(String tokenHash);

    List<DeviceTokenEntity> findAllByUser_IdAndActiveTrue(Long userId);
}
