package com.example.inventory.models.services;

import com.example.inventory.models.dtos.req.LoginReq;
import com.example.inventory.models.dtos.req.TokenRefreshRequest;
import com.example.inventory.models.dtos.res.JwtRes;
import com.example.inventory.models.dtos.res.TokenRefreshResponse;

public interface IAuthService {
    JwtRes login(LoginReq loginReq);
    TokenRefreshResponse refreshToken(TokenRefreshRequest refreshReq);
    void logout();
}
