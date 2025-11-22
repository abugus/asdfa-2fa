package ru.ugntu.asdfa2fa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VerifyOtpRequest {

    @NotNull
    private Long sessionId;

    @NotBlank
    private String code;
}
