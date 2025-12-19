package com.ayed.redsocial.servicio;

import com.ayed.redsocial.estructuras.*;
import com.ayed.redsocial.modelo.*;
import java.time.LocalDateTime;

public class ReporteServicio {
    
    private BaseDatos bd;
    
    public ReporteServicio() {
        this.bd = BaseDatos.getInstancia();
    }
    
    // Reporte de usuarios registrados en un período
    public ListaEnlazada<Usuario> obtenerUsuariosPorPeriodo(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        ListaEnlazada<Usuario> todosUsuarios = bd.getUsuarios().values();
        ListaEnlazada<Usuario> usuariosPeriodo = new ListaEnlazada<>();
        
        for (int i = 0; i < todosUsuarios.tamanio(); i++) {
            Usuario usuario = todosUsuarios.obtener(i);
            LocalDateTime fechaRegistro = usuario.getFechaRegistro();
            
            if ((fechaRegistro.isEqual(fechaInicio) || fechaRegistro.isAfter(fechaInicio)) &&
                (fechaRegistro.isEqual(fechaFin) || fechaRegistro.isBefore(fechaFin))) {
                usuariosPeriodo.agregar(usuario);
            }
        }
        
        // Ordenar por fecha de registro (Insertion Sort)
        Usuario[] array = new Usuario[usuariosPeriodo.tamanio()];
        for (int i = 0; i < usuariosPeriodo.tamanio(); i++) {
            array[i] = usuariosPeriodo.obtener(i);
        }
        
        for (int i = 1; i < array.length; i++) {
            Usuario key = array[i];
            int j = i - 1;
            
            while (j >= 0 && array[j].getFechaRegistro().isAfter(key.getFechaRegistro())) {
                array[j + 1] = array[j];
                j = j - 1;
            }
            array[j + 1] = key;
        }
        
        ListaEnlazada<Usuario> usuariosOrdenados = new ListaEnlazada<>();
        for (int i = 0; i < array.length; i++) {
            usuariosOrdenados.agregar(array[i]);
        }
        
        return usuariosOrdenados;
    }
    
    // Sumario de usuarios por género y nacionalidad
    public class SumarioUsuarios {
        public TablaHash<String, Integer> porGenero;
        public TablaHash<String, Integer> porNacionalidad;
        public int totalUsuarios;
        
        public SumarioUsuarios() {
            this.porGenero = new TablaHash<>();
            this.porNacionalidad = new TablaHash<>();
            this.totalUsuarios = 0;
        }
    }
    
    public SumarioUsuarios obtenerSumarioUsuarios() {
        SumarioUsuarios sumario = new SumarioUsuarios();
        ListaEnlazada<Usuario> todosUsuarios = bd.getUsuarios().values();
        
        sumario.totalUsuarios = todosUsuarios.tamanio();
        
        for (int i = 0; i < todosUsuarios.tamanio(); i++) {
            Usuario usuario = todosUsuarios.obtener(i);
            
            // Contar por género
            String genero = usuario.getGenero();
            Integer countGenero = sumario.porGenero.get(genero);
            if (countGenero == null) {
                sumario.porGenero.put(genero, 1);
            } else {
                sumario.porGenero.put(genero, countGenero + 1);
            }
            
            // Contar por nacionalidad
            String nacionalidad = usuario.getNacionalidad();
            Integer countNacionalidad = sumario.porNacionalidad.get(nacionalidad);
            if (countNacionalidad == null) {
                sumario.porNacionalidad.put(nacionalidad, 1);
            } else {
                sumario.porNacionalidad.put(nacionalidad, countNacionalidad + 1);
            }
        }
        
        return sumario;
    }
    
    // Estadísticas generales
    public class EstadisticasGenerales {
        public int totalUsuarios;
        public int totalPublicaciones;
        public int totalComentarios;
        public double promedioComentariosPorPublicacion;
        public int totalConexiones;
        
        public EstadisticasGenerales() {
            this.totalUsuarios = 0;
            this.totalPublicaciones = 0;
            this.totalComentarios = 0;
            this.promedioComentariosPorPublicacion = 0.0;
            this.totalConexiones = 0;
        }
    }
    
    public EstadisticasGenerales obtenerEstadisticasGenerales() {
        EstadisticasGenerales stats = new EstadisticasGenerales();
        
        stats.totalUsuarios = bd.getUsuarios().tamanio();
        stats.totalPublicaciones = bd.getPublicaciones().tamanio();
        
        // Contar comentarios y conexiones
        ListaEnlazada<Publicacion> publicaciones = bd.getPublicaciones().values();
        int sumaComentarios = 0;
        
        for (int i = 0; i < publicaciones.tamanio(); i++) {
            Publicacion pub = publicaciones.obtener(i);
            sumaComentarios += pub.cantidadComentarios();
        }
        
        stats.totalComentarios = sumaComentarios;
        
        if (stats.totalPublicaciones > 0) {
            stats.promedioComentariosPorPublicacion = 
                (double) sumaComentarios / stats.totalPublicaciones;
        }
        
        // Contar conexiones
        ListaEnlazada<Usuario> usuarios = bd.getUsuarios().values();
        int sumaConexiones = 0;
        
        for (int i = 0; i < usuarios.tamanio(); i++) {
            Usuario usuario = usuarios.obtener(i);
            sumaConexiones += usuario.getSiguiendo().tamanio();
        }
        
        stats.totalConexiones = sumaConexiones;
        
        return stats;
    }
    
    // Usuarios más activos (con más publicaciones)
    public ListaEnlazada<Usuario> obtenerUsuariosMasActivos(int limite) {
        ListaEnlazada<Usuario> todosUsuarios = bd.getUsuarios().values();
        ListaEnlazada<Publicacion> todasPublicaciones = bd.getPublicaciones().values();
        
        // Contar publicaciones por usuario
        TablaHash<String, Integer> contadores = new TablaHash<>();
        
        for (int i = 0; i < todasPublicaciones.tamanio(); i++) {
            Publicacion pub = todasPublicaciones.obtener(i);
            String userId = pub.getUsuarioId();
            
            Integer count = contadores.get(userId);
            if (count == null) {
                contadores.put(userId, 1);
            } else {
                contadores.put(userId, count + 1);
            }
        }
        
        // Crear array de usuarios con sus contadores
        class UsuarioConContador {
            Usuario usuario;
            int cantidad;
            
            UsuarioConContador(Usuario u, int c) {
                this.usuario = u;
                this.cantidad = c;
            }
        }
        
        UsuarioConContador[] array = new UsuarioConContador[todosUsuarios.tamanio()];
        for (int i = 0; i < todosUsuarios.tamanio(); i++) {
            Usuario usuario = todosUsuarios.obtener(i);
            Integer count = contadores.get(usuario.getId());
            array[i] = new UsuarioConContador(usuario, count == null ? 0 : count);
        }
        
        // Ordenar descendente por cantidad
        for (int i = 0; i < array.length - 1; i++) {
            for (int j = 0; j < array.length - i - 1; j++) {
                if (array[j].cantidad < array[j + 1].cantidad) {
                    UsuarioConContador temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;
                }
            }
        }
        
        // Tomar los primeros 'limite'
        ListaEnlazada<Usuario> resultado = new ListaEnlazada<>();
        int max = Math.min(limite, array.length);
        for (int i = 0; i < max; i++) {
            resultado.agregar(array[i].usuario);
        }
        
        return resultado;
    }
}