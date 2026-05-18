package com.gradnexa.wear.repository;

import com.gradnexa.wear.entity.ReferralCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReferralCodeRepository extends JpaRepository<ReferralCode, Long> {
    Optional<ReferralCode> findByOwnerId(Long userId);
    Optional<ReferralCode> findByCode(String code);
}