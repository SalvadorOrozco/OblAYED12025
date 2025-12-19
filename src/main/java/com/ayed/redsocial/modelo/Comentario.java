package com.ayed.redsocial.modelo;

import java.time.LocalDateTime;

public class Comentario {
    
    private String id;
    private String usuarioId;
    private String publicacionId;
    private String contenido;
    private LocalDateTime fechaCreacion;
    
    public Comentario() {
        this.fechaCreacion = LocalDateTime.now();
    }
    
    public Comentario(String id, String usuarioId, String publicacionId, String contenido) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.publicacionId = publicacionId;
        this.contenido = contenido;
        this.fechaCreacion = LocalDateTime.now();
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
    
    public String getPublicacionId() {
        return publicacionId;
    }
    
    public void setPublicacionId(String publicacionId) {
        this.publicacionId = publicacionId;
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
}