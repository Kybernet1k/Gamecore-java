package com.vladb.gamecore_app.service;

import com.vladb.gamecore_app.entity.User;
import com.vladb.gamecore_app.entity.UserProfile;
import com.vladb.gamecore_app.repository.UserProfileRepository;
import com.vladb.gamecore_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService {
    private final UserProfileRepository userProfileRepository;
    private final UserRepository userRepository;

    @Value("${upload.path}")
    private String baseUploadPath;

    public UserProfile getUserProfile(Integer id) {
        log.info("Getting profile for user id: {}", id);
        return userProfileRepository.findById(id).orElseThrow(() -> {
            log.error("Profile not found for user id: {}", id);
            return new RuntimeException("Profile not found");
        });
    }

    public UserProfile updateDescription(Integer userId, String description) {
        log.info("Updating description for user id: {}", userId);
        UserProfile userProfile = getUserProfile(userId);
        userProfile.setDescription(description);
        UserProfile saved = userProfileRepository.save(userProfile);
        log.info("Description updated for user id: {}", userId);
        return saved;
    }

    public UserProfile updateAvatar(Integer userId, MultipartFile file) throws IOException {
        log.info("Updating avatar for user id: {}, file: {}", userId, file.getOriginalFilename());
        String cleanOriginalName = file.getOriginalFilename().replace(" ", "_");
        String filename = "avatar_" + userId + "_" + cleanOriginalName;
        Path uploadPath = Paths.get(baseUploadPath, "avatars");
        Files.createDirectories(uploadPath);
        Files.copy(file.getInputStream(), uploadPath.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
        log.info("Avatar file saved: {}", filename);

        UserProfile userProfile = getUserProfile(userId);
        userProfile.setAvatarPath("/uploads/avatars/" + filename);
        UserProfile saved = userProfileRepository.save(userProfile);
        log.info("Avatar path updated for user id: {}", userId);
        return saved;
    }

    public User updateEmail(Integer userId, String email) {
        log.info("Updating email for user id: {}", userId);
        User user = userRepository.findById(userId).orElseThrow(() -> {
            log.error("User not found with id: {}", userId);
            return new RuntimeException("User not found");
        });
        user.setEmail(email);
        User saved = userRepository.save(user);
        log.info("Email updated for user id: {}", userId);
        return saved;
    }

    public User updateUserName(Integer userId, String userName) {
        log.info("Updating username for user id: {}", userId);
        User user = userRepository.findById(userId).orElseThrow(() -> {
            log.error("User not found with id: {}", userId);
            return new RuntimeException("User not found");
        });
        user.setUserName(userName);
        User saved = userRepository.save(user);
        log.info("Username updated for user id: {}", userId);
        return saved;
    }
}

