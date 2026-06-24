package com.example.inventory.models.services.impl;

import com.example.inventory.exceptions.HttpBadRequestException;
import com.example.inventory.exceptions.TokenRefreshException;
import com.example.inventory.models.dtos.req.LoginReq;
import com.example.inventory.models.dtos.req.TokenRefreshRequest;
import com.example.inventory.models.dtos.res.JwtRes;
import com.example.inventory.models.dtos.res.TokenRefreshResponse;
import com.example.inventory.models.entities.AppUser;
import com.example.inventory.models.entities.UserToken;
import com.example.inventory.models.repositories.IUserTokenRepository;
import com.example.inventory.models.services.IAuthService;
import com.example.inventory.security.jwt.JwtUtils;
import com.example.inventory.security.principal.MyUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final IUserTokenRepository userTokenRepository;

    @Override
    @Transactional
    public JwtRes login(LoginReq loginReq) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginReq.getUsername(), loginReq.getPassword())
            );
        } catch (AuthenticationException e) {
            throw new HttpBadRequestException("Username or password is incorrect");
        }

        MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
        AppUser user = userDetails.getUser();

        // 1. Generate Access Token & Refresh Token
        String accessToken = jwtUtils.generateAccessToken(user.getUsername());
        String refreshToken = jwtUtils.generateRefreshToken(user.getUsername());

        // 2. Save Token Info in Database
        UserToken userToken = UserToken.builder()
                .refreshToken(refreshToken)
                .accessToken(accessToken)
                .isRevoked(false)
                .isExpired(false)
                .user(user)
                .build();

        userTokenRepository.save(userToken);

        return JwtRes.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
    }

    @Override
    @Transactional
    public TokenRefreshResponse refreshToken(TokenRefreshRequest refreshReq) {
        String refreshTokenStr = refreshReq.getRefreshToken();

        // Look up token in DB
        UserToken tokenInDb = userTokenRepository.findByRefreshToken(refreshTokenStr)
                .orElseThrow(() -> new TokenRefreshException(refreshTokenStr, "Refresh token is not in database!"));

        // Check if token is revoked/expired
        if (tokenInDb.isRevoked() || tokenInDb.isExpired()) {
            throw new TokenRefreshException(refreshTokenStr, "Refresh token is revoked or expired!");
        }

        // Validate physical expiration of JWT
        if (jwtUtils.isTokenExpired(refreshTokenStr)) {
            tokenInDb.setExpired(true);
            userTokenRepository.save(tokenInDb);
            throw new TokenRefreshException(refreshTokenStr, "Refresh token is physically expired!");
        }

        AppUser user = tokenInDb.getUser();

        // Generate a new access token
        String newAccessToken = jwtUtils.generateAccessToken(user.getUsername());

        // Update token's access token value in DB
        tokenInDb.setAccessToken(newAccessToken);
        userTokenRepository.save(tokenInDb);

        return TokenRefreshResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshTokenStr)
                .build();
    }

    @Override
    @Transactional
    public void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof MyUserDetails userDetails) {
            AppUser user = userDetails.getUser();

            // Find all active tokens for this user
            List<UserToken> activeTokens = userTokenRepository
                    .findAllByUserIdAndIsRevokedFalseAndIsExpiredFalse(user.getId());

            // Use Java Stream API to map and update status of active tokens (no traditional loops or arrays allowed)
            List<UserToken> revokedTokens = activeTokens.stream()
                    .map(token -> {
                        token.setRevoked(true);
                        token.setExpired(true);
                        return token;
                    })
                    .collect(Collectors.toList());

            userTokenRepository.saveAll(revokedTokens);

            // Clear Security Context
            SecurityContextHolder.clearContext();
        } else {
            throw new HttpBadRequestException("User is not authenticated");
        }
    }
}
