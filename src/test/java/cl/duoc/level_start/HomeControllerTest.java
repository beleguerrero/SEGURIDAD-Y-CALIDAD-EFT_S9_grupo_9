package cl.duoc.level_start;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import cl.duoc.level_start.dto.EventoComentarioRequestDTO;
import cl.duoc.level_start.dto.EventoMultimediaRequestDTO;
import cl.duoc.level_start.dto.UsuarioRequestDTO;
import cl.duoc.level_start.entity.EventoEntity;
import cl.duoc.level_start.service.EventoComentarioService;
import cl.duoc.level_start.service.EventoService;
import cl.duoc.level_start.service.UsuarioService;

@ExtendWith (MockitoExtension.class)
class HomeControllerTest {

    @Mock
    private EventoService eventoService;

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private EventoComentarioService eventoComentarioService;

    @InjectMocks 
    private HomeController homeController;

    private Model model;

    @BeforeEach 
    void setUp() {
        model = new ExtendedModelMap();
    }



    @Test 
    void testGetHome() {
        when(eventoService.getEventosPublicos()).thenReturn(List.of());
        when(eventoService.getEventosPrivados()).thenReturn(List.of());

        String vista = homeController.root("Level Start", model);

        assertEquals("home", vista);
        assertEquals("Level Start", model.getAttribute("name"));
        assertNotNull(model.getAttribute("eventos"));
        assertNotNull(model.getAttribute("eventosPrivados"));

        verify(eventoService).getEventosPublicos();
        verify(eventoService).getEventosPrivados();
    }

    @Test
    void testGetLogin() {
        String resultado = homeController.login("Level Start", model);

        assertEquals("login", resultado);
        assertEquals("Level Start", model.getAttribute("name"));
    }

    @Test
    void testGetRegistro() {
        String resultado = homeController.registro("Level Start", model);

        assertEquals("registro", resultado);
        assertEquals("Level Start", model.getAttribute("name"));
    }
    
    @Test
    void testPostRegistroExitoso() {
        UsuarioRequestDTO request = new UsuarioRequestDTO();
        BindingResult result = new BeanPropertyBindingResult(request, "usuario");

        String vista = homeController.doUsuario(request, result, model);
        assertEquals("redirect:/login?registroExitoso", vista);
        verify(usuarioService).doUsuario(request);
    }

    @Test
    void testPostRegistroErroresValidacion() {
        UsuarioRequestDTO request = new UsuarioRequestDTO();
        BindingResult result = mock(BindingResult.class);
        
        when(result.hasErrors()).thenReturn(true);

        String resultado = homeController.doUsuario(request, result, model);
        assertEquals("registro", resultado);
        verify(usuarioService, never()).doUsuario(any());
    }

    @Test
    void testDoUsuarioConIllegalArgumentException() {
        UsuarioRequestDTO request = new UsuarioRequestDTO();
        BindingResult result = mock(BindingResult.class);
        
        when(result.hasErrors()).thenReturn(false);
        doThrow(new IllegalArgumentException("Usuario ya registrado")).when(usuarioService).doUsuario(request);

        String resultado = homeController.doUsuario(request, result, model);
        assertEquals("registro", resultado);
        assertEquals("Usuario ya registrado", model.getAttribute("error"));
    }


    
    @Test
    void testGetEventosPrivados() {
        when(eventoService.getEventosPrivados()).thenReturn(Collections.emptyList());
        String resultado = homeController.eventos_privados("Level Start", model);

        assertEquals("eventos_privados", resultado);
        assertEquals("Level Start", model.getAttribute("name"));
        assertNotNull(model.getAttribute("eventosPrivados"));

        verify(eventoService).getEventosPrivados();
    }

    
    @Test
    void testGetForbidden() {
        String resultado = homeController.forbidden("Level Start", model);

        assertEquals("403", resultado);
        assertEquals("Level Start", model.getAttribute("name"));
    }

    @Test
    void testGetDetalleEventoNoExiste() {
        Long id = 1L;
        when(eventoService.getEventoById(id)).thenReturn(null);

        String resultado = homeController.detalleEvento(id, model);
        assertEquals("redirect:/home", resultado);
        verify(eventoComentarioService, never()).getComentariosEvento(any());
    }

    @Test
    void testGetDetalleEventoExiste() {
        Long id = 1L;
        EventoEntity evento = mock(EventoEntity.class);

        when(eventoService.getEventoById(id)).thenReturn(evento);
        when(eventoComentarioService.getComentariosEvento(id)).thenReturn(Collections.emptyList());
        when(eventoService.getEventoMultimedia(id)).thenReturn(Collections.emptyList());

        String resultado = homeController.detalleEvento(id, model);
        assertEquals("single_evento", resultado);
        assertEquals(evento, model.getAttribute("evento"));
        assertNotNull(model.getAttribute("comentarios"));
        assertNotNull(model.getAttribute("multimedia"));
        assertNotNull(model.getAttribute("comentarioDTO"));
        assertNotNull(model.getAttribute("multimediaDTO"));
    }

    
    @Test
    void testPostComentarioConErroresValidacion() {
        Long id = 1L;
        EventoComentarioRequestDTO request = new EventoComentarioRequestDTO();
        BindingResult result = mock(BindingResult.class);
        FieldError fieldError = new FieldError("comentarioDTO", "comentario", "El comentario es obligatorio");

        when(result.hasErrors()).thenReturn(true);
        when(result.getFieldError()).thenReturn(fieldError);

        RedirectAttributes redirect = new RedirectAttributesModelMap();
        String resultado = homeController.doComentario(id, request, result, () -> "usuario", redirect);

        assertEquals("redirect:/eventos/1", resultado);
        assertEquals("El comentario es obligatorio", redirect.getFlashAttributes().get("error"));
        verify(eventoComentarioService, never()).doComentario(any(), any(), any());
    }

    @Test
    void testPostComentarioExitoso() {
        Long id = 1L;
        EventoComentarioRequestDTO request = new EventoComentarioRequestDTO();
        BindingResult result = mock(BindingResult.class);
        
        when(result.hasErrors()).thenReturn(false);

        RedirectAttributes redirect = new RedirectAttributesModelMap();
        String resultado = homeController.doComentario(id, request, result, () -> "usuario", redirect);

        assertEquals("redirect:/eventos/1", resultado);
        assertEquals("Reseña agregada correctamente!", redirect.getFlashAttributes().get("mensaje"));
        verify(eventoComentarioService).doComentario(id, "usuario", request);
    }

    @Test
    void testDoComentarioConIllegalStateException() {
        Long id = 1L;
        EventoComentarioRequestDTO request = new EventoComentarioRequestDTO();
        BindingResult result = mock(BindingResult.class);
        
        when(result.hasErrors()).thenReturn(false);

        doThrow(new IllegalStateException("Ya publicaste una reseña")).when(eventoComentarioService).doComentario(id, "usuario", request);

        RedirectAttributes redirect = new RedirectAttributesModelMap();
        String resultado = homeController.doComentario(id, request, result, () -> "usuario", redirect);

        assertEquals("redirect:/eventos/1", resultado);
        assertEquals("Ya publicaste una reseña", redirect.getFlashAttributes().get("error"));
    }

    @Test
    void testDoComentarioConRuntimeException() {
        Long id = 1L;
        EventoComentarioRequestDTO request = new EventoComentarioRequestDTO();
        BindingResult result = mock(BindingResult.class);
        
        when(result.hasErrors()).thenReturn(false);
        doThrow(new RuntimeException("Error")).when(eventoComentarioService).doComentario(id, "usuario", request);

        RedirectAttributes redirect = new RedirectAttributesModelMap();
        String resultado = homeController.doComentario(id, request, result, () -> "usuario", redirect);

        assertEquals("redirect:/eventos/1", resultado);
        assertEquals(
            "No fue posible publicar tu reseña",
            redirect.getFlashAttributes().get("error")
        );
    }


    @Test
    void testPostMultimediaConErroresValidacion() {
        Long id = 1L;
        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();
        BindingResult result = mock(BindingResult.class);
        FieldError fieldError = new FieldError("multimediaDTO", "archivos", "Debes seleccionar un archivo");

        when(result.hasErrors()).thenReturn(true);
        when(result.getFieldError()).thenReturn(fieldError);

        RedirectAttributes redirect = new RedirectAttributesModelMap();
        String resultado = homeController.doMultimedia(id, request, result, () -> "usuario", redirect);

        assertEquals("redirect:/eventos/1", resultado);
        assertEquals("Debes seleccionar un archivo", redirect.getFlashAttributes().get("error"));
        verify(eventoService, never()).doMultimedia(any(), any(), any());
    }

    @Test
    void testDoMultimediaExitoso() {
        Long id = 1L;
        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();
        BindingResult result = mock(BindingResult.class);
        
        when(result.hasErrors()).thenReturn(false);

        RedirectAttributes redirect = new RedirectAttributesModelMap();
        String resultado = homeController.doMultimedia(id, request, result, () -> "usuario", redirect);

        assertEquals("redirect:/eventos/1", resultado);
        assertEquals(
            "Multimedia agregada correctamente!",
            redirect.getFlashAttributes().get("mensaje")
        );
        verify(eventoService).doMultimedia(id, "usuario", request);
    }

    @Test
    void testDoMultimediaConIllegalStateException() {
        Long id = 1L;
        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();
        BindingResult result = mock(BindingResult.class);
        
        when(result.hasErrors()).thenReturn(false);

        doThrow(new IllegalStateException("No puedes subir multimedia")).when(eventoService).doMultimedia(id, "usuario", request);

        RedirectAttributes redirect = new RedirectAttributesModelMap();
        String resultado = homeController.doMultimedia(id, request, result, () -> "usuario", redirect);

        assertEquals("redirect:/eventos/1", resultado);
        assertEquals(
            "No puedes subir multimedia",
            redirect.getFlashAttributes().get("error")
        );
    }

    @Test
    void testDoMultimediaConRuntimeException() {
        Long id = 1L;
        EventoMultimediaRequestDTO request = new EventoMultimediaRequestDTO();
        BindingResult result = mock(BindingResult.class);
        
        when(result.hasErrors()).thenReturn(false);

        doThrow(new RuntimeException("Error")).when(eventoService).doMultimedia(id, "usuario", request);

        RedirectAttributes redirect = new RedirectAttributesModelMap();
        String resultado = homeController.doMultimedia(
            id, request, result, () -> "usuario", redirect
        );

        assertEquals("redirect:/eventos/1", resultado);
        assertEquals(
            "No fue posible publicar tu multimedia",
            redirect.getFlashAttributes().get("error")
        );
    }
}

