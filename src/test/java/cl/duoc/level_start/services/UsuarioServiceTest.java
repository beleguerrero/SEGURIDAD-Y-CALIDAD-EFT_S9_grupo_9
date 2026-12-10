package cl.duoc.level_start.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import cl.duoc.level_start.dto.LoginRequestDTO;
import cl.duoc.level_start.dto.LoginResponseDTO;
import cl.duoc.level_start.dto.UsuarioRequestDTO;
import cl.duoc.level_start.entity.TipoUsuarioEntity;
import cl.duoc.level_start.entity.UsuarioEntity;
import cl.duoc.level_start.jwt.JwtUtil;
import cl.duoc.level_start.repository.TipoUsuarioRepository;
import cl.duoc.level_start.repository.UsuarioRepository;
import cl.duoc.level_start.service.UsuarioService;

@ExtendWith (MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private TipoUsuarioRepository tipoUsuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UsuarioService usuarioService;

    private TipoUsuarioEntity tipoUsuario;
    private UsuarioRequestDTO request;

    @BeforeEach
    void setUp() {
        
        tipoUsuario = new TipoUsuarioEntity();
        tipoUsuario.setId(2L);

        request = UsuarioRequestDTO.builder()
        .usuario("mi_usuario")
        .password("pass123")
        .confirmPassword("pass123")
        .nombre("Nombre Prueba")
        .correo("correo@correo.cl")
        .build();
    }

    @Test 
    void testDoUsuarioExitoso() {
        when(usuarioRepository.existsByUsuario("mi_usuario")).thenReturn(false);
        when(usuarioRepository.existsByCorreo("correo@correo.cl")).thenReturn(false);
        when(tipoUsuarioRepository.findByNombre("USER")).thenReturn(Optional.of(tipoUsuario));
        when(passwordEncoder.encode("pass123")).thenReturn("passwordEncriptada");

        usuarioService.doUsuario(request);

        ArgumentCaptor<UsuarioEntity> captor = ArgumentCaptor.forClass(UsuarioEntity.class);

        verify(usuarioRepository).save(captor.capture());
        UsuarioEntity guardado = captor.getValue();

        assertEquals("mi_usuario", guardado.getUsuario());
        assertEquals("passwordEncriptada", guardado.getPassword());
        assertEquals("Nombre Prueba", guardado.getNombre());
        assertEquals("correo@correo.cl", guardado.getCorreo());
        assertEquals(guardado.getFecha(), guardado.getFecha());
        assertEquals(tipoUsuario, guardado.getTipoUsuario());
        assertEquals(1, guardado.getActivo());
    }

    @Test
    void testDoUsuarioNombreUsuarioVacio() {
        request.setUsuario("");

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.doUsuario(request)
        );

        assertTrue(exception.getMessage().contains("Nombre de usuario no puede estar vacío"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void testDoUsuarioUsuarioRegistrado() {
        when(usuarioRepository.existsByUsuario("mi_usuario")).thenReturn(true);
        when(usuarioRepository.existsByCorreo("correo@correo.cl")).thenReturn(false);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.doUsuario(request)
        );

        assertTrue(exception.getMessage().contains("El usuario ya está registrado"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void testDoUsuarioPasswordVacia() {
        request.setPassword("");
        request.setConfirmPassword("");

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.doUsuario(request)
        );

        assertTrue(exception.getMessage().contains("Contraseña no puede estar vacía"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void testDoUsuarioNombreVacio() {
        request.setNombre("");

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.doUsuario(request)
        );

        assertTrue(exception.getMessage().contains("Nombre no puede estar vacío"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void testDoUsuarioCorreoVacio() {
        request.setCorreo("");

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.doUsuario(request)
        );

        assertTrue(exception.getMessage().contains("Correo no puede estar vacío"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void testDoUsuarioCorreoRegistrado() {
        when(usuarioRepository.existsByUsuario("mi_usuario")).thenReturn(false);
        when(usuarioRepository.existsByCorreo("correo@correo.cl")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.doUsuario(request)
        );

        assertTrue(exception.getMessage().contains("El correo ya está registrado"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void testDoUsuarioPasswordNoCoincide() {
        request.setConfirmPassword("otra_password");

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> usuarioService.doUsuario(request)
        );

        assertTrue(exception.getMessage().contains("Las contraseñas no coinciden"));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void testDoUsuarioTipoUSERNoEncontrado() {
        when(usuarioRepository.existsByUsuario("mi_usuario")).thenReturn(false);
        when(usuarioRepository.existsByCorreo("correo@correo.cl")).thenReturn(false);
        when(tipoUsuarioRepository.findByNombre("USER")).thenReturn(Optional.empty());

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> usuarioService.doUsuario(request)
        );

        assertEquals("Tipo de usuario USER no encontrado", exception.getMessage());
        verify(usuarioRepository, never()).save(any());
    }



    @Test
    void testLoginExitoso() {
        LoginRequestDTO loginRequest = new LoginRequestDTO();
        loginRequest.setUsuario("mi_usuario");
        loginRequest.setPassword("pass123");

        Authentication authentication = mock(Authentication.class);
        UserDetails userDetails = mock(UserDetails.class);

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(1L);
        usuario.setUsuario("mi_usuario");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("mi_usuario");
        
        doReturn(Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))).when(userDetails).getAuthorities();

        when(usuarioRepository.findByUsuario("mi_usuario")).thenReturn(Optional.of(usuario));
        when(jwtUtil.generateToken(1L, "mi_usuario", "ROLE_USER")).thenReturn("token-generado");

        LoginResponseDTO response = usuarioService.login(loginRequest);

        assertNotNull(response);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil).generateToken(1L, "mi_usuario", "ROLE_USER");
    }

    @Test
    void testLoginUsuarioNoEncontrado() {
        LoginRequestDTO loginRequest = new LoginRequestDTO();
        loginRequest.setUsuario("mi_usuario");
        loginRequest.setPassword("pass123");

        Authentication authentication = mock(Authentication.class);
        UserDetails userDetails = mock(UserDetails.class);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(userDetails.getUsername()).thenReturn("mi_usuario");
        when(usuarioRepository.findByUsuario("mi_usuario")).thenReturn(Optional.empty());

        assertThrows(
            UsernameNotFoundException.class,
            () -> usuarioService.login(loginRequest)
        );

        verify(jwtUtil, never()).generateToken(any(), any(), any());
    }
    
}