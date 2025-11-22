package ru.ugntu.asdfa2fa.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ugntu.asdfa2fa.dto.AuthSessionAdminDto;
import ru.ugntu.asdfa2fa.dto.UserAdminDto;
import ru.ugntu.asdfa2fa.entity.AuthSession;
import ru.ugntu.asdfa2fa.entity.User;
import ru.ugntu.asdfa2fa.repository.AuthSessionRepository;
import ru.ugntu.asdfa2fa.repository.UserRepository;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final AuthSessionRepository authSessionRepository;

    @GetMapping("/users")
    public List<UserAdminDto> getUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(u -> new UserAdminDto(
                        u.getId(),
                        u.getLogin(),
                        u.getEmail(),
                        u.getPhone(),
                        u.getAccountStatus()
                ))
                .toList();
    }

    @GetMapping("/sessions")
    public List<AuthSessionAdminDto> getSessions() {
        List<AuthSession> sessions = authSessionRepository.findAll();
        return sessions.stream()
                .map(s -> new AuthSessionAdminDto(
                        s.getId(),
                        s.getUser().getLogin(),
                        s.getCreatedAt(),
                        s.getStatus(),
                        s.getIpAddress()
                ))
                .toList();
    }
}
