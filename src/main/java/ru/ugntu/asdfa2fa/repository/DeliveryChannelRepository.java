package ru.ugntu.asdfa2fa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ugntu.asdfa2fa.entity.DeliveryChannel;

import java.util.Optional;

public interface DeliveryChannelRepository extends JpaRepository<DeliveryChannel, Long> {

    Optional<DeliveryChannel> findByType(String type);
}
