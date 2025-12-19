package com.ayed.redsocial.modelo;

import java.time.LocalDateTime;

public class Notificacion {
    
    private String id;
    private String usuarioDestinoId;
    private String usuarioOrigenId;
    private String tipo; // "COMENTARIO", "NUEVO_SEGUIDOR"
    private String mensaje;
    private LocalDateTime fechaCreacion;
    private boolean leida;
    
    public Notificacion() {
        this.fechaCreacion = LocalDateTime.now();
        this.leida = false;
    }
    
    public Notificacion(String id, String usuarioDestinoId, String usuarioOrigenId, String tipo, String mensaje) {
        this.id = id;
        this.usuarioDestinoId = usuarioDestinoId;
        this.usuarioOrigenId = usuarioOrigenId;
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.fechaCreacion = LocalDateTime.now();
        this.leida = false;
    }
    
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUsuarioDestinoId() {
        return usuarioDestinoId;
    }
    
    public void setUsuarioDestinoId(String usuarioDestinoId) {
        this.usuarioDestinoId = usuarioDestinoId;
    }
    
    public String getUsuarioOrigenId() {
        return usuarioOrigenId;
    }
    
    public void setUsuarioOrigenId(String usuarioOrigenId) {
        this.usuarioOrigenId = usuarioOrigenId;
    }
    
    public String getTipo() {
        return tipo;
    }
    
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    
    public String getMensaje() {
        return mensaje;
    }
    
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
    
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
    
    public boolean isLeida() {
        return leida;
    }
    
    public void setLeida(boolean leida) {
        this.leida = leida;
    }
    
    public void marcarComoLeida() {
        this.leida = true;
    }
}