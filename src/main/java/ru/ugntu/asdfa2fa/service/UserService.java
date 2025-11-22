package ru.ugntu.asdfa2fa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.ugntu.asdfa2fa.entity.User;
import ru.ugntu.asdfa2fa.repository.UserRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public Optional<User> findByLogin(String login) {
        return userRepository.findByLogin(login);
    }

    // Простая проверка: пароль === passwordHash
    // (можем потом заменить на BCrypt)
    public boolean checkPassword(User user, String rawPassword) {
        return user.getPasswordHash().equals(rawPassword);
    }

    // Метод для создания пользователя в базе (по желанию)
    public User createUser(String login, String rawPassword, String email, String phone) {
        User user = User.builder()
                .login(login)
                .passwordHash(rawPassword)
                .email(email)
                .phone(phone)
                .accountStatus("ACTIVE")
                .build();

        return userRepository.save(user);
    }
}
