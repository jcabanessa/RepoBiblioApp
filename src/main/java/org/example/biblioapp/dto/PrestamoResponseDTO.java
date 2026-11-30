package org.example.biblioapp.dto;


import java.util.Date;

public class PrestamoResponseDTO {
    private Integer prestamoId;
    private Date fechaPrestamo;
    private Date fechaDevolucion;
    private String estado;
    private Integer usuarioId;
    private String nombreUsuario;
    private Integer libroId;
    private String tituloLibro;

    public PrestamoResponseDTO(Integer prestamoId, Date fechaPrestamo, Date fechaDevolucion,
                               String estado, Integer usuarioId, String nombreUsuario,
                               Integer libroId, String tituloLibro) {
        this.prestamoId = prestamoId;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
        this.estado = estado;
        this.usuarioId = usuarioId;
        this.nombreUsuario = nombreUsuario;
        this.libroId = libroId;
        this.tituloLibro = tituloLibro;
    }

    public Integer getPrestamoId() { return prestamoId; }
    public Date getFechaPrestamo() { return fechaPrestamo; }
    public Date getFechaDevolucion() { return fechaDevolucion; }
    public String getEstado() { return estado; }
    public Integer getUsuarioId() { return usuarioId; }
    public String getNombreUsuario() { return nombreUsuario; }
    public Integer getLibroId() { return libroId; }
    public String getTituloLibro() { return tituloLibro; }
}
