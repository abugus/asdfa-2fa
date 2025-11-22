package ru.ugntu.asdfa2fa.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VerifyOtpResponse {
    private boolean success;
    private String message;
    private String role;   // ← добавили роль
}
