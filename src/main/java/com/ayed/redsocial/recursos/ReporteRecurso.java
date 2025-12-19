package com.ayed.redsocial.recursos;

import com.ayed.redsocial.modelo.Usuario;
import com.ayed.redsocial.servicio.ReporteServicio;
import com.ayed.redsocial.estructuras.ListaEnlazada;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Path("/reportes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReporteRecurso {
    
    private ReporteServicio reporteServicio;
    
    public ReporteRecurso() {
        this.reporteServicio = new ReporteServicio();
    }
    
    // GET /reportes/usuarios-periodo?inicio=2024-01-01T00:00:00&fin=2024-12-31T23:59:59
    // Obtener usuarios registrados en un período
    @GET
    @Path("/usuarios-periodo")
    public Response obtenerUsuariosPorPeriodo(
            @QueryParam("inicio") String inicioStr,
            @QueryParam("fin") String finStr) {
        try {
            if (inicioStr == null || finStr == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                              .entity(new ErrorResponse("Parámetros 'inicio' y 'fin' son obligatorios (formato: 2024-01-01T00:00:00)")).build();
            }
            
            DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            LocalDateTime inicio = LocalDateTime.parse(inicioStr, formatter);
            LocalDateTime fin = LocalDateTime.parse(finStr, formatter);
            
            ListaEnlazada<Usuario> usuarios = reporteServicio.obtenerUsuariosPorPeriodo(inicio, fin);
            return Response.ok(usuarios.aArray()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                          .entity(new ErrorResponse("Error al procesar fechas: " + e.getMessage())).build();
        }
    }
    
    // GET /reportes/sumario-usuarios - Sumario por género y nacionalidad
    @GET
    @Path("/sumario-usuarios")
    public Response obtenerSumarioUsuarios() {
        try {
            ReporteServicio.SumarioUsuarios sumario = reporteServicio.obtenerSumarioUsuarios();
            
            // Convertir a formato JSON amigable
            SumarioResponse response = new SumarioResponse();
            response.totalUsuarios = sumario.totalUsuarios;
            
            // Convertir género
            ListaEnlazada<String> generosKeys = sumario.porGenero.keys();
            response.porGenero = new GeneroNacionalidad[generosKeys.tamanio()];
            for (int i = 0; i < generosKeys.tamanio(); i++) {
                String key = generosKeys.obtener(i);
                response.porGenero[i] = new GeneroNacionalidad(key, sumario.porGenero.get(key));
            }
            
            // Convertir nacionalidad
            ListaEnlazada<String> nacionalidadesKeys = sumario.porNacionalidad.keys();
            response.porNacionalidad = new GeneroNacionalidad[nacionalidadesKeys.tamanio()];
            for (int i = 0; i < nacionalidadesKeys.tamanio(); i++) {
                String key = nacionalidadesKeys.obtener(i);
                response.porNacionalidad[i] = new GeneroNacionalidad(key, sumario.porNacionalidad.get(key));
            }
            
            return Response.ok(response).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /reportes/estadisticas-generales - Estadísticas generales
    @GET
    @Path("/estadisticas-generales")
    public Response obtenerEstadisticasGenerales() {
        try {
            ReporteServicio.EstadisticasGenerales stats = reporteServicio.obtenerEstadisticasGenerales();
            return Response.ok(stats).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /reportes/usuarios-activos?limite=10 - Usuarios más activos
    @GET
    @Path("/usuarios-activos")
    public Response obtenerUsuariosMasActivos(@QueryParam("limite") @DefaultValue("10") int limite) {
        try {
            if (limite <= 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                              .entity(new ErrorResponse("El límite debe ser mayor a 0")).build();
            }
            
            ListaEnlazada<Usuario> usuarios = reporteServicio.obtenerUsuariosMasActivos(limite);
            return Response.ok(usuarios.aArray()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // Clases auxiliares para Response
    public static class SumarioResponse {
        public int totalUsuarios;
        public GeneroNacionalidad[] porGenero;
        public GeneroNacionalidad[] porNacionalidad;
    }
    
    public static class GeneroNacionalidad {
        public String categoria;
        public int cantidad;
        
        public GeneroNacionalidad() {}
        
        public GeneroNacionalidad(String categoria, int cantidad) {
            this.categoria = categoria;
            this.cantidad = cantidad;
        }
    }
    
    public static class ErrorResponse {
        public String error;
        
        public ErrorResponse(String error) {
            this.error = error;
        }
    }
}