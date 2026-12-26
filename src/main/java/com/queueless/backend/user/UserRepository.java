package com.queueless.backend.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByEmail(String email);

    boolean existsByIdAndActiveTrue(UUID id);

    Optional<User> findByEmail(String email);

    Optional<User> findByIdAndBusinessIdAndRole(UUID id, UUID businessId, Role role);

    List<User> findByBusinessIdAndRoleOrderByFullNameAsc(UUID businessId, Role role);
}