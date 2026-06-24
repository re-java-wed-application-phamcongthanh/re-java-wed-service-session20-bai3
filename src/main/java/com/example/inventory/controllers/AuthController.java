package com.example.inventory.controllers;

import com.example.inventory.models.dtos.req.LoginReq;
import com.example.inventory.models.dtos.req.TokenRefreshRequest;
import com.example.inventory.models.dtos.wrapper.DataRes;
import com.example.inventory.models.services.IAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;

    @PostMapping("/login")
    public ResponseEntity<DataRes> login(@Valid @RequestBody LoginReq req) {
        return ResponseEntity.ok(
                DataRes.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .data(authService.login(req))
                        .build()
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<DataRes> refresh(@Valid @RequestBody TokenRefreshRequest req) {
        return ResponseEntity.ok(
                DataRes.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .data(authService.refreshToken(req))
                        .build()
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<DataRes> logout() {
        authService.logout();
        return ResponseEntity.ok(
                DataRes.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .data("Logout successfully")
                        .build()
        );
    }
}
