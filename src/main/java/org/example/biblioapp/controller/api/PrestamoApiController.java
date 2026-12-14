package org.example.biblioapp.controller.api;

import org.example.biblioapp.dto.PrestamoResponseDTO;
import org.example.biblioapp.model.Prestamo;
import org.example.biblioapp.repository.PrestamoRepository;
import org.example.biblioapp.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoApiController {
    private final PrestamoRepository prestamoRepository;

    private final UsuarioRepository usuarioRepository;

    public PrestamoApiController(PrestamoRepository prestamoRepository, UsuarioRepository usuarioRepository) {
        this.prestamoRepository = prestamoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public ResponseEntity<List<PrestamoResponseDTO>> listarPrestamosApi(Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        List<Prestamo> autorizados = admin ? prestamoRepository.findAll()
                : usuarioRepository.findByEmail(authentication.getName())
                    .map(prestamoRepository::findByUsuario).orElseGet(List::of);
        List<PrestamoResponseDTO> prestamos = autorizados
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(prestamos);
    }

    private PrestamoResponseDTO toDto(Prestamo prestamo) {
        Integer usuarioId = prestamo.getUsuario() != null ? prestamo.getUsuario().getUsuarioId() : null;
        String nombreUsuario = prestamo.getUsuario() != null
                ? prestamo.getUsuario().getNombre() + " " + prestamo.getUsuario().getApellidos()
                : null;
        Integer libroId = prestamo.getLibro() != null ? prestamo.getLibro().getLibroId() : null;
        String tituloLibro = prestamo.getLibro() != null ? prestamo.getLibro().getTitulo() : null;

        return new PrestamoResponseDTO(
                prestamo.getPrestamoId(),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaDevolucion(),
                prestamo.getEstado(),
                usuarioId,
                nombreUsuario,
                libroId,
                tituloLibro
        );
    }
}
