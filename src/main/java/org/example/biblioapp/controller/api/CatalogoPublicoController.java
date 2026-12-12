package org.example.biblioapp.controller.api;

import org.example.biblioapp.model.Libro;
import org.example.biblioapp.repository.LibroRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/api/public/libros")
@Tag(name = "Catalogo publico")
public class CatalogoPublicoController {

    private final LibroRepository libroRepository;

    public CatalogoPublicoController(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public record LibroDTO(
            Integer libroId,
            String titulo,
            String autor,
            String isbn,
            int cantidad
    ) {}

    private LibroDTO convertirLibro(Libro libro) {
        return new LibroDTO(
                libro.getLibroId(),
                libro.getTitulo(),
                libro.getAutor(),
                libro.getIsbn(),
                libro.getCantidad()
        );
    }

    @GetMapping
    @Operation(summary = "Consultar el catalogo de libros")
    public List<LibroDTO> consultarCatalogo() {
        return libroRepository.findAll()
                .stream()
                .map(this::convertirLibro)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un libro por su identificador")
    public ResponseEntity<LibroDTO> consultarLibro(
            @PathVariable Integer id) {

        return libroRepository.findById(id)
                .map(this::convertirLibro)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}