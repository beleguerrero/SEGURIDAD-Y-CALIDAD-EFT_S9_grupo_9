package cl.duoc.level_start.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;


import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import cl.duoc.level_start.dto.EventoMultimediaRequestDTO;
import cl.duoc.level_start.entity.EventoEntity;
import cl.duoc.level_start.entity.EventoMultimediaEntity;
import cl.duoc.level_start.entity.UsuarioEntity;
import cl.duoc.level_start.repository.EventoMultimediaRepository;
import cl.duoc.level_start.repository.EventoRepository;
import cl.duoc.level_start.repository.UsuarioRepository;

@Service
public class EventoService {

    private final EventoRepository eventoRepository;
    private final EventoMultimediaRepository eventoMultimediaRepository;
    private final UsuarioRepository usuarioRepository;

    public EventoService(
        EventoRepository eventoRepository,
        EventoMultimediaRepository eventoMultimediaRepository,
        UsuarioRepository usuarioRepository
    ) {
        this.eventoRepository = eventoRepository;
        this.eventoMultimediaRepository = eventoMultimediaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<EventoEntity> getEventosPublicos() {
        return eventoRepository.findByActivoAndPrivado(1, 0);
    }

    public List<EventoEntity> getEventosPrivados() {
        return eventoRepository.findByActivoAndPrivado(1, 1);
    }

    public EventoEntity getEventoById(Long id) {
        return eventoRepository.findById(id).orElse(null);
    }

    public List<EventoMultimediaEntity> getEventoMultimedia(Long eventoId) {
        return eventoMultimediaRepository.findByEventoIdOrderByFechaDesc(eventoId);
    }

    public void doMultimedia(Long eventoId, String nombreUsuario, EventoMultimediaRequestDTO request) {

        if (request.getArchivos() == null || request.getArchivos().isEmpty()) {
            throw new IllegalStateException("Debes seleccionar al menos un archivo.");
        }

        for (MultipartFile archivo : request.getArchivos()) {
            if (archivo.isEmpty()) {
                throw new IllegalStateException("Uno de los archivos seleccionados está vacío.");
            }
        }

        EventoEntity evento = eventoRepository.findById(eventoId).orElseThrow(() -> new RuntimeException("Evento no encontrado"));
        UsuarioEntity usuario = usuarioRepository.findByUsuario(nombreUsuario).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        for(MultipartFile archivo : request.getArchivos()) {
            String tipo = archivo.getContentType().startsWith("image/") ? "IMAGEN" : "VIDEO";
            EventoMultimediaEntity multimedia = new EventoMultimediaEntity();
            multimedia.setEvento(evento);
            multimedia.setUsuario(usuario);
            multimedia.setRuta(guardarArchivo(archivo, eventoId));
            multimedia.setTipo(tipo);
    
            eventoMultimediaRepository.save(multimedia);
        }

    }

    private String guardarArchivo(MultipartFile archivo, Long eventoId) {
        try {
            Path directorioBase = Paths.get("uploads", "eventos").toAbsolutePath().normalize();
            Path directorio = directorioBase.resolve(eventoId.toString()).normalize();

            if (!directorio.startsWith(directorioBase)) {
                throw new SecurityException("Ruta de almacenamiento no válida.");
            }

            String extension = StringUtils.getFilenameExtension(archivo.getOriginalFilename());
            if (extension == null) {
                throw new IllegalArgumentException("El archivo no tiene una extensión válida.");
            }
            extension = extension.toLowerCase(Locale.ROOT);

            Set<String> extensionesPermitidas = Set.of(
                "jpg", "jpeg", "png", "gif", "webp",
                "mp4", "webm", "mov"
            );

            if (!extensionesPermitidas.contains(extension)) {
                throw new IllegalArgumentException("Formato de archivo no permitido.");
            }

            Files.createDirectories(directorio);

            String nombreArchivo = UUID.randomUUID() + "." + extension;
            Path rutaArchivo = directorio.resolve(nombreArchivo).normalize();

            if (!rutaArchivo.startsWith(directorio)) {
                throw new SecurityException("Ruta de archivo no válida.");
            }

            archivo.transferTo(rutaArchivo);

            return Paths.get("uploads", "eventos", eventoId.toString(), nombreArchivo).toString().replace("\\", "/");

        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo", e);
        }
    }

}
