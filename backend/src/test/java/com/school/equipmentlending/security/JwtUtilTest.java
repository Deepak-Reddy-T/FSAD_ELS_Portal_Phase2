package com.school.equipmentlending.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setup() throws Exception {
        jwtUtil = new JwtUtil();
        setField(jwtUtil, "secret", "0123456789012345678901234567890123456789012345678901234567890123");
        setField(jwtUtil, "expiration", 3600000L); // 1 hour
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void generateAndValidateToken_roundtrip() {
        UserDetails user = User.withUsername("alice").password("p").roles("STUDENT").build();
        String token = jwtUtil.generateToken(user);
        assertNotNull(token);

        String username = jwtUtil.extractUsername(token);
        assertEquals("alice", username);
        assertTrue(jwtUtil.validateToken(token, user));
    }
}
