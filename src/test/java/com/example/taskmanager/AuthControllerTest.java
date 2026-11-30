package com.example.taskmanager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthController authController;

    private LoginRequest loginRequest(String username, String password) {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);
        return request;
    }

    @Test
    void unknownUsernameGives401() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authController.login(loginRequest("ghost", "test123")));

        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void wrongPasswordGives401() {
        User alice = new User("alice");
        alice.setPassword("stored-hash");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice));
        when(passwordEncoder.matches("wrong", "stored-hash")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> authController.login(loginRequest("alice", "wrong")));

        assertEquals(401, ex.getStatusCode().value());
    }

    @Test
    void correctPasswordGivesToken() {
        User alice = new User("alice");
        alice.setPassword("stored-hash");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice));
        when(passwordEncoder.matches("test123", "stored-hash")).thenReturn(true);
        when(jwtService.generateToken("alice")).thenReturn("fake-token");

        Map<String, String> result = authController.login(loginRequest("alice", "test123"));

        assertEquals("fake-token", result.get("token"));
    }
}