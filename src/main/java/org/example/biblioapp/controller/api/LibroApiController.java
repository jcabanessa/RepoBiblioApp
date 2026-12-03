package org.example.biblioapp.controller.api;

import org.example.biblioapp.dto.LibroResponseDTO;
import org.example.biblioapp.model.Libro;
import org.example.biblioapp.repository.LibroRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroApiController {

    private final LibroRepository libroRepository;

    public LibroApiController(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    @GetMapping
    public ResponseEntity<List<LibroResponseDTO>> listarLibrosApi() {
        List<LibroResponseDTO> libros = libroRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(libros);
    }

    private LibroResponseDTO toDto(Libro libro) {
        return new LibroResponseDTO(
                libro.getLibroId(),
                libro.getTitulo(),
                libro.getAutor(),
                libro.getIsbn(),
                libro.getCantidad()
        );
    }
}
