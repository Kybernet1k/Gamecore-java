package com.vladb.gamecore_app.controller;
import com.vladb.gamecore_app.dto.ProfileDto;
import com.vladb.gamecore_app.entity.User;
import com.vladb.gamecore_app.entity.UserProfile;
import com.vladb.gamecore_app.service.JwtService;
import com.vladb.gamecore_app.service.ProfileService;
import com.vladb.gamecore_app.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;


@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Tag(name = "Profile", description = "User profile management")
public class ProfileController {

    private final ProfileService profileService;
    private final JwtService jwtService;

    @Operation(summary = "Get user profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile found"),
            @ApiResponse(responseCode = "404", description = "Profile not found")
    })
    @GetMapping("/{userId}")
    public ProfileDto getProfile(@PathVariable Integer userId) {
        UserProfile profile = profileService.getUserProfile(userId);
        return new ProfileDto(
                profile.getUser().getUserName(),
                profile.getUser().getEmail(),
                profile.getAvatarPath(),
                profile.getDescription(),
                profile.getRegistrationDate()
        );
    }

    @Operation(summary = "Update description")
    @PatchMapping("/{userId}/description")
    public UserProfile updateDescription(@PathVariable Integer userId,
                                         @RequestBody Map<String, String> body) {
        return profileService.updateDescription(userId, body.get("description"));
    }

    @Operation(summary = "Update avatar")
    @PatchMapping("/{userId}/avatar")
    public UserProfile updateAvatar(@PathVariable Integer userId,
                                    @RequestParam("avatar") MultipartFile file) throws IOException {
        return profileService.updateAvatar(userId, file);
    }
    @Operation(summary = "Update email")
    @PatchMapping("/{userId}/email")
    public User updateEmail(@PathVariable Integer userId,
                            @RequestBody Map<String, String> body) {
        return profileService.updateEmail(userId, body.get("email"));
    }

    @Operation(summary = "Update username")
    @PatchMapping("/{userId}/username")
    public User updateUserName(@PathVariable Integer userId,
                               @RequestBody Map<String, String> body) {
        return profileService.updateUserName(userId, body.get("userName"));
    }

    @Operation(summary = "Get user")
    @GetMapping("/getuser")
    public ResponseEntity<?> getUser(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Integer userId = jwtService.extractUserIdFromJwtToken(token);
        UserProfile profile = profileService.getUserProfile(userId);

        return ResponseEntity.ok(Map.of(
                "username", profile.getUser().getUserName(),
                "avatar", profile.getAvatarPath() != null ? profile.getAvatarPath() : "/img/default.png"
        ));
    }
}
