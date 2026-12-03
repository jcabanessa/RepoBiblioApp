package org.example.biblioapp.dto;

import java.util.Date;

public class UsuarioResponseDTO {

    private Integer usuarioId;
    private String nombre;
    private String apellidos;
    private String email;
    private String telefono;
    private String rol;
    private Date fechaRegistro;

    public UsuarioResponseDTO(Integer usuarioId, String nombre, String apellidos,
                              String email, String telefono, String rol, Date fechaRegistro) {
        this.usuarioId = usuarioId;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
        this.rol = rol;
        this.fechaRegistro = fechaRegistro;
    }

    public Integer getUsuarioId() { return usuarioId; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getRol() { return rol; }
    public Date getFechaRegistro() { return fechaRegistro; }
}
