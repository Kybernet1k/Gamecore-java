package com.vladb.gamecore_app.unit;

import com.vladb.gamecore_app.entity.User;
import com.vladb.gamecore_app.repository.UserProfileRepository;
import com.vladb.gamecore_app.repository.UserRepository;
import com.vladb.gamecore_app.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUserId(1);
        testUser.setUserName("testuser");
        testUser.setEmail("test@test.com");
        testUser.setHashedPassword("hashedpassword");
        testUser.setRoleName("User");
    }

    @Test
    void register_Success() {
        when(userRepository.existsByEmail("test@test.com")).thenReturn(false);
        when(userRepository.existsByUserName("testuser")).thenReturn(false);
        when(passwordEncoder.encode("hashedpassword")).thenReturn("encoded");
        when(userRepository.save(any())).thenReturn(testUser);

        User result = userService.register(testUser);

        assertNotNull(result);
        verify(userRepository).save(any());
    }

    @Test
    void register_EmailExists_ThrowsException() {
        when(userRepository.existsByEmail("test@test.com")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> userService.register(testUser));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_UsernameExists_ThrowsException() {
        when(userRepository.existsByEmail("test@test.com")).thenReturn(false);
        when(userRepository.existsByUserName("testuser")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> userService.register(testUser));
        verify(userRepository, never()).save(any());
    }

    @Test
    void findByEmail_Success() {
        when(userRepository.findByEmail("test@test.com"))
                .thenReturn(Optional.of(testUser));

        User result = userService.findByEmail("test@test.com");

        assertEquals("testuser", result.getUserName());
        verify(userRepository).findByEmail("test@test.com");
    }

    @Test
    void findByEmail_NotFound_ThrowsException() {
        when(userRepository.findByEmail("notexist@test.com"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> userService.findByEmail("notexist@test.com"));
    }

    @Test
    void findById_Success() {
        when(userRepository.findById(1)).thenReturn(Optional.of(testUser));

        User result = userService.findById(1);

        assertEquals("testuser", result.getUserName());
        verify(userRepository).findById(1);
    }

    @Test
    void findById_NotFound_ThrowsException() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> userService.findById(99));
    }

    @Test
    void findOrCreateOAuth2User_ExistingUser_Success() {
        when(userRepository.findByEmail("test@test.com"))
                .thenReturn(Optional.of(testUser));

        User result = userService.findOrCreateOAuth2User(
                "test@test.com", "testuser", "/img/avatar.png");

        assertEquals("testuser", result.getUserName());
        verify(userRepository, never()).save(any());
    }

    @Test
    void findOrCreateOAuth2User_NewUser_Success() {
        when(userRepository.findByEmail("new@test.com"))
                .thenReturn(Optional.empty());
        when(userRepository.save(any())).thenReturn(testUser);

        User result = userService.findOrCreateOAuth2User(
                "new@test.com", "newuser", "/img/avatar.png");

        assertNotNull(result);
        verify(userRepository).save(any());
    }
}