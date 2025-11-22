package ru.ugntu.asdfa2fa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ugntu.asdfa2fa.entity.AuthSession;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {
}
