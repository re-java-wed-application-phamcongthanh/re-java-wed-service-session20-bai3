package com.example.inventory.models.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_tokens")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "refresh_token", unique = true, nullable = false, length = 1024)
    private String refreshToken;

    @Column(name = "access_token", nullable = true, length = 1024)
    private String accessToken;

    @Column(name = "is_revoked", nullable = false)
    private boolean isRevoked;

    @Column(name = "is_expired", nullable = false)
    private boolean isExpired;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;
}
