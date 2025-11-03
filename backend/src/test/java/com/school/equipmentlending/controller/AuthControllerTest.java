package com.school.equipmentlending.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.equipmentlending.dto.LoginRequest;
import com.school.equipmentlending.dto.LoginResponse;
import com.school.equipmentlending.dto.SignupRequest;
import com.school.equipmentlending.exception.GlobalExceptionHandler;
import com.school.equipmentlending.model.Role;
import com.school.equipmentlending.model.User;
import com.school.equipmentlending.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks private AuthController authController;
    @Mock private UserService userService;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void login_success_returnsToken() throws Exception {
        LoginResponse resp = new LoginResponse("token", 1L, "alice", "a@example.com", "A", "Lice", Role.STUDENT);
        when(userService.authenticateUser(any(LoginRequest.class))).thenReturn(resp);

        LoginRequest req = new LoginRequest("alice", "pw");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token"))
                .andExpect(jsonPath("$.username").value("alice"));
    }

    @Test
    void login_badCredentials_returns401() throws Exception {
        when(userService.authenticateUser(any(LoginRequest.class))).thenThrow(new BadCredentialsException("bad"));

        LoginRequest req = new LoginRequest("alice", "bad");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void signup_success_returns200() throws Exception {
        when(userService.registerUser(any(SignupRequest.class))).thenReturn(new User());

        SignupRequest req = new SignupRequest("bob", "b@example.com", "secretpw", "B", "Ob", Role.STUDENT);
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }
}
