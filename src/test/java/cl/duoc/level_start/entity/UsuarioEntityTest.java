package cl.duoc.level_start.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;


class UsuarioEntityTest {

    @Test 
    void  testConstructorConParametros() {
        TipoUsuarioEntity tipoUsuario = new TipoUsuarioEntity();
        LocalDateTime fecha = LocalDateTime.now();

        UsuarioEntity entity = new UsuarioEntity(
            1L,
            "mi_usuario",
            "pass123",
            "Nombre Prueba",
            null,
            tipoUsuario,
            fecha,
            1
        );

        assertEquals(1L, entity.getId());
        assertEquals("mi_usuario", entity.getUsuario());
        assertEquals("pass123", entity.getPassword());
        assertEquals("Nombre Prueba", entity.getNombre());
        assertEquals(null, entity.getCorreo());
        assertEquals(tipoUsuario, entity.getTipoUsuario());
        assertEquals(fecha, entity.getFecha());
        assertEquals(1, entity.getActivo());
    }

}
