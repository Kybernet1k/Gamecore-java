package com.vladb.gamecore_app.service;

import com.vladb.gamecore_app.entity.User;
import com.vladb.gamecore_app.entity.UserProfile;
import com.vladb.gamecore_app.repository.UserProfileRepository;
import com.vladb.gamecore_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public User register(User user) {
        log.info("Registering new user with email: {}", user.getEmail());
        if (userRepository.existsByEmail(user.getEmail())) {
            log.error("Email already exists: {}", user.getEmail());
            throw new RuntimeException("Email already exists");
        }
        if (userRepository.existsByUserName(user.getUserName())) {
            log.error("Username already exists: {}", user.getUserName());
            throw new RuntimeException("Username already exists");
        }

        user.setHashedPassword(passwordEncoder.encode(user.getHashedPassword()));
        user.setRoleName("User");
        user.setUserProfile(createDefaultProfile(user, null));

        User saved = userRepository.save(user);
        log.info("User registered successfully with id: {}", saved.getUserId());
        return saved;
    }

    public User findOrCreateOAuth2User(String email, String name, String avatar) {
        log.info("Finding or creating OAuth2 user with email: {}", email);
        return userRepository.findByEmail(email).orElseGet(() -> {
            log.info("Creating new OAuth2 user with email: {}", email);
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setUserName(name);
            newUser.setHashedPassword("oauth2");
            newUser.setRoleName("User");

            UserProfile profile = new UserProfile();
            profile.setAvatarPath(avatar != null ? avatar : "/img/default.png");
            profile.setDescription("New user");
            profile.setRegistrationDate(LocalDateTime.now());
            profile.setUser(newUser);

            newUser.setUserProfile(profile);
            User saved = userRepository.save(newUser);
            log.info("OAuth2 user created with id: {}", saved.getUserId());
            return saved;
        });
    }

    public User findByEmail(String email) {
        log.info("Finding user by email: {}", email);
        return userRepository.findByEmail(email).orElseThrow(() -> {
            log.error("User not found with email: {}", email);
            return new RuntimeException("User not found");
        });
    }

    public User findById(Integer id) {
        log.info("Finding user by id: {}", id);
        return userRepository.findById(id).orElseThrow(() -> {
            log.error("User not found with id: {}", id);
            return new RuntimeException("User not found");
        });
    }

    private UserProfile createDefaultProfile(User user, String avatar) {
        log.info("Creating default profile for user: {}", user.getEmail());
        UserProfile profile = new UserProfile();
        profile.setAvatarPath(avatar != null ? avatar : "/img/default.png");
        profile.setDescription("New user");
        profile.setRegistrationDate(LocalDateTime.now());
        profile.setUser(user);
        return profile;
    }
}
