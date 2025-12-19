package com.ayed.redsocial.recursos;

import com.ayed.redsocial.modelo.Publicacion;
import com.ayed.redsocial.modelo.Comentario;
import com.ayed.redsocial.servicio.PublicacionServicio;
import com.ayed.redsocial.estructuras.ListaEnlazada;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/publicaciones")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PublicacionRecurso {
    
    private PublicacionServicio publicacionServicio;
    
    public PublicacionRecurso() {
        this.publicacionServicio = new PublicacionServicio();
    }
    
    // GET /publicaciones - Obtener todas las publicaciones
    @GET
    public Response obtenerTodas() {
        try {
            ListaEnlazada<Publicacion> publicaciones = publicacionServicio.obtenerTodasPublicaciones();
            return Response.ok(publicaciones.aArray()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /publicaciones/{id} - Obtener publicación por ID
    @GET
    @Path("/{id}")
    public Response obtenerPorId(@PathParam("id") String id) {
        try {
            Publicacion publicacion = publicacionServicio.obtenerPublicacion(id);
            return Response.ok(publicacion).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /publicaciones/usuario/{usuarioId} - Obtener publicaciones de un usuario
    @GET
    @Path("/usuario/{usuarioId}")
    public Response obtenerPorUsuario(@PathParam("usuarioId") String usuarioId) {
        try {
            ListaEnlazada<Publicacion> publicaciones = publicacionServicio.obtenerPublicacionesUsuario(usuarioId);
            return Response.ok(publicaciones.aArray()).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // POST /publicaciones - Crear nueva publicación
    @POST
    public Response crear(PublicacionRequest request) {
        try {
            if (request.usuarioId == null || request.contenido == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                              .entity(new ErrorResponse("usuarioId y contenido son obligatorios")).build();
            }
            
            Publicacion publicacion = publicacionServicio.crearPublicacion(
                request.usuarioId,
                request.contenido
            );
            
            return Response.status(Response.Status.CREATED).entity(publicacion).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // PUT /publicaciones/{id} - Actualizar publicación
    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") String id, PublicacionRequest request) {
        try {
            Publicacion publicacion = publicacionServicio.actualizarPublicacion(
                id,
                request.contenido
            );
            return Response.ok(publicacion).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // DELETE /publicaciones/{id} - Eliminar publicación
    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") String id) {
        try {
            publicacionServicio.eliminarPublicacion(id);
            return Response.ok(new MensajeResponse("Publicación eliminada exitosamente")).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // POST /publicaciones/{id}/comentarios - Agregar comentario
    @POST
    @Path("/{id}/comentarios")
    public Response agregarComentario(@PathParam("id") String id, ComentarioRequest request) {
        try {
            if (request.usuarioId == null || request.contenido == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                              .entity(new ErrorResponse("usuarioId y contenido son obligatorios")).build();
            }
            
            Comentario comentario = publicacionServicio.agregarComentario(
                id,
                request.usuarioId,
                request.contenido
            );
            
            return Response.status(Response.Status.CREATED).entity(comentario).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /publicaciones/{id}/comentarios - Obtener comentarios de una publicación
    @GET
    @Path("/{id}/comentarios")
    public Response obtenerComentarios(@PathParam("id") String id) {
        try {
            ListaEnlazada<Comentario> comentarios = publicacionServicio.obtenerComentarios(id);
            return Response.ok(comentarios.aArray()).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /publicaciones/top10 - Obtener top 10 publicaciones con más comentarios
    @GET
    @Path("/top10")
    public Response obtenerTop10() {
        try {
            ListaEnlazada<Publicacion> top10 = publicacionServicio.obtenerTop10Publicaciones();
            return Response.ok(top10.aArray()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // Clases auxiliares para Request/Response
    public static class PublicacionRequest {
        public String usuarioId;
        public String contenido;
    }
    
    public static class ComentarioRequest {
        public String usuarioId;
        public String contenido;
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