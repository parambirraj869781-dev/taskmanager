package com.example.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    void noTokenGives401() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Login required"));
    }

    @Test
    void fakeTokenGives401() throws Exception {
        mockMvc.perform(get("/tasks").header("Authorization", "Bearer not.a.real.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerThenLoginGivesToken() throws Exception {
        String body = "{\"username\":\"carol\",\"password\":\"test123\"}";

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());

        mockMvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void userCannotSeeSomeoneElsesTask() throws Exception {
        User alice = new User("alice");
        alice.setPassword("x");
        userRepository.save(alice);
        User bob = new User("bob");
        bob.setPassword("x");
        userRepository.save(bob);

        Task task = new Task(null, "Alice private task", false);
        task.setUser(alice);
        task = taskRepository.save(task);

        String aliceToken = jwtService.generateToken("alice");
        String bobToken = jwtService.generateToken("bob");

        mockMvc.perform(get("/tasks/" + task.getId()).header("Authorization", "Bearer " + aliceToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/tasks/" + task.getId()).header("Authorization", "Bearer " + bobToken))
                .andExpect(status().isNotFound());
    }
}