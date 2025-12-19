package com.ayed.redsocial.servicio;

import com.ayed.redsocial.estructuras.*;
import com.ayed.redsocial.modelo.*;

public class NotificacionServicio {
    
    private BaseDatos bd;
    private UsuarioServicio usuarioServicio;
    
    public NotificacionServicio() {
        this.bd = BaseDatos.getInstancia();
        this.usuarioServicio = new UsuarioServicio();
    }
    
    // Obtener todas las notificaciones de un usuario
    public ListaEnlazada<Notificacion> obtenerNotificaciones(String usuarioId) {
        usuarioServicio.obtenerUsuario(usuarioId);
        
        Cola<Notificacion> cola = bd.getNotificacionesPorUsuario().get(usuarioId);
        if (cola == null) {
            return new ListaEnlazada<>();
        }
        
        // Reconstruir lista desde la cola sin usar aArray
        ListaEnlazada<Notificacion> notificaciones = new ListaEnlazada<>();
        Cola<Notificacion> colaTemp = new Cola<>();
        
        // Desencolar todo y guardar
        while (!cola.estaVacia()) {
            Notificacion not = cola.desencolar();
            notificaciones.agregar(not);
            colaTemp.encolar(not);
        }
        
        // Restaurar la cola original
        while (!colaTemp.estaVacia()) {
            cola.encolar(colaTemp.desencolar());
        }
        
        return notificaciones;
    }
    
    // Obtener notificaciones no leídas
    public ListaEnlazada<Notificacion> obtenerNotificacionesNoLeidas(String usuarioId) {
        ListaEnlazada<Notificacion> todas = obtenerNotificaciones(usuarioId);
        ListaEnlazada<Notificacion> noLeidas = new ListaEnlazada<>();
        
        for (int i = 0; i < todas.tamanio(); i++) {
            Notificacion not = todas.obtener(i);
            if (!not.isLeida()) {
                noLeidas.agregar(not);
            }
        }
        
        return noLeidas;
    }
    
    // Marcar notificación como leída
    public void marcarComoLeida(String usuarioId, String notificacionId) {
        ListaEnlazada<Notificacion> notificaciones = obtenerNotificaciones(usuarioId);
        
        for (int i = 0; i < notificaciones.tamanio(); i++) {
            Notificacion not = notificaciones.obtener(i);
            if (not.getId().equals(notificacionId)) {
                not.marcarComoLeida();
                return;
            }
        }
        
        throw new IllegalArgumentException("Notificación no encontrada");
    }
    
    // Marcar todas las notificaciones como leídas
    public void marcarTodasComoLeidas(String usuarioId) {
        ListaEnlazada<Notificacion> notificaciones = obtenerNotificaciones(usuarioId);
        
        for (int i = 0; i < notificaciones.tamanio(); i++) {
            Notificacion not = notificaciones.obtener(i);
            not.marcarComoLeida();
        }
    }
    
    // Contar notificaciones no leídas
    public int contarNoLeidas(String usuarioId) {
        ListaEnlazada<Notificacion> noLeidas = obtenerNotificacionesNoLeidas(usuarioId);
        return noLeidas.tamanio();
    }
    
    // Limpiar notificaciones antiguas (opcional)
    public void limpiarNotificaciones(String usuarioId) {
        usuarioServicio.obtenerUsuario(usuarioId);
        
        Cola<Notificacion> nuevaCola = new Cola<>();
        bd.getNotificacionesPorUsuario().put(usuarioId, nuevaCola);
    }
}