package com.vladb.gamecore_app.messaging;

import com.vladb.gamecore_app.config.RabbitMQConfig;
import com.vladb.gamecore_app.dto.EmailMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailProducer {

    private final AmqpTemplate amqpTemplate;

    public void sendEmailMessage(EmailMessage message) {
        log.info("Sending email message to queue for user: {}", message.userName());
        amqpTemplate.convertAndSend(
                RabbitMQConfig.EMAIL_EXCHANGE,
                RabbitMQConfig.EMAIL_ROUTING_KEY,
                message
        );
        log.info("Message sent to queue successfully");
    }
}