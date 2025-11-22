package ru.ugntu.asdfa2fa.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserAdminDto {

    private Long id;
    private String login;
    private String email;
    private String phone;
    private String accountStatus;
}
