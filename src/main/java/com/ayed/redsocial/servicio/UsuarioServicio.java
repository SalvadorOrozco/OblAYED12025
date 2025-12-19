package com.ayed.redsocial.servicio;

import com.ayed.redsocial.estructuras.*;
import com.ayed.redsocial.modelo.*;

public class UsuarioServicio {
    
    private BaseDatos bd;
    
    public UsuarioServicio() {
        this.bd = BaseDatos.getInstancia();
    }
    
    // Crear usuario
    public Usuario crearUsuario(String nombre, String email, String password, String genero, String nacionalidad) {
        // Verificar si el email ya existe
        ListaEnlazada<String> idsUsuarios = bd.getUsuarios().keys();
        for (int i = 0; i < idsUsuarios.tamanio(); i++) {
            Usuario u = bd.getUsuarios().get(idsUsuarios.obtener(i));
            if (u.getEmail().equals(email)) {
                throw new IllegalArgumentException("El email ya está registrado");
            }
        }
        
        String id = bd.generarIdUsuario();
        Usuario usuario = new Usuario(id, nombre, email, password, genero, nacionalidad);
        
        // Asignar índice en el grafo
        int indiceGrafo = bd.getGrafoConexiones().agregarVertice();
        usuario.setIndiceGrafo(indiceGrafo);
        bd.getMapaUsuarioIndiceGrafo().put(id, indiceGrafo);
        
        bd.getUsuarios().put(id, usuario);
        bd.getNotificacionesPorUsuario().put(id, new Cola<>());
        
        return usuario;
    }
    
    // Obtener usuario por ID
    public Usuario obtenerUsuario(String id) {
        Usuario usuario = bd.getUsuarios().get(id);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }
        return usuario;
    }
    
    // Obtener todos los usuarios
    public ListaEnlazada<Usuario> obtenerTodosUsuarios() {
        return bd.getUsuarios().values();
    }
    
    // Actualizar usuario
    public Usuario actualizarUsuario(String id, String nombre, String genero, String nacionalidad) {
        Usuario usuario = obtenerUsuario(id);
        
        if (nombre != null && !nombre.isEmpty()) {
            usuario.setNombre(nombre);
        }
        if (genero != null && !genero.isEmpty()) {
            usuario.setGenero(genero);
        }
        if (nacionalidad != null && !nacionalidad.isEmpty()) {
            usuario.setNacionalidad(nacionalidad);
        }
        
        return usuario;
    }
    
    // Eliminar usuario
    public void eliminarUsuario(String id) {
        Usuario usuario = obtenerUsuario(id);
        
        // Eliminar todas las conexiones en el grafo
        ListaEnlazada<String> seguidores = usuario.getSeguidores();
        for (int i = 0; i < seguidores.tamanio(); i++) {
            String seguidorId = seguidores.obtener(i);
            Usuario seguidor = bd.getUsuarios().get(seguidorId);
            if (seguidor != null) {
                seguidor.dejarDeSeguir(id);
                bd.getGrafoConexiones().eliminarArista(
                    seguidor.getIndiceGrafo(), 
                    usuario.getIndiceGrafo()
                );
            }
        }
        
        ListaEnlazada<String> siguiendo = usuario.getSiguiendo();
        for (int i = 0; i < siguiendo.tamanio(); i++) {
            String seguidoId = siguiendo.obtener(i);
            Usuario seguido = bd.getUsuarios().get(seguidoId);
            if (seguido != null) {
                seguido.eliminarSeguidor(id);
                bd.getGrafoConexiones().eliminarArista(
                    usuario.getIndiceGrafo(), 
                    seguido.getIndiceGrafo()
                );
            }
        }
        
        bd.getUsuarios().remove(id);
        bd.getNotificacionesPorUsuario().remove(id);
    }
    
    // Seguir a otro usuario
    public void seguirUsuario(String seguidorId, String seguidoId) {
        if (seguidorId.equals(seguidoId)) {
            throw new IllegalArgumentException("No puedes seguirte a ti mismo");
        }
        
        Usuario seguidor = obtenerUsuario(seguidorId);
        Usuario seguido = obtenerUsuario(seguidoId);
        
        // Verificar si ya lo sigue
        if (seguidor.getSiguiendo().contiene(seguidoId)) {
            throw new IllegalArgumentException("Ya sigues a este usuario");
        }
        
        seguidor.seguirUsuario(seguidoId);
        seguido.agregarSeguidor(seguidorId);
        
        // Actualizar grafo
        bd.getGrafoConexiones().agregarArista(
            seguidor.getIndiceGrafo(), 
            seguido.getIndiceGrafo()
        );
        
        // Crear notificación
        String notId = bd.generarIdNotificacion();
        Notificacion notificacion = new Notificacion(
            notId,
            seguidoId,
            seguidorId,
            "NUEVO_SEGUIDOR",
            seguidor.getNombre() + " comenzó a seguirte"
        );
        
        Cola<Notificacion> cola = bd.getNotificacionesPorUsuario().get(seguidoId);
        cola.encolar(notificacion);
    }
    
    // Dejar de seguir
    public void dejarDeSeguir(String seguidorId, String seguidoId) {
        Usuario seguidor = obtenerUsuario(seguidorId);
        Usuario seguido = obtenerUsuario(seguidoId);
        
        if (!seguidor.getSiguiendo().contiene(seguidoId)) {
            throw new IllegalArgumentException("No sigues a este usuario");
        }
        
        seguidor.dejarDeSeguir(seguidoId);
        seguido.eliminarSeguidor(seguidorId);
        
        // Actualizar grafo
        bd.getGrafoConexiones().eliminarArista(
            seguidor.getIndiceGrafo(), 
            seguido.getIndiceGrafo()
        );
    }
    
    // Obtener seguidores
    public ListaEnlazada<Usuario> obtenerSeguidores(String usuarioId) {
        Usuario usuario = obtenerUsuario(usuarioId);
        ListaEnlazada<String> seguidoresIds = usuario.getSeguidores();
        ListaEnlazada<Usuario> seguidores = new ListaEnlazada<>();
        
        for (int i = 0; i < seguidoresIds.tamanio(); i++) {
            Usuario seguidor = bd.getUsuarios().get(seguidoresIds.obtener(i));
            if (seguidor != null) {
                seguidores.agregar(seguidor);
            }
        }
        
        return seguidores;
    }
    
    // Obtener usuarios que sigue
    public ListaEnlazada<Usuario> obtenerSiguiendo(String usuarioId) {
        Usuario usuario = obtenerUsuario(usuarioId);
        ListaEnlazada<String> siguiendoIds = usuario.getSiguiendo();
        ListaEnlazada<Usuario> siguiendo = new ListaEnlazada<>();
        
        for (int i = 0; i < siguiendoIds.tamanio(); i++) {
            Usuario seguido = bd.getUsuarios().get(siguiendoIds.obtener(i));
            if (seguido != null) {
                siguiendo.agregar(seguido);
            }
        }
        
        return siguiendo;
    }
    
    // Buscar amigos en común
    public ListaEnlazada<Usuario> buscarAmigosEnComun(String usuario1Id, String usuario2Id) {
        Usuario usuario1 = obtenerUsuario(usuario1Id);
        Usuario usuario2 = obtenerUsuario(usuario2Id);
        
        ListaEnlazada<Integer> indicesComunes = bd.getGrafoConexiones().buscarAmigosEnComun(
            usuario1.getIndiceGrafo(),
            usuario2.getIndiceGrafo()
        );
        
        ListaEnlazada<Usuario> amigosComunes = new ListaEnlazada<>();
        ListaEnlazada<String> idsUsuarios = bd.getUsuarios().keys();
        
        for (int i = 0; i < indicesComunes.tamanio(); i++) {
            int indice = indicesComunes.obtener(i);
            
            // Buscar el usuario con ese índice
            for (int j = 0; j < idsUsuarios.tamanio(); j++) {
                String userId = idsUsuarios.obtener(j);
                Usuario u = bd.getUsuarios().get(userId);
                if (u.getIndiceGrafo() == indice) {
                    amigosComunes.agregar(u);
                    break;
                }
            }
        }
        
        return amigosComunes;
    }
    
    // Recomendar amigos (BFS)
    public ListaEnlazada<Usuario> recomendarAmigos(String usuarioId) {
        Usuario usuario = obtenerUsuario(usuarioId);
        
        ListaEnlazada<Integer> indicesRecomendados = bd.getGrafoConexiones().recomendarAmigos(
            usuario.getIndiceGrafo()
        );
        
        ListaEnlazada<Usuario> recomendaciones = new ListaEnlazada<>();
        ListaEnlazada<String> idsUsuarios = bd.getUsuarios().keys();
        
        for (int i = 0; i < indicesRecomendados.tamanio(); i++) {
            int indice = indicesRecomendados.obtener(i);
            
            // Buscar el usuario con ese índice
            for (int j = 0; j < idsUsuarios.tamanio(); j++) {
                String userId = idsUsuarios.obtener(j);
                Usuario u = bd.getUsuarios().get(userId);
                if (u.getIndiceGrafo() == indice) {
                    recomendaciones.agregar(u);
                    break;
                }
            }
        }
        
        return recomendaciones;
    }
}