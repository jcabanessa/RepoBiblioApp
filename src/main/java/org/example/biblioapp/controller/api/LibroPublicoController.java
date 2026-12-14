package org.example.biblioapp.controller.api;

import org.example.biblioapp.model.Libro;
import org.example.biblioapp.repository.LibroRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

// Endpoints publicos de la API (no necesitan token). Solo devuelven datos de libros.
@RestController
@RequestMapping("/api/public/libros")
@Tag(name = "Libros publicos", description = "Consulta del catalogo de libros sin necesidad de token")
public class LibroPublicoController {

    private final LibroRepository libroRepository;

    public LibroPublicoController(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public record LibroPublicoDTO(Integer libroId, String titulo, String autor, String isbn, int cantidad) {}

    @GetMapping
    @Operation(summary = "Listar el catalogo de libros", description = "Devuelve en JSON todos los libros de la biblioteca")
    @ApiResponse(responseCode = "200", description = "Listado de libros")
    public List<LibroPublicoDTO> listarCatalogo() {
        return libroRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver un libro por su id", description = "Devuelve en JSON los datos de un libro")
    @ApiResponse(responseCode = "200", description = "Libro encontrado")
    @ApiResponse(responseCode = "404", description = "No existe un libro con ese id")
    public ResponseEntity<LibroPublicoDTO> verLibro(@PathVariable Integer id) {
        return libroRepository.findById(id)
                .map(libro -> ResponseEntity.ok(toDto(libro)))
                .orElse(ResponseEntity.notFound().build());
    }

    private LibroPublicoDTO toDto(Libro libro) {
        return new LibroPublicoDTO(libro.getLibroId(), libro.getTitulo(), libro.getAutor(),
                libro.getIsbn(), libro.getCantidad());
    }
}
