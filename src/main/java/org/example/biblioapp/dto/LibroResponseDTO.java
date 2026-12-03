package org.example.biblioapp.dto;

public class LibroResponseDTO {

    private Integer libroId;
    private String titulo;
    private String autor;
    private String isbn;
    private Integer cantidad;

    public LibroResponseDTO(Integer libroId, String titulo, String autor, String isbn, Integer cantidad) {
        this.libroId = libroId;
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.cantidad = cantidad;
    }

    public Integer getLibroId() { return libroId; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getIsbn() { return isbn; }
    public Integer getCantidad() { return cantidad; }
}
