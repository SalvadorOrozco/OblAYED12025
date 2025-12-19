package com.ayed.redsocial.servicio;

import com.ayed.redsocial.estructuras.*;
import com.ayed.redsocial.modelo.*;

public class PublicacionServicio {
    
    private BaseDatos bd;
    private UsuarioServicio usuarioServicio;
    
    public PublicacionServicio() {
        this.bd = BaseDatos.getInstancia();
        this.usuarioServicio = new UsuarioServicio();
    }
    
    // Crear publicación
    public Publicacion crearPublicacion(String usuarioId, String contenido) {
        // Verificar que el usuario existe
        usuarioServicio.obtenerUsuario(usuarioId);
        
        if (contenido == null || contenido.trim().isEmpty()) {
            throw new IllegalArgumentException("El contenido no puede estar vacío");
        }
        
        String id = bd.generarIdPublicacion();
        Publicacion publicacion = new Publicacion(id, usuarioId, contenido);
        
        bd.getPublicaciones().put(id, publicacion);
        
        return publicacion;
    }
    
    // Obtener publicación por ID
    public Publicacion obtenerPublicacion(String id) {
        Publicacion publicacion = bd.getPublicaciones().get(id);
        if (publicacion == null) {
            throw new IllegalArgumentException("Publicación no encontrada");
        }
        return publicacion;
    }
    
    // Obtener todas las publicaciones
    public ListaEnlazada<Publicacion> obtenerTodasPublicaciones() {
        return bd.getPublicaciones().values();
    }
    
    // Obtener publicaciones de un usuario
    public ListaEnlazada<Publicacion> obtenerPublicacionesUsuario(String usuarioId) {
        usuarioServicio.obtenerUsuario(usuarioId);
        
        ListaEnlazada<Publicacion> todasPubs = bd.getPublicaciones().values();
        ListaEnlazada<Publicacion> pubsUsuario = new ListaEnlazada<>();
        
        for (int i = 0; i < todasPubs.tamanio(); i++) {
            Publicacion pub = todasPubs.obtener(i);
            if (pub.getUsuarioId().equals(usuarioId)) {
                pubsUsuario.agregar(pub);
            }
        }
        
        return pubsUsuario;
    }
    
    // Actualizar publicación
    public Publicacion actualizarPublicacion(String id, String contenido) {
        Publicacion publicacion = obtenerPublicacion(id);
        
        if (contenido != null && !contenido.trim().isEmpty()) {
            publicacion.setContenido(contenido);
        }
        
        return publicacion;
    }
    
    // Eliminar publicación
    public void eliminarPublicacion(String id) {
        obtenerPublicacion(id);
        bd.getPublicaciones().remove(id);
    }
    
    // Agregar comentario a una publicación
    public Comentario agregarComentario(String publicacionId, String usuarioId, String contenido) {
        Publicacion publicacion = obtenerPublicacion(publicacionId);
        Usuario usuario = usuarioServicio.obtenerUsuario(usuarioId);
        
        if (contenido == null || contenido.trim().isEmpty()) {
            throw new IllegalArgumentException("El contenido del comentario no puede estar vacío");
        }
        
        String comentarioId = bd.generarIdComentario();
        Comentario comentario = new Comentario(comentarioId, usuarioId, publicacionId, contenido);
        
        publicacion.agregarComentario(comentario);
        
        // Crear notificación para el autor de la publicación (si no es el mismo que comenta)
        if (!publicacion.getUsuarioId().equals(usuarioId)) {
            String notId = bd.generarIdNotificacion();
            Notificacion notificacion = new Notificacion(
                notId,
                publicacion.getUsuarioId(),
                usuarioId,
                "COMENTARIO",
                usuario.getNombre() + " comentó tu publicación: \"" + contenido + "\""
            );
            
            Cola<Notificacion> cola = bd.getNotificacionesPorUsuario().get(publicacion.getUsuarioId());
            if (cola != null) {
                cola.encolar(notificacion);
            }
        }
        
        return comentario;
    }
    
    // Obtener comentarios de una publicación
    public ListaEnlazada<Comentario> obtenerComentarios(String publicacionId) {
        Publicacion publicacion = obtenerPublicacion(publicacionId);
        return publicacion.getComentarios();
    }
    
    // Top 10 publicaciones con más comentarios
    public ListaEnlazada<Publicacion> obtenerTop10Publicaciones() {
        ListaEnlazada<Publicacion> todasPubs = bd.getPublicaciones().values();
        
        // Convertir a array para ordenar
        Publicacion[] arrayPubs = new Publicacion[todasPubs.tamanio()];
        for (int i = 0; i < todasPubs.tamanio(); i++) {
            arrayPubs[i] = todasPubs.obtener(i);
        }
        
        // Ordenar por cantidad de comentarios (Bubble Sort descendente)
        for (int i = 0; i < arrayPubs.length - 1; i++) {
            for (int j = 0; j < arrayPubs.length - i - 1; j++) {
                if (arrayPubs[j].cantidadComentarios() < arrayPubs[j + 1].cantidadComentarios()) {
                    Publicacion temp = arrayPubs[j];
                    arrayPubs[j] = arrayPubs[j + 1];
                    arrayPubs[j + 1] = temp;
                }
            }
        }
        
        // Tomar las primeras 10
        ListaEnlazada<Publicacion> top10 = new ListaEnlazada<>();
        int limite = Math.min(10, arrayPubs.length);
        for (int i = 0; i < limite; i++) {
            top10.agregar(arrayPubs[i]);
        }
        
        return top10;
    }
}