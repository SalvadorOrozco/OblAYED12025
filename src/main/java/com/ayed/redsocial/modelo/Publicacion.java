package com.ayed.redsocial.modelo;

import com.ayed.redsocial.estructuras.ListaEnlazada;
import java.time.LocalDateTime;

public class Publicacion {
    
    private String id;
    private String usuarioId;
    private String contenido;
    private LocalDateTime fechaCreacion;
    private ListaEnlazada<Comentario> comentarios;
    
    public Publicacion() {
        this.comentarios = new ListaEnlazada<>();
        this.fechaCreacion = LocalDateTime.now();
    }
    
    public Publicacion(String id, String usuarioId, String contenido) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.contenido = contenido;
        this.fechaCreacion = LocalDateTime.now();
        this.comentarios = new ListaEnlazada<>();
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUsuarioId() {
        return usuarioId;
    }
    
    public void setUsuarioId(String usuarioId) {
        this.usuarioId = usuarioId;
    }
    
    public String getContenido() {
        return contenido;
    }
    
    public void setContenido(String contenido) {
        this.contenido = contenido;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    public ListaEnlazada<Comentario> getComentarios() {
        return comentarios;
    }
    
    public void setComentarios(ListaEnlazada<Comentario> comentarios) {
        this.comentarios = comentarios;
    }
    
    // Métodos auxiliares
    public void agregarComentario(Comentario comentario) {
        comentarios.agregar(comentario);
    }
    
    public int cantidadComentarios() {
        return comentarios.tamanio();
    }
}