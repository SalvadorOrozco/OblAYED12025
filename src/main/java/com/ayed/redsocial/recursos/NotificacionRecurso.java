package com.ayed.redsocial.recursos;

import com.ayed.redsocial.modelo.Notificacion;
import com.ayed.redsocial.servicio.NotificacionServicio;
import com.ayed.redsocial.estructuras.ListaEnlazada;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/notificaciones")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NotificacionRecurso {
    
    private NotificacionServicio notificacionServicio;
    
    public NotificacionRecurso() {
        this.notificacionServicio = new NotificacionServicio();
    }
    
    // GET /notificaciones/usuario/{usuarioId} - Obtener todas las notificaciones
    @GET
    @Path("/usuario/{usuarioId}")
    public Response obtenerNotificaciones(@PathParam("usuarioId") String usuarioId) {
        try {
            ListaEnlazada<Notificacion> notificaciones = notificacionServicio.obtenerNotificaciones(usuarioId);
            return Response.ok(notificaciones.toList()).build(); // Cambio aquí
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
   // GET /notificaciones/usuario/{usuarioId}/no-leidas - Obtener notificaciones no leídas
    @GET
    @Path("/usuario/{usuarioId}/no-leidas")
    public Response obtenerNoLeidas(@PathParam("usuarioId") String usuarioId) {
        try {
            ListaEnlazada<Notificacion> notificaciones = notificacionServicio.obtenerNotificacionesNoLeidas(usuarioId);
            return Response.ok(notificaciones.toList()).build(); // Cambio aquí
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /notificaciones/usuario/{usuarioId}/contador - Contar notificaciones no leídas
    @GET
    @Path("/usuario/{usuarioId}/contador")
    public Response contarNoLeidas(@PathParam("usuarioId") String usuarioId) {
        try {
            int cantidad = notificacionServicio.contarNoLeidas(usuarioId);
            return Response.ok(new ContadorResponse(cantidad)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // PUT /notificaciones/{notificacionId}/marcar-leida - Marcar notificación como leída
    @PUT
    @Path("/{notificacionId}/marcar-leida")
    public Response marcarComoLeida(@PathParam("notificacionId") String notificacionId, UsuarioIdRequest request) {
        try {
            if (request.usuarioId == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                              .entity(new ErrorResponse("usuarioId es obligatorio")).build();
            }
            
            notificacionServicio.marcarComoLeida(request.usuarioId, notificacionId);
            return Response.ok(new MensajeResponse("Notificación marcada como leída")).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // PUT /notificaciones/usuario/{usuarioId}/marcar-todas-leidas - Marcar todas como leídas
    @PUT
    @Path("/usuario/{usuarioId}/marcar-todas-leidas")
    public Response marcarTodasComoLeidas(@PathParam("usuarioId") String usuarioId) {
        try {
            notificacionServicio.marcarTodasComoLeidas(usuarioId);
            return Response.ok(new MensajeResponse("Todas las notificaciones marcadas como leídas")).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // DELETE /notificaciones/usuario/{usuarioId} - Limpiar notificaciones
    @DELETE
    @Path("/usuario/{usuarioId}")
    public Response limpiarNotificaciones(@PathParam("usuarioId") String usuarioId) {
        try {
            notificacionServicio.limpiarNotificaciones(usuarioId);
            return Response.ok(new MensajeResponse("Notificaciones limpiadas exitosamente")).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // Clases auxiliares para Request/Response
    public static class UsuarioIdRequest {
        public String usuarioId;
    }
    
    public static class ContadorResponse {
        public int cantidad;
        
        public ContadorResponse(int cantidad) {
            this.cantidad = cantidad;
        }
    }
    
    public static class ErrorResponse {
        public String error;
        
        public ErrorResponse(String error) {
            this.error = error;
        }
    }
    
    public static class MensajeResponse {
        public String mensaje;
        
        public MensajeResponse(String mensaje) {
            this.mensaje = mensaje;
        }
    }
}