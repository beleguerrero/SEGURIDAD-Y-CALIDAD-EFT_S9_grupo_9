package cl.duoc.level_start.jwt;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtUtilTest {
    private JwtUtil jwtUtil;

    private final Long userId = 1L;
    private final String username = "admin";
    private final String role = "ADMIN";

    @BeforeEach 
    void setUp() {
        jwtUtil = new JwtUtil();

        String secret = Base64.getEncoder().encodeToString("abcdefghijklmnopqrstuvwxyz123456".getBytes(StandardCharsets.UTF_8));

        ReflectionTestUtils.setField(jwtUtil, "secret", secret);
        ReflectionTestUtils.setField(jwtUtil, "expiration", 3600000L);
        ReflectionTestUtils.setField(jwtUtil, "issuer", "miIssuer");
        ReflectionTestUtils.setField(jwtUtil, "audience", "mi");
    }

    @Test 
    void testGenerateToken() {
        String token = jwtUtil.generateToken(userId, username, role);
        
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void testExtractUsername() {
        String token = jwtUtil.generateToken(userId, username, role);

        assertEquals(username, jwtUtil.extractUsername(token));
    }

    @Test
    void testExtractUserId() {
        String token = jwtUtil.generateToken(userId, username, role);

        assertEquals(userId, jwtUtil.extractUserId(token));
    }

    @Test
    void testExtractRole() {
        String token = jwtUtil.generateToken(userId, username, role);

        assertEquals(role, jwtUtil.extractRole(token));
    }

    @Test
    void testIsValid_TokenValido() {
        String token = jwtUtil.generateToken(userId, username, role);

        assertTrue(jwtUtil.isValid(token, username));
    }

    @Test
    void testIsValid_UsuarioIncorrecto() {
        String token = jwtUtil.generateToken(userId, username, role);

        assertFalse(jwtUtil.isValid(token, "otroUsuario"));
    }

    @Test
    void testIsValid_TokenInvalido() {
        assertFalse(jwtUtil.isValid("token-invalido", username));
    }

    @Test
    void testIsValid_TokenExpirado() {
        ReflectionTestUtils.setField(jwtUtil, "expiration", -1000L);

        String token = jwtUtil.generateToken(userId, username, role);

        assertFalse(jwtUtil.isValid(token, username));
    }
}
