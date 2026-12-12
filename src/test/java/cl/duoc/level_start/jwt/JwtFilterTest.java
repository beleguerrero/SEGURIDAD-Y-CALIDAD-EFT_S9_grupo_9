package cl.duoc.level_start.jwt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import cl.duoc.level_start.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;

@ExtendWith(MockitoExtension.class)
class JwtFilterTest {

    @Mock 
    private JwtUtil jwtUtil;

    @Mock
    private FilterChain filterChain;

    @Mock 
    private CustomUserDetailsService customUserDetailsService;

    @InjectMocks 
    private JwtFilter jwtFilter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    // private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();

        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = mock(FilterChain.class);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }


    @Test 
    void testTokenInvalido() throws ServletException, IOException {
        request.addHeader("Authorization", "Bearer TokenInvalido");

        when(jwtUtil.extractUsername("TokenInvalido")).thenThrow(new RuntimeException("Token inválido"));

        jwtFilter.doFilter(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }


    @Test
    void testTokenPorCookieValido_AutenticaUsuario() throws ServletException, IOException {
        String token = "token-valido";

        request.setCookies(new Cookie("jwt", token));

        UserDetails userDetails = User.withUsername("usuario").password("password").roles("USER").build();

        when(jwtUtil.extractUsername(token)).thenReturn("usuario");
        when(customUserDetailsService.loadUserByUsername("usuario")).thenReturn(userDetails);
        when(jwtUtil.isValid(token, "usuario")).thenReturn(true);

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("usuario", SecurityContextHolder.getContext().getAuthentication().getName());

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testCookieNombreDistintoJwt_NoAutentica() throws ServletException, IOException {
        request.setCookies(new Cookie("otra", "token"));

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtUtil, customUserDetailsService);
    }

    @Test
    void testUsernameNulo_NoAutentica() throws ServletException, IOException {
        request.addHeader("Authorization", "Bearer token");

        when(jwtUtil.extractUsername("token")).thenReturn(null);

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(customUserDetailsService);
    }

    @Test
    void testUsuarioYaAutenticado_NoVuelveAAutenticar() throws ServletException, IOException {
        request.addHeader("Authorization", "Bearer token");

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("usuario", null)
        );

        when(jwtUtil.extractUsername("token")).thenReturn("usuario");

        jwtFilter.doFilterInternal(request, response, filterChain);

        verifyNoInteractions(customUserDetailsService);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testTokenNoValido_NoAutentica() throws ServletException, IOException {
        request.addHeader("Authorization", "Bearer token");

        UserDetails userDetails = User.withUsername("usuario")
            .password("password")
            .roles("USER")
            .build();

        when(jwtUtil.extractUsername("token")).thenReturn("usuario");
        when(customUserDetailsService.loadUserByUsername("usuario")).thenReturn(userDetails);
        when(jwtUtil.isValid("token", "usuario")).thenReturn(false);

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
    
}
