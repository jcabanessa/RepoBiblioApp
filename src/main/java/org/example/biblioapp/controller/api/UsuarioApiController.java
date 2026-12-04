package org.example.biblioapp.controller.api;

import org.example.biblioapp.dto.UsuarioResponseDTO;
import org.example.biblioapp.model.Rol;
import org.example.biblioapp.model.Usuario;
import org.example.biblioapp.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioApiController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioApiController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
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