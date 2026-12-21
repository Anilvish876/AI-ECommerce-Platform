package com.anil.ecommerce.userservice.repository;

import com.anil.ecommerce.userservice.entity.UserAddress;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserAddressRepository
        extends JpaRepository<UserAddress, UUID> {

    List<UserAddress> findAllByUserId(UUID userId);

    Optional<UserAddress> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByUserIdAndDefaultAddressTrue(UUID userId);

    Optional<UserAddress> findByUserIdAndDefaultAddressTrue(UUID userId);

    List<UserAddress> findAllByUserIdAndDefaultAddressTrue(UUID userId);

    List<UserAddress> findAllByUserIdOrderByCreatedAtAsc(UUID userId);

    Page<UserAddress> findAllByUserId(UUID userId, Pageable pageable);
}