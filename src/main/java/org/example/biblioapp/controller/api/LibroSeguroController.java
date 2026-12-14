package org.example.biblioapp.controller.api;

import org.example.biblioapp.repository.LibroRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
@Tag(name = "Libros", description = "Consulta de libros, necesita token de USER o ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class LibroSeguroController {
    private final LibroRepository libroRepository;

    public LibroSeguroController(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public record LibroDTO(Integer libroId, String titulo, String autor, String isbn, int cantidad) {}

    @GetMapping
    @Operation(summary = "Listar libros", description = "Devuelve en JSON todos los libros")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @ApiResponse(responseCode = "401", description = "Falta el token o no es valido")
    public List<LibroDTO> consultarLibros() {
        return libroRepository.findAll().stream()
                .map(l -> new LibroDTO(l.getLibroId(), l.getTitulo(), l.getAutor(), l.getIsbn(), l.getCantidad()))
                .toList();
    }
}
