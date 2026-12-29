package com.queueless.backend.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByEmail(String email);

    // Har request par check: user active ho, aur uska business bhi (Super Admin ka business nahi hota)
    @Query("select count(u) > 0 from User u left join u.business b where u.id = :id "
            + "and u.active = true "
            + "and (b is null or b.status = com.queueless.backend.business.BusinessStatus.ACTIVE)")
    boolean canAccess(@Param("id") UUID id);

    Optional<User> findByEmail(String email);

    Optional<User> findByIdAndBusinessIdAndRole(UUID id, UUID businessId, Role role);

    List<User> findByBusinessIdAndRoleOrderByFullNameAsc(UUID businessId, Role role);
}