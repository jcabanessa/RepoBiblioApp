package org.example.biblioapp.controller.api;

import org.example.biblioapp.model.Libro;
import org.example.biblioapp.model.Prestamo;
import org.example.biblioapp.model.Usuario;
import org.example.biblioapp.repository.LibroRepository;
import org.example.biblioapp.repository.PrestamoRepository;
import org.example.biblioapp.repository.UsuarioRepository;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Gestion privada de la biblioteca")
@SecurityRequirement(name = "bearerAuth")
public class BibliotecaRestController {

    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;

    public BibliotecaRestController(
            LibroRepository libroRepository,
            PrestamoRepository prestamoRepository,
            UsuarioRepository usuarioRepository) {

        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public record LibroDTO(
            Integer libroId,
            String titulo,
            String autor,
            String isbn,
            int cantidad
    ) {}

    public record PrestamoDTO(
            Integer prestamoId,
            LocalDate fechaPrestamo,
            LocalDate fechaDevolucion,
            String estado,
            Integer usuarioId,
            String nombreUsuario,
            Integer libroId,
            String tituloLibro
    ) {}

    public record UsuarioDTO(
            Integer usuarioId,
            String nombre,
            String apellidos,
            String email,
            String rol,
            LocalDate fechaRegistro
    ) {}

    @GetMapping("/libros")
    @Operation(summary = "Consultar libros con autenticacion")
    public List<LibroDTO> consultarLibros() {

        return libroRepository.findAll()
                .stream()
                .map(this::convertirLibro)
                .toList();
    }

    @GetMapping("/prestamos")
    @Operation(summary = "Consultar prestamos segun el rol")
    public List<PrestamoDTO> consultarPrestamos(
            Authentication authentication) {

        boolean administrador = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_ADMIN"));

        List<Prestamo> prestamos;

        if (administrador) {
            prestamos = prestamoRepository.findAll();
        } else {
            prestamos = prestamoRepository
                    .findByUsuarioEmailIgnoreCaseOrderByFechaPrestamoDesc(
                            authentication.getName());
        }

        return prestamos.stream()
                .map(this::convertirPrestamo)
                .toList();
    }

    @GetMapping("/usuarios")
    @Operation(summary = "Consultar usuarios como administrador")
    public List<UsuarioDTO> consultarUsuarios() {

        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirUsuario)
                .toList();
    }

    private LibroDTO convertirLibro(Libro libro) {

        return new LibroDTO(
                libro.getLibroId(),
                libro.getTitulo(),
                libro.getAutor(),
                libro.getIsbn(),
                libro.getCantidad()
        );
    }

    private PrestamoDTO convertirPrestamo(Prestamo prestamo) {

        return new PrestamoDTO(
                prestamo.getPrestamoId(),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaDevolucion(),
                prestamo.getEstado(),
                prestamo.getUsuario().getUsuarioId(),
                prestamo.getUsuario().getNombre()
                        + " "
                        + prestamo.getUsuario().getApellidos(),
                prestamo.getLibro().getLibroId(),
                prestamo.getLibro().getTitulo()
        );
    }

    private UsuarioDTO convertirUsuario(Usuario usuario) {

        return new UsuarioDTO(
                usuario.getUsuarioId(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getEmail(),
                usuario.getRol().name(),
                usuario.getFechaRegistro()
        );
    }
}