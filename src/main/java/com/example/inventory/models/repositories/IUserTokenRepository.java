package com.example.inventory.models.repositories;

import com.example.inventory.models.entities.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IUserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshToken(String refreshToken);
    Optional<UserToken> findByAccessToken(String accessToken);
    List<UserToken> findAllByUserIdAndIsRevokedFalseAndIsExpiredFalse(Long userId);
}
