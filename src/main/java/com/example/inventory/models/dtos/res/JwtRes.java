package com.example.inventory.models.dtos.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JwtRes {
    private String accessToken;
    @Builder.Default
    private String type = "Bearer";
    private String refreshToken;
    private String username;
    private String email;
}
