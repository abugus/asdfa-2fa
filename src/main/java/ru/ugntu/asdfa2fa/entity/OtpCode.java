package ru.ugntu.asdfa2fa.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "otp_codes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // К какой сессии относится OTP
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private AuthSession session;

    // Каким каналом доставлен (EMAIL/SMS)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "channel_id", nullable = false)
    private DeliveryChannel channel;

    // Сам код (например, "824152")
    @Column(nullable = false, length = 10)
    private String value;

    // Когда сгенерирован
    @Column(nullable = false)
    private OffsetDateTime generatedAt;

    // Когда истекает
    @Column(nullable = false)
    private OffsetDateTime expiresAt;

    // Был ли использован?
    @Column(nullable = false)
    private boolean used;
}
