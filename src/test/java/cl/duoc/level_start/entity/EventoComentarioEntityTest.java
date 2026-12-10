package cl.duoc.level_start.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;


class EventoComentarioEntityTest {

    @Test 
    void  testConstructorConParametros() {
        EventoEntity evento = new EventoEntity();
        UsuarioEntity usuario = new UsuarioEntity();
        LocalDateTime fecha = LocalDateTime.now();

        EventoComentarioEntity entity = new EventoComentarioEntity(
            1L,
            evento,
            usuario,
            "Comentario de prueba",
            5,
            fecha
        );

        assertEquals(1L, entity.getId());
        assertEquals(evento, entity.getEvento());
        assertEquals(usuario, entity.getUsuario());
        assertEquals("Comentario de prueba", entity.getComentario());
        assertEquals(5, entity.getValoracion());
        assertEquals(fecha, entity.getFecha());
    }
    
}
