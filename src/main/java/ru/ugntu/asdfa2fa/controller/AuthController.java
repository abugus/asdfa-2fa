package ru.ugntu.asdfa2fa.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ugntu.asdfa2fa.dto.LoginRequest;
import ru.ugntu.asdfa2fa.dto.LoginResponse;
import ru.ugntu.asdfa2fa.dto.VerifyOtpRequest;
import ru.ugntu.asdfa2fa.dto.VerifyOtpResponse;
import ru.ugntu.asdfa2fa.entity.AuthSession;
import ru.ugntu.asdfa2fa.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "2FA Authentication API", description = "Endpoints for login and OTP verification")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // Шаг 1 — логин, отправляем OTP
    @Operation(
            summary = "Login and request OTP",
            description = "Проверяет логин и пароль, создаёт сессию и отправляет одноразовый код"
    )
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        String ip = httpRequest.getRemoteAddr();

        AuthSession session = authService.startAuthentication(request, ip);

        return ResponseEntity.ok(
                new LoginResponse(session.getId(), "OTP code sent")
        );
    }

    // Шаг 2 — проверка OTP + возврат роли
    @Operation(
            summary = "Verify OTP",
            description = "Проверяет введённый одноразовый код и завершает аутентификацию"
    )
    @PostMapping("/verify")
    public ResponseEntity<VerifyOtpResponse> verify(
            @Valid @RequestBody VerifyOtpRequest request
    ) {
        var result = authService.verifyOtp(request.getSessionId(), request.getCode());

        return ResponseEntity.ok(
                new VerifyOtpResponse(
                        result.isSuccess(),
                        result.isSuccess() ? "Authentication successful" : "Invalid or expired code",
                        result.getRole() // ← возвращаем роль!
                )
        );
    }
}
