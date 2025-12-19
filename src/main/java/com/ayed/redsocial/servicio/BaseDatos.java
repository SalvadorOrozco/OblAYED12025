package com.ayed.redsocial.servicio;

import com.ayed.redsocial.estructuras.*;
import com.ayed.redsocial.modelo.*;

public class BaseDatos {
    
    private static BaseDatos instancia;
    
    private TablaHash<String, Usuario> usuarios;
    private TablaHash<String, Publicacion> publicaciones;
    private TablaHash<String, Cola<Notificacion>> notificacionesPorUsuario;
    private Grafo grafoConexiones;
    private TablaHash<String, Integer> mapaUsuarioIndiceGrafo;
    
    private int contadorUsuarios;
    private int contadorPublicaciones;
    private int contadorComentarios;
    private int contadorNotificaciones;
    
    private BaseDatos() {
        this.usuarios = new TablaHash<>(100);
        this.publicaciones = new TablaHash<>(200);
        this.notificacionesPorUsuario = new TablaHash<>(100);
        this.grafoConexiones = new Grafo(100);
        this.mapaUsuarioIndiceGrafo = new TablaHash<>(100);
        this.contadorUsuarios = 1;
        this.contadorPublicaciones = 1;
        this.contadorComentarios = 1;
        this.contadorNotificaciones = 1;
        
        inicializarDatosPrueba();
    }
    
    public static BaseDatos getInstancia() {
        if (instancia == null) {
            instancia = new BaseDatos();
        }
        return instancia;
    }
    
    public TablaHash<String, Usuario> getUsuarios() {
        return usuarios;
    }
    
    public TablaHash<String, Publicacion> getPublicaciones() {
        return publicaciones;
    }
    
    public TablaHash<String, Cola<Notificacion>> getNotificacionesPorUsuario() {
        return notificacionesPorUsuario;
    }
    
    public Grafo getGrafoConexiones() {
        return grafoConexiones;
    }
    
    public TablaHash<String, Integer> getMapaUsuarioIndiceGrafo() {
        return mapaUsuarioIndiceGrafo;
    }
    
    public String generarIdUsuario() {
        return "USR" + String.format("%04d", contadorUsuarios++);
    }
    
    public String generarIdPublicacion() {
        return "PUB" + String.format("%04d", contadorPublicaciones++);
    }
    
    public String generarIdComentario() {
        return "COM" + String.format("%04d", contadorComentarios++);
    }
    
    public String generarIdNotificacion() {
        return "NOT" + String.format("%04d", contadorNotificaciones++);
    }
    
    private void inicializarDatosPrueba() {
        String[] nombres = {"Juan Perez", "Maria Garcia", "Carlos Lopez", "Ana Martinez", 
                           "Pedro Rodriguez", "Laura Fernandez", "Diego Gonzalez", 
                           "Sofia Sanchez", "Martin Torres", "Valentina Diaz"};
        String[] generos = {"Masculino", "Femenino", "Masculino", "Femenino", 
                           "Masculino", "Femenino", "Masculino", "Femenino", 
                           "Masculino", "Femenino"};
        String[] nacionalidades = {"Uruguay", "Argentina", "Uruguay", "Chile", 
                                  "Brasil", "Uruguay", "Argentina", "Uruguay", 
                                  "Paraguay", "Uruguay"};
        
        ListaEnlazada<String> idsUsuarios = new ListaEnlazada<>();
        
        for (int i = 0; i < 10; i++) {
            String id = generarIdUsuario();
            Usuario usuario = new Usuario(
                id,
                nombres[i],
                nombres[i].toLowerCase().replace(" ", ".") + "@universidad.edu",
                "password" + (i + 1),
                generos[i],
                nacionalidades[i]
            );
            
            int indiceGrafo = grafoConexiones.agregarVertice();
            usuario.setIndiceGrafo(indiceGrafo);
            mapaUsuarioIndiceGrafo.put(id, indiceGrafo);
            
            usuarios.put(id, usuario);
            idsUsuarios.agregar(id);
            
            notificacionesPorUsuario.put(id, new Cola<>());
        }
        
        for (int i = 0; i < idsUsuarios.tamanio(); i++) {
            String usuarioId = idsUsuarios.obtener(i);
            Usuario usuario = usuarios.get(usuarioId);
            
            int cantidadSeguir = 2 + (i % 3);
            for (int j = 1; j <= cantidadSeguir; j++) {
                int indiceSeguir = (i + j) % idsUsuarios.tamanio();
                if (indiceSeguir != i) {
                    String seguirId = idsUsuarios.obtener(indiceSeguir);
                    Usuario seguir = usuarios.get(seguirId);
                    
                    usuario.seguirUsuario(seguirId);
                    seguir.agregarSeguidor(usuarioId);
                    
                    grafoConexiones.agregarArista(usuario.getIndiceGrafo(), seguir.getIndiceGrafo());
                }
            }
        }
        
        String[] contenidos = {
            "Hola a todos! Primer dia en la universidad",
            "Estudiando para el examen de mañana",
            "Alguien quiere formar grupo de estudio?",
            "La clase de hoy estuvo muy interesante",
            "Recomendaciones de libros para leer?",
            "Termine mi proyecto final!",
            "Cafe en la cafeteria, alguien se suma?",
            "Nueva temporada de mi serie favorita",
            "Compartiendo apuntes de la clase",
            "Que tal el fin de semana?",
            "Preparando presentacion para el lunes",
            "Consejos para organizarse mejor?",
            "Gran partido ayer!",
            "Descubri esta playlist increible",
            "Alguien fue al evento de ayer?",
            "Buscando compañero de laboratorio",
            "Tips para el parcial de matematicas",
            "Nueva cafeteria cerca del campus",
            "Que hacer en vacaciones de invierno?",
            "Recomendaciones de peliculas",
            "Aprendiendo un nuevo lenguaje de programacion",
            "Resultados del torneo universitario",
            "Ideas para el proyecto grupal",
            "Alguien sabe donde esta la biblioteca?",
            "Ultimo dia de clases del semestre!"
        };
        
        for (int i = 0; i < 25; i++) {
            String pubId = generarIdPublicacion();
            String autorId = idsUsuarios.obtener(i % idsUsuarios.tamanio());
            
            Publicacion pub = new Publicacion(pubId, autorId, contenidos[i]);
            publicaciones.put(pubId, pub);
            
            int cantidadComentarios = 1 + (i % 3);
            for (int j = 0; j < cantidadComentarios; j++) {
                int indiceComentador = (i + j + 1) % idsUsuarios.tamanio();
                String comentadorId = idsUsuarios.obtener(indiceComentador);
                
                String comId = generarIdComentario();
                Comentario com = new Comentario(
                    comId,
                    comentadorId,
                    pubId,
                    "Comentario " + (j + 1) + " en esta publicacion"
                );
                
                pub.agregarComentario(com);
                
                String notId = generarIdNotificacion();
                Notificacion not = new Notificacion(
                    notId,
                    autorId,
                    comentadorId,
                    "COMENTARIO",
                    usuarios.get(comentadorId).getNombre() + " comento tu publicacion"
                );
                
                Cola<Notificacion> cola = notificacionesPorUsuario.get(autorId);
                cola.encolar(not);
            }
        }
    }
}