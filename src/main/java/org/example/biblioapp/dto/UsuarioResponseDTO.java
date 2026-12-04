package org.example.biblioapp.dto;

import java.util.List;
import java.util.Date;

public class UsuarioResponseDTO {
    private Integer usuarioId;
    private String nombre;
    private String apellidos;
    private String email;
    private String telefono;
    private boolean enabled;
    private Date fechaRegistro;
    private List<String> roles;

    public UsuarioResponseDTO(Integer usuarioId, String nombre, String apellidos,
                              String email, String telefono, boolean enabled,
                              Date fechaRegistro, List<String> roles) {
        this.usuarioId = usuarioId;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
        this.enabled = enabled;
        this.fechaRegistro = fechaRegistro;
        this.roles = roles;
    }

    public Integer getUsuarioId() { return usuarioId; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public boolean isEnabled() { return enabled; }
    public Date getFechaRegistro() { return fechaRegistro; }
    public List<String> getRoles() { return roles; }
}

