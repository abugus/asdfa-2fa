package ru.ugntu.asdfa2fa.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ugntu.asdfa2fa.entity.AuthSession;
import ru.ugntu.asdfa2fa.entity.DeliveryChannel;
import ru.ugntu.asdfa2fa.entity.OtpCode;
import ru.ugntu.asdfa2fa.repository.OtpCodeRepository;
import ru.ugntu.asdfa2fa.util.OtpGenerator;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpCodeRepository otpCodeRepository;

    @Transactional
    public OtpCode generateOtp(AuthSession session, DeliveryChannel channel, int length, int ttlSeconds) {
        String code = OtpGenerator.generateNumericCode(length);
        OffsetDateTime now = OffsetDateTime.now();

        OtpCode otp = OtpCode.builder()
                .session(session)
                .channel(channel)
                .value(code)
                .generatedAt(now)
                .expiresAt(now.plusSeconds(ttlSeconds))
                .used(false)
                .build();

        return otpCodeRepository.save(otp);
    }

    @Transactional
    public boolean verifyCode(Long sessionId, String value) {
        return otpCodeRepository.findBySessionIdAndValue(sessionId, value)
                .filter(otp -> !otp.isUsed()) // не использован ранее
                .filter(otp -> otp.getExpiresAt().isAfter(OffsetDateTime.now())) // не просрочен
                .map(otp -> {
                    otp.setUsed(true); // метим как использованный
                    otpCodeRepository.save(otp);
                    return true;
                })
                .orElse(false);
    }
}
