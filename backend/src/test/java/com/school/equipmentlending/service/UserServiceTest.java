package com.school.equipmentlending.service;

import com.school.equipmentlending.dto.LoginRequest;
import com.school.equipmentlending.dto.LoginResponse;
import com.school.equipmentlending.dto.SignupRequest;
import com.school.equipmentlending.model.Role;
import com.school.equipmentlending.model.User;
import com.school.equipmentlending.repository.UserRepository;
import com.school.equipmentlending.security.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtUtil jwtUtil;

    @InjectMocks private UserService userService;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticateUser_success() {
        LoginRequest req = new LoginRequest("alice", "pw");

        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername("alice").password("enc").roles("STUDENT").build();
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(auth);

        when(jwtUtil.generateToken(any(UserDetails.class))).thenReturn("jwt-token");
        User domainUser = new User("alice", "a@example.com", "enc", "A", "Lice", Role.STUDENT);
        domainUser.setId(10L);
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(domainUser));

        LoginResponse res = userService.authenticateUser(req);

        assertEquals("jwt-token", res.getToken());
        assertEquals(10L, res.getId());
        assertEquals("alice", res.getUsername());
        assertEquals("a@example.com", res.getEmail());
        assertEquals(Role.STUDENT, res.getRole());

        SecurityContext context = SecurityContextHolder.getContext();
        assertNotNull(context.getAuthentication());
        assertEquals("alice", context.getAuthentication().getName());
    }

    @Test
    void registerUser_success_encodesAndSaves() {
        SignupRequest req = new SignupRequest("bob", "b@example.com", "pw", "B", "Ob", Role.STUDENT);
        when(userRepository.existsByUsername("bob")).thenReturn(false);
        when(userRepository.existsByEmail("b@example.com")).thenReturn(false);
        when(passwordEncoder.encode("pw")).thenReturn("encpw");

        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.registerUser(req);
        assertEquals("bob", saved.getUsername());
        assertEquals("encpw", saved.getPassword());
        assertEquals(Role.STUDENT, saved.getRole());
    }

    @Test
    void registerUser_duplicateUsername_throws() {
        SignupRequest req = new SignupRequest("bob", "b@example.com", "pw", "B", "Ob", Role.STUDENT);
        when(userRepository.existsByUsername("bob")).thenReturn(true);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.registerUser(req));
        assertTrue(ex.getMessage().toLowerCase().contains("username"));
    }
}
