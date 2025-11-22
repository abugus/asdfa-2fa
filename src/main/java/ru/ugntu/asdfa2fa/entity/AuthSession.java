package ru.ugntu.asdfa2fa.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "auth_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // связь с пользователем
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // время создания сессии
    @Column(nullable = false)
    private OffsetDateTime createdAt;

    // статус: ACTIVE / SUCCESS / REJECTED / EXPIRED
    @Column(length = 20)
    private String status;

    @Column(length = 45)
    private String ipAddress;
}
