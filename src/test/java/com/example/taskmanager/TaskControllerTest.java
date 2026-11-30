package com.example.taskmanager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskController taskController;

    private final Principal alice = () -> "alice";
    private final Principal bob = () -> "bob";

    @Test
    void ownTaskIsReturned() {
        Task task = new Task(8L, "Alice first task", false);
        when(taskRepository.findByIdAndUserUsername(8L, "alice")).thenReturn(Optional.of(task));

        Task result = taskController.getTask(8L, alice);

        assertEquals("Alice first task", result.getTitle());
    }

    @Test
    void someoneElsesTaskGives404() {
        when(taskRepository.findByIdAndUserUsername(8L, "bob")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> taskController.getTask(8L, bob));

        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void createTaskTakesUserFromTokenAndIgnoresSentId() {
        User me = new User("alice");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(me));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));
        Task sneaky = new Task(99L, "hacked id", false);

        Task result = taskController.createTask(sneaky, alice);

        assertNull(result.getId());
        assertEquals("alice", result.getUser().getUsername());
    }

    @Test
    void deletingSomeoneElsesTaskGives404AndDeletesNothing() {
        when(taskRepository.findByIdAndUserUsername(8L, "bob")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> taskController.deleteTask(8L, bob));

        assertEquals(404, ex.getStatusCode().value());
        verify(taskRepository, never()).delete(any(Task.class));
    }
}