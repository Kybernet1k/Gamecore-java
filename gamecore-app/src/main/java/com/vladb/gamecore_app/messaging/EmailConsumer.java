package com.vladb.gamecore_app.messaging;

import com.vladb.gamecore_app.config.RabbitMQConfig;
import com.vladb.gamecore_app.dto.EmailMessage;
import com.vladb.gamecore_app.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailConsumer {

    private final EmailService emailService;

    @RabbitListener(queues = RabbitMQConfig.EMAIL_QUEUE)
    public void consumeEmailMessage(EmailMessage message) {
        log.info("Received email message type: {} for user: {}", message.type(), message.userName());
        try {
            if ("support".equals(message.type())) {
                emailService.sendSupportConfirmation(
                        message.toEmail(),
                        message.keys().get(0).gameName(),
                        message.keys().get(0).keyValue()
                );
            } else {
                emailService.sendGameKeys(message.toEmail(), message.userName(), message.keys());
            }
            log.info("Email sent successfully to: {}", message.toEmail());
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", message.toEmail(), e.getMessage());
        }
    }
}