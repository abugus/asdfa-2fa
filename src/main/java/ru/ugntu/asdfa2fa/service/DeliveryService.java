package ru.ugntu.asdfa2fa.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.ugntu.asdfa2fa.entity.DeliveryChannel;
import ru.ugntu.asdfa2fa.entity.User;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private static final Logger log = LoggerFactory.getLogger(DeliveryService.class);

    public void sendCode(User user, DeliveryChannel channel, String code) {

        switch (channel.getType()) {
            case "SMS" -> log.info("Отправка SMS: {} -> {}   КОД: {}", user.getLogin(), user.getPhone(), code);
            case "EMAIL" -> log.info("Отправка EMAIL: {} -> {}   КОД: {}", user.getLogin(), user.getEmail(), code);
            case "PUSH" -> log.info("Отправка PUSH уведомления: {}   КОД: {}", user.getLogin(), code);
            default -> log.warn("Неизвестный канал доставки: {}", channel.getType());
        }
    }
}
