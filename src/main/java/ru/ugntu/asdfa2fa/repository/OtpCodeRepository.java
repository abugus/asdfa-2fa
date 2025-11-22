package ru.ugntu.asdfa2fa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ugntu.asdfa2fa.entity.OtpCode;

import java.util.Optional;

public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {

    Optional<OtpCode> findTopBySessionIdOrderByGeneratedAtDesc(Long sessionId);

    Optional<OtpCode> findBySessionIdAndValue(Long sessionId, String value);
}
