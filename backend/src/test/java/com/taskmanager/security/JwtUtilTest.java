package com.taskmanager.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        // 256-bit base64 secret
        ReflectionTestUtils.setField(jwtUtil, "secret",
                "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86400000L);

        userDetails = new User("alice@test.com", "encoded",
                List.of(new SimpleGrantedAuthority("ROLE_MEMBER")));
    }

    @Test
    @DisplayName("generateToken - returns non-null token")
    void generateToken_notNull() {
        String token = jwtUtil.generateToken(userDetails);
        assertThat(token).isNotNull().isNotBlank();
    }

    @Test
    @DisplayName("extractUsername - returns correct email")
    void extractUsername_correct() {
        String token = jwtUtil.generateToken(userDetails);
        assertThat(jwtUtil.extractUsername(token)).isEqualTo("alice@test.com");
    }

    @Test
    @DisplayName("isTokenValid - valid token returns true")
    void isTokenValid_valid() {
        String token = jwtUtil.generateToken(userDetails);
        assertThat(jwtUtil.isTokenValid(token, userDetails)).isTrue();
    }

    @Test
    @DisplayName("isTokenValid - wrong user returns false")
    void isTokenValid_wrongUser() {
        String token = jwtUtil.generateToken(userDetails);
        UserDetails other = new User("other@test.com", "pass",
                List.of(new SimpleGrantedAuthority("ROLE_MEMBER")));
        assertThat(jwtUtil.isTokenValid(token, other)).isFalse();
    }

    @Test
    @DisplayName("isTokenValid - expired token returns false")
    void isTokenValid_expired() {
        ReflectionTestUtils.setField(jwtUtil, "expiration", -1000L); // already expired
        String token = jwtUtil.generateToken(userDetails);
        assertThat(jwtUtil.isTokenValid(token, userDetails)).isFalse();
    }

    @Test
    @DisplayName("generateToken - two tokens for same user are different (timestamp)")
    void generateToken_uniquePerCall() throws InterruptedException {
        String t1 = jwtUtil.generateToken(userDetails);
        Thread.sleep(10);
        String t2 = jwtUtil.generateToken(userDetails);
        assertThat(t1).isNotEqualTo(t2);
    }
}
