package ru.ugntu.asdfa2fa.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import ru.ugntu.asdfa2fa.dto.LoginRequest;
import ru.ugntu.asdfa2fa.entity.AuthSession;
import ru.ugntu.asdfa2fa.entity.DeliveryChannel;
import ru.ugntu.asdfa2fa.entity.User;
import ru.ugntu.asdfa2fa.repository.AuthSessionRepository;
import ru.ugntu.asdfa2fa.repository.DeliveryChannelRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final AuthSessionRepository authSessionRepository;
    private final DeliveryChannelRepository deliveryChannelRepository;
    private final OtpService otpService;
    private final DeliveryService deliveryService;

    // Шаг 1 — начало аутентификации (логин + пароль)
    @Transactional
    public AuthSession startAuthentication(LoginRequest request, String ipAddress) {

        // 1. Ищем пользователя
        User user = userService.findByLogin(request.getLogin())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // 2. Проверяем статус
        if (!"ACTIVE".equalsIgnoreCase(user.getAccountStatus())) {
            throw new IllegalStateException("Account is not active");
        }

        // 3. Проверяем пароль
        if (!userService.checkPassword(user, request.getPassword())) {
            throw new IllegalArgumentException("Invalid login or password");
        }

        // 4. Создаём сессию
        AuthSession session = AuthSession.builder()
                .user(user)
                .createdAt(OffsetDateTime.now())
                .status("ACTIVE")
                .ipAddress(ipAddress)
                .build();

        session = authSessionRepository.save(session);

        // 5. Определяем канал доставки
        String channelType = request.getChannelType() != null ? request.getChannelType() : "EMAIL";

        DeliveryChannel channel = deliveryChannelRepository.findByType(channelType)
                .orElseThrow(() -> new IllegalArgumentException("Delivery channel not found: " + channelType));

        // 6. Генерируем OTP (6 цифр, 5 минут)
        var otp = otpService.generateOtp(session, channel, 6, 300);

        // 7. "Отправка" кода (лог)
        deliveryService.sendCode(user, channel, otp.getValue());

        return session;
    }

    // Шаг 2 — проверка OTP
    @Transactional
    public VerifyOtpResult verifyOtp(Long sessionId, String code) {

        // 1. Проверяем код через OtpService
        boolean success = otpService.verifyCode(sessionId, code);

        // 2. Находим сессию
        AuthSession session = authSessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        // 3. Обновляем статус сессии
        if (success) {
            session.setStatus("SUCCESS");
        } else {
            session.setStatus("REJECTED");
        }

        authSessionRepository.save(session);

        // 4. Если успех — достаём пользователя и его роль
        String role = null;
        if (success) {
            User user = session.getUser();
            role = user.getRole(); // "USER" или "ADMIN"

            // Создаём Authentication с ролью и кладём в SecurityContext,
            // чтобы Spring Security знал, кто залогинен и с какими правами
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                            user.getLogin(),
                            null,
                            java.util.List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
                    );

            SecurityContextHolder.getContext().setAuthentication(auth);

            RequestAttributes attr = RequestContextHolder.getRequestAttributes();
            if (attr != null) {
                HttpServletRequest request = ((ServletRequestAttributes) attr).getRequest();
                HttpSession sessionHttp = request.getSession(true);
                sessionHttp.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                        SecurityContextHolder.getContext());
            }

        }

        // 5. Возвращаем результат (успех + роль)
        return new VerifyOtpResult(success, role);
    }

    @Data
    @AllArgsConstructor
    public class VerifyOtpResult {
        private boolean success;
        private String role;
    }
}
