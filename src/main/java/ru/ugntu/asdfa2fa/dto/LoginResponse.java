package ru.ugntu.asdfa2fa.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {

    private Long sessionId;
    private String message;
}
