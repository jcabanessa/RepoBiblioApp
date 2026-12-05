package org.example.biblioapp.controller.api;

import org.example.biblioapp.dto.PrestamoResponseDTO;
import org.example.biblioapp.model.Prestamo;
import org.example.biblioapp.repository.PrestamoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoApiController {
    private final PrestamoRepository prestamoRepository;

    public PrestamoApiController(PrestamoRepository prestamoRepository) {
        this.prestamoRepository = prestamoRepository;
    }

    @GetMapping
    public ResponseEntity<List<PrestamoResponseDTO>> listarPrestamosApi() {
        List<PrestamoResponseDTO> prestamos = prestamoRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(prestamos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrestamoResponseDTO> obtenerPrestamoApi(@PathVariable Integer id) {
        return prestamoRepository.findById(id)
                .map(prestamo -> ResponseEntity.ok(toDto(prestamo)))
                .orElseGet(() -> ResponseEntity.notFound().build());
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
