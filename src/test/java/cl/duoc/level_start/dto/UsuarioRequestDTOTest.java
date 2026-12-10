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

class UsuarioRequestDTOTest {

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

    private UsuarioRequestDTO crearDTO(String usuario, String password, String confirmPassword, String nombre, String correo) {
        return UsuarioRequestDTO.builder()
        .usuario(usuario)
        .password(password)
        .confirmPassword(confirmPassword)
        .nombre(nombre)
        .correo(correo)
        .build();
    }

    @Test 
    void testDatosValidos() {
        var dto = crearDTO(
            "mi_usuario",
            "pass123",
            "pass123",
            "Prueba Usuario",
            null
        );

        Set<ConstraintViolation<UsuarioRequestDTO>> errores = validator.validate(dto);

        assertTrue(errores.isEmpty());
    }
    
}
