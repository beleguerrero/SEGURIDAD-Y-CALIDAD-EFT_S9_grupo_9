package cl.duoc.level_start.dto;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class EventoMultimediaRequestDTO {
    
    @NotEmpty(message = "Debe seleccionar al menos un archivo")
    private List<MultipartFile> archivos;

}
