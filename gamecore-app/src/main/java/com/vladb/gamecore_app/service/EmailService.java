package com.vladb.gamecore_app.service;

import com.vladb.gamecore_app.dto.GameKeyInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;

    public void sendGameKeys(String toEmail, String userName, List<GameKeyInfo> keys) {
        log.info("Sending game keys email to: {}, keys count: {}", toEmail, keys.size());
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Your game keys from Gamecore");

            StringBuilder body = new StringBuilder();
            body.append("Hello, ").append(userName).append("!\n\n");
            body.append("Thank you for your purchase. Here are your game keys:\n\n");

            for (GameKeyInfo key : keys) {
                body.append("Game: ").append(key.gameName()).append("\n");
                body.append("Key: ").append(key.keyValue()).append("\n\n");
            }

            body.append("Enjoy your games!\nGamecore Team");

            message.setText(body.toString());
            mailSender.send(message);
            log.info("Game keys email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send game keys email to: {}, error: {}", toEmail, e.getMessage());
            throw e;
        }
    }

    public void sendSupportConfirmation(String toEmail, String reason, String description) {
        log.info("Sending support confirmation email to: {}, reason: {}", toEmail, reason);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Запит до підтримки: " + reason);

            String body = String.format(
                    """
                            Email: %s
                            
                            Опис:
                            %s
                            
                            Ми отримали ваш запит і зв'яжемось найближчим часом.
                            
                            Це повідомлення автоматичне.
                            
                            З найкращими побажаннями,
                            GameCore Support Team.""",
                    toEmail, description
            );

            message.setText(body);
            mailSender.send(message);
            log.info("Support confirmation email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send support confirmation email to: {}, error: {}", toEmail, e.getMessage());
            throw e;
        }
    }
}

