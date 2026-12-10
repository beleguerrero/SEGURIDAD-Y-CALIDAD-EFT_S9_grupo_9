package cl.duoc.level_start.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import cl.duoc.level_start.entity.TipoUsuarioEntity;
import cl.duoc.level_start.entity.UsuarioEntity;
import cl.duoc.level_start.repository.UsuarioRepository;
import cl.duoc.level_start.service.CustomUserDetailsService;

@ExtendWith (MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;


    @Test
    void loadUserByUsername_UsuarioExistente_RetornaUserDetails() {
        TipoUsuarioEntity tipoUsuario = new TipoUsuarioEntity();
        tipoUsuario.setNombre("ADMIN");
        tipoUsuario.setActivo(1);

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setUsuario("admin");
        usuario.setPassword("123456");
        usuario.setTipoUsuario(tipoUsuario);
        usuario.setActivo(1);

        when(usuarioRepository.findByUsuario("admin")).thenReturn(Optional.of(usuario));

        UserDetails resultado = customUserDetailsService.loadUserByUsername("admin");

        assertNotNull(resultado);
        assertEquals("admin", resultado.getUsername());
        assertEquals("123456", resultado.getPassword());
        assertTrue(resultado.isEnabled());
        assertTrue(resultado.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));

        verify(usuarioRepository).findByUsuario("admin");
    }

    @Test
    void loadUserByUsername_UsuarioInexistente_LanzaExcepcion() {
        when(usuarioRepository.findByUsuario("desconocido")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
            UsernameNotFoundException.class,
            () -> customUserDetailsService.loadUserByUsername("desconocido")
        );

        assertEquals("Usuario no encontrado", exception.getMessage());
        verify(usuarioRepository).findByUsuario("desconocido");
    }
}
