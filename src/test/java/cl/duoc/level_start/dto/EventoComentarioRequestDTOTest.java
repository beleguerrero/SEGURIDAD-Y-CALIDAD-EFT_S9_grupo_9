package cl.duoc.level_start.dto;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;


class EventoComentarioRequestDTOTest {

    private static  ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll 
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll 
    static void tearDown() {
        factory.close();
    }

    private EventoComentarioRequestDTO crearDTO(String comentario, Integer valoracion) {
        return EventoComentarioRequestDTO.builder().comentario(comentario).valoracion(valoracion).build();
    }

    @Test 
    void testDatosValidos() {
        var dto = crearDTO("Un comentario de prueba", 5);

        Set<ConstraintViolation<EventoComentarioRequestDTO>> errores = validator.validate(dto);

        assertTrue(errores.isEmpty());
    }
    
}
