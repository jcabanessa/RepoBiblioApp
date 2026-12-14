package org.example.biblioapp.controller.api;

import org.example.biblioapp.repository.LibroRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroSeguroController {
    private final LibroRepository libroRepository;

    public LibroSeguroController(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public record LibroDTO(Integer libroId, String titulo, String autor, String isbn, int cantidad) {}

    @GetMapping
    public List<LibroDTO> consultarLibros() {
        return libroRepository.findAll().stream()
                .map(l -> new LibroDTO(l.getLibroId(), l.getTitulo(), l.getAutor(), l.getIsbn(), l.getCantidad()))
                .toList();
    }
}
