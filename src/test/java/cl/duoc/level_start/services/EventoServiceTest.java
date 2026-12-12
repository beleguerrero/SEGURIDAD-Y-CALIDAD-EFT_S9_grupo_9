package cl.duoc.level_start.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import cl.duoc.level_start.dto.EventoMultimediaRequestDTO;
import cl.duoc.level_start.entity.EventoEntity;
import cl.duoc.level_start.entity.EventoMultimediaEntity;
import cl.duoc.level_start.entity.UsuarioEntity;
import cl.duoc.level_start.repository.EventoMultimediaRepository;
import cl.duoc.level_start.repository.EventoRepository;
import cl.duoc.level_start.repository.UsuarioRepository;
import cl.duoc.level_start.service.EventoService;

import java.nio.file.*;


@ExtendWith(MockitoExtension.class)
class EventoServiceTest {
    
    @Mock
    private EventoRepository eventoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock 
    private EventoMultimediaRepository eventoMultimediaRepository;

    @InjectMocks 
    private EventoService eventoService;
    
    private static final Long EVENTO_ID_PRUEBA = 999999L;

    private final Path directorioPruebas = Paths.get("uploads", "eventos", EVENTO_ID_PRUEBA.toString());

    @Value("${app.uploads-dir:uploads}")
    private String uploadsDir;

    @AfterEach
    void limpiarArchivosDePrueba() throws IOException {
        if (Files.exists(directorioPruebas)) {
            try (Stream<Path> archivos = Files.walk(directorioPruebas)) {
                for (Path archivo : archivos.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(archivo);
                }
            }
        }
    }


    @Test
    void testGetEventosPublicos() {
        List<EventoEntity> eventos = List.of(new EventoEntity());
        when(eventoRepository.findByActivoAndPrivado(1, 0)).thenReturn(eventos);

        List<EventoEntity> resultado = eventoService.getEventosPublicos();
        assertEquals(eventos, resultado);
        verify(eventoRepository).findByActivoAndPrivado(1, 0);
    }

    @Test
    void testGetEventosPrivados() {
        List<EventoEntity> eventos = List.of(new EventoEntity());
        when(eventoRepository.findByActivoAndPrivado(1, 1)).thenReturn(eventos);

        List<EventoEntity> resultado = eventoService.getEventosPrivados();
        assertEquals(eventos, resultado);
        verify(eventoRepository).findByActivoAndPrivado(1, 1);
    }

    @Test
    void testGetEventoByIdEncontrado() {
        Long id = 1L;
        EventoEntity evento = new EventoEntity();
        when(eventoRepository.findById(id)).thenReturn(Optional.of(evento));

        EventoEntity resultado = eventoService.getEventoById(id);
        assertNotNull(resultado);
        assertEquals(evento, resultado);
    }

    @Test
    void testGetEventoByIdNoEncontrado() {
        Long id = 1L;
        when(eventoRepository.findById(id)).thenReturn(Optional.empty());

        EventoEntity resultado = eventoService.getEventoById(id);
        assertNull(resultado);
    }

    @Test
    void testGetEventoMultimedia() {
        Long eventoId = 1L;
        List<EventoMultimediaEntity> multimedia = List.of(new EventoMultimediaEntity());

        when(eventoMultimediaRepository.findByEventoIdOrderByFechaDesc(eventoId)).thenReturn(multimedia);
        List<EventoMultimediaEntity> resultado = eventoService.getEventoMultimedia(eventoId);
        assertEquals(multimedia, resultado);
    }



    @Test
    void testDoMultimediaSinArchivosLanzaExcepcion() {
        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();
        request.setArchivos(List.of());
        assertThrows(IllegalStateException.class,() -> eventoService.doMultimedia(1L, "usuario", request));
        verifyNoMoreInteractions(eventoRepository, usuarioRepository, eventoMultimediaRepository);
    }


    @Test
    void testDoMultimediaArchivosValidosGuardaImagenYVideo() throws Exception {
        EventoEntity evento = new EventoEntity();
        UsuarioEntity usuario = new UsuarioEntity();

        when(eventoRepository.findById(EVENTO_ID_PRUEBA)).thenReturn(Optional.of(evento));
        when(usuarioRepository.findByUsuario("usuario")).thenReturn(Optional.of(usuario));

        MockMultipartFile imagen = new MockMultipartFile(
            "archivos",
            "imagen.jpg",
            "image/jpeg",
            "contenido imagen".getBytes()
        );

        MockMultipartFile video = new MockMultipartFile(
            "archivos",
            "video.mp4",
            "video/mp4",
            "contenido video".getBytes()
        );

        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();

        request.setArchivos(List.of(imagen, video));
        eventoService.doMultimedia(EVENTO_ID_PRUEBA, "usuario", request);

        ArgumentCaptor<EventoMultimediaEntity> captor = ArgumentCaptor.forClass(EventoMultimediaEntity.class);

        verify(eventoMultimediaRepository, times(2)).save(captor.capture());

        List<EventoMultimediaEntity> guardados = captor.getAllValues();

        assertEquals(2, guardados.size());
        assertEquals("IMAGEN", guardados.get(0).getTipo());
        assertEquals("VIDEO", guardados.get(1).getTipo());

        for (EventoMultimediaEntity multimedia : guardados) {
            assertEquals(evento, multimedia.getEvento());
            assertEquals(usuario, multimedia.getUsuario());

            Path ruta = Path.of(multimedia.getRuta());

            assertTrue(Files.exists(ruta));
            assertTrue(Files.size(ruta) > 0);
            assertTrue(multimedia.getRuta().contains("/"));
        }
    }


    @Test
    void testDoMultimediaArchivosNulosLanzaExcepcion() {
        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();
        request.setArchivos(null);
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> eventoService.doMultimedia(1L, "usuario", request)
        );

        assertEquals(
            "Debes seleccionar al menos un archivo.",
            exception.getMessage()
        );
        verifyNoInteractions(
            eventoRepository,
            usuarioRepository,
            eventoMultimediaRepository
        );
    }

    @Test
    void testDoMultimedia_ArchivoVacio_LanzaExcepcion() {
        MockMultipartFile archivo = new MockMultipartFile(
            "archivos",
            "imagen.jpg",
            "image/jpeg",
            new byte[0]
        );

        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();
        request.setArchivos(List.of(archivo));

        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> eventoService.doMultimedia(1L, "usuario", request)
        );

        assertEquals(
            "Uno de los archivos seleccionados está vacío.",
            exception.getMessage()
        );
        verifyNoInteractions(
            eventoRepository,
            usuarioRepository,
            eventoMultimediaRepository
        );
    }

    @Test
    void doMultimedia_EventoNoEncontrado_LanzaExcepcion() {
        Long id = 987654L;
        MockMultipartFile archivo = new MockMultipartFile(
            "archivos",
            "imagen.jpg",
            "image/jpeg",
            "contenido".getBytes()
        );

        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();
        request.setArchivos(List.of(archivo));
        when(eventoRepository.findById(id)).thenReturn(Optional.empty());
        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> eventoService.doMultimedia(id, "usuario", request)
        );

        assertEquals("Evento no encontrado", exception.getMessage());
        verify(usuarioRepository, never()).findByUsuario(any());
        verifyNoInteractions(eventoMultimediaRepository);
    }

    @Test
    void doMultimedia_UsuarioNoEncontrado_LanzaExcepcion() {
        Long id = 987655L;
        EventoEntity evento = new EventoEntity();
        MockMultipartFile archivo = new MockMultipartFile(
            "archivos",
            "imagen.jpg",
            "image/jpeg",
            "contenido".getBytes()
        );

        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();
        request.setArchivos(List.of(archivo));

        when(eventoRepository.findById(id)).thenReturn(Optional.of(evento));
        when(usuarioRepository.findByUsuario("usuario")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> eventoService.doMultimedia(id, "usuario", request)
        );
        assertEquals("Usuario no encontrado", exception.getMessage());
        verifyNoInteractions(eventoMultimediaRepository);
    }

    @Test
    void doMultimedia_archivoSinExtension_lanzaExcepcion() {
        EventoEntity evento = new EventoEntity();
        UsuarioEntity usuario = new UsuarioEntity();

        MockMultipartFile archivo = new MockMultipartFile(
            "archivos",
            "archivo",
            "image/jpeg",
            "contenido".getBytes()
        );

        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();
        request.setArchivos(List.of(archivo));

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(usuarioRepository.findByUsuario("usuario")).thenReturn(Optional.of(usuario));

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> eventoService.doMultimedia(1L, "usuario", request)
        );

        assertEquals("El archivo no tiene una extensión válida.", exception.getMessage());
        verify(eventoMultimediaRepository, never()).save(any());
    }

    @Test
    void doMultimedia_archivoFormatoNoPermitido_lanzaExcepcion() {
        EventoEntity evento = new EventoEntity();
        UsuarioEntity usuario = new UsuarioEntity();

        MockMultipartFile archivo = new MockMultipartFile(
            "archivos",
            "archivo.exe",
            "application/octet-stream",
            "contenido".getBytes()
        );

        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();
        request.setArchivos(List.of(archivo));

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(usuarioRepository.findByUsuario("usuario")).thenReturn(Optional.of(usuario));

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> eventoService.doMultimedia(1L, "usuario", request)
        );

        assertEquals("Formato de archivo no permitido.", exception.getMessage());
        verify(eventoMultimediaRepository, never()).save(any());
    }


}


