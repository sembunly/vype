package com.sembunly.vype.modules.auth.repository;

import com.sembunly.vype.modules.auth.entity.EmailVerificationToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from EmailVerificationToken t join fetch t.user where t.tokenHash = :hash")
    Optional<EmailVerificationToken> findForUpdateByTokenHash(@Param("hash") String hash);

    @Modifying
    @Query("update EmailVerificationToken t set t.verifiedAt = :now where t.user.id = :userId and t.verifiedAt is null")
    int invalidateForUser(@Param("userId") UUID userId, @Param("now") Instant now);
}
