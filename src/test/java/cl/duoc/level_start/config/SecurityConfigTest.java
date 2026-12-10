package cl.duoc.level_start.config;


import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.level_start.jwt.JwtFilter;

@WebMvcTest(controllers = SecurityConfigTest.TestController.class)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private FilterChainProxy springSecurityFilterChain;

    @MockitoBean
    private JwtFilter jwtFilter;

    @RestController
    static class TestController {
        @GetMapping("/prueba")
        public String prueba() {
            return "OK";
        }
    }

    
    @Test
    void apFilterChain_SeAplicaALasRutasApi() {

        List<SecurityFilterChain> cadenas =
            springSecurityFilterChain.getFilterChains();

        MockHttpServletRequest request =
            new MockHttpServletRequest("POST", "/api/auth/login");

        assertTrue(cadenas.get(0).matches(request));
    }

    @Test
    void webFilterChain_SeAplicaALasRutasWeb() {

        List<SecurityFilterChain> cadenas =
            springSecurityFilterChain.getFilterChains();

        MockHttpServletRequest request =
            new MockHttpServletRequest("GET", "/login");

        assertTrue(cadenas.get(1).matches(request));
    }
    
}
