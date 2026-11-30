package com.example.taskmanager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserController userController;

    @Test
    void duplicateUsernameGives409AndNothingIsSaved() {
        when(userRepository.existsByUsername("alice")).thenReturn(true);
        User newUser = new User("alice");
        newUser.setPassword("test123");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> userController.createUser(newUser));

        assertEquals(409, ex.getStatusCode().value());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registeringStoresHashedPasswordNotPlainOne() {
        when(userRepository.existsByUsername("carol")).thenReturn(false);
        when(passwordEncoder.encode("test123")).thenReturn("hashed-value");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        User newUser = new User("carol");
        newUser.setPassword("test123");

        User saved = userController.createUser(newUser);

        assertEquals("hashed-value", saved.getPassword());
    }
}