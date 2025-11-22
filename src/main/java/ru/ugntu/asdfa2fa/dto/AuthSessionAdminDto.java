package ru.ugntu.asdfa2fa.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
public class AuthSessionAdminDto {

    private Long id;
    private String userLogin;
    private OffsetDateTime createdAt;
    private String status;
    private String ipAddress;
}
