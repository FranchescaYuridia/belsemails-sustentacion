package com.belsemerch.mailing.persistence.repository;

import com.belsemerch.mailing.persistence.entity.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Integer> {

    //bloquea el registro para renovarlo
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        update RefreshToken token
        set token.revokedAt = :now
        where token.familyId = :familyId
          and token.revokedAt is null
        """)
    int revokeFamily(
            @Param("familyId") UUID familyId,
            @Param("now") Instant now
    );

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        update RefreshToken token
        set token.revokedAt = :now
        where token.user.userId = :userId
          and token.revokedAt is null
        """)
    int revokeByUserId(@Param("userId") Integer userId, @Param("now") Instant now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from RefreshToken token where token.user.userId = :userId")
    void deleteByUserId(@Param("userId") Integer userId);
}
