package ru.ugntu.asdfa2fa.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "delivery_channels")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryChannel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String type; // EMAIL, SMS, PUSH

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 15)
    private String status; // ACTIVE / INACTIVE
}
