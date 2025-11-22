package ru.ugntu.asdfa2fa.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank
    private String login;

    @NotBlank
    private String password;

    // EMAIL / SMS — по умолчанию EMAIL, если не передали
    private String channelType = "EMAIL";
}
