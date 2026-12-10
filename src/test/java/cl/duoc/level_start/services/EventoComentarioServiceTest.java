package cl.duoc.level_start.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duoc.level_start.dto.EventoComentarioRequestDTO;
import cl.duoc.level_start.entity.EventoComentarioEntity;
import cl.duoc.level_start.entity.EventoEntity;
import cl.duoc.level_start.entity.UsuarioEntity;
import cl.duoc.level_start.repository.EventoComentarioRepository;
import cl.duoc.level_start.repository.EventoRepository;
import cl.duoc.level_start.repository.UsuarioRepository;
import cl.duoc.level_start.service.EventoComentarioService;

@ExtendWith(MockitoExtension.class)
class EventoComentarioServiceTest {
    
    @Mock
    private EventoComentarioRepository eventoComentarioRepository;

    @Mock
    private EventoRepository eventoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private EventoComentarioService eventoComentarioService;

    private EventoEntity evento;
    private UsuarioEntity usuario;
    private EventoComentarioRequestDTO request;


    @BeforeEach
    void setUp() {
        evento = new EventoEntity();
        evento.setId(1L);

        usuario = new UsuarioEntity();
        usuario.setId(2L);

        request = EventoComentarioRequestDTO.builder()
        .comentario("Comentario de prueba")
        .valoracion(5)
        .build();
    }

    @Test 
    void testDoComentarioExitoso() {
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(usuarioRepository.findByUsuario("admin")).thenReturn(Optional.of(usuario));
        when(eventoComentarioRepository.existsByEventoIdAndUsuarioId(1L, 2L)).thenReturn(false);

        eventoComentarioService.doComentario(1L, "admin", request);

        ArgumentCaptor<EventoComentarioEntity> captor = ArgumentCaptor.forClass(EventoComentarioEntity.class);

        verify(eventoComentarioRepository).save(captor.capture());
        EventoComentarioEntity guardado = captor.getValue();

        assertEquals(evento, guardado.getEvento());
        assertEquals(usuario, guardado.getUsuario());
        assertEquals("Comentario de prueba", guardado.getComentario());
        assertEquals(5, guardado.getValoracion());
    }
}
