package com.vladb.gamecore_app.controller;

import com.vladb.gamecore_app.dto.SupportRequest;
import com.vladb.gamecore_app.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
@Tag(name = "Support", description = "User support requests")
public class SupportController {
    private final EmailService emailService;

    @Operation(summary = "Submit support request", description = "Sends a support confirmation email to the user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Message sent successfully"),
            @ApiResponse(responseCode = "500", description = "Email sending failed")
    })
    @PostMapping("/submit")
    public ResponseEntity<?> submitSupport(@RequestBody SupportRequest request) {
        try {
            emailService.sendSupportConfirmation(
                    request.email(),
                    request.reason(),
                    request.description()
            );
            return ResponseEntity.ok(Map.of("success", true, "message", "Повідомлення надіслано"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Сталася помилка при відправці пошти"));
        }
    }
}