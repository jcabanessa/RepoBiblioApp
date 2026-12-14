package org.example.biblioapp.controller.api;

import org.example.biblioapp.dto.UsuarioResponseDTO;
import org.example.biblioapp.model.Rol;
import org.example.biblioapp.model.Usuario;
import org.example.biblioapp.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Consulta de usuarios, solo ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioApiController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioApiController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios", description = "Devuelve en JSON los usuarios sin incluir la password")
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @ApiResponse(responseCode = "401", description = "Falta el token o no es valido")
    @ApiResponse(responseCode = "403", description = "El usuario no tiene rol ADMIN")
    public ResponseEntity<List<UsuarioResponseDTO>> listarUsuariosApi() {
        List<UsuarioResponseDTO> usuarios = usuarioRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(usuarios);
    }

    private UsuarioResponseDTO toDto(Usuario usuario) {
        List<String> nombresRoles = usuario.getRoles() != null
                ? usuario.getRoles().stream()
                .map(Rol::getNombre) // Comprueba si en Rol.java el getter es getNombre() o getNombreRol()
                .toList()
                : List.of();

        return new UsuarioResponseDTO(
                usuario.getUsuarioId(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.isEnabled(),
                usuario.getFechaRegistro(),
                nombresRoles
        );
    }
}