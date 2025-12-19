package com.ayed.redsocial.recursos;

import com.ayed.redsocial.modelo.Usuario;
import com.ayed.redsocial.servicio.UsuarioServicio;
import com.ayed.redsocial.estructuras.ListaEnlazada;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioRecurso {
    
    private UsuarioServicio usuarioServicio;
    
    public UsuarioRecurso() {
        this.usuarioServicio = new UsuarioServicio();
    }
    
    // GET /usuarios - Obtener todos los usuarios
    @GET
    public Response obtenerTodos() {
        try {
            ListaEnlazada<Usuario> usuarios = usuarioServicio.obtenerTodosUsuarios();
            return Response.ok(usuarios.aArray()).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /usuarios/{id} - Obtener usuario por ID
    @GET
    @Path("/{id}")
    public Response obtenerPorId(@PathParam("id") String id) {
        try {
            Usuario usuario = usuarioServicio.obtenerUsuario(id);
            return Response.ok(usuario).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // POST /usuarios - Crear nuevo usuario
    @POST
    public Response crear(UsuarioRequest request) {
        try {
            if (request.nombre == null || request.email == null || request.password == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                              .entity(new ErrorResponse("Nombre, email y password son obligatorios")).build();
            }
            
            Usuario usuario = usuarioServicio.crearUsuario(
                request.nombre,
                request.email,
                request.password,
                request.genero != null ? request.genero : "No especificado",
                request.nacionalidad != null ? request.nacionalidad : "No especificado"
            );
            
            return Response.status(Response.Status.CREATED).entity(usuario).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // PUT /usuarios/{id} - Actualizar usuario
    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") String id, UsuarioRequest request) {
        try {
            Usuario usuario = usuarioServicio.actualizarUsuario(
                id,
                request.nombre,
                request.genero,
                request.nacionalidad
            );
            return Response.ok(usuario).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // DELETE /usuarios/{id} - Eliminar usuario
    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") String id) {
        try {
            usuarioServicio.eliminarUsuario(id);
            return Response.ok(new MensajeResponse("Usuario eliminado exitosamente")).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // POST /usuarios/{id}/seguir/{idSeguir} - Seguir a otro usuario
    @POST
    @Path("/{id}/seguir/{idSeguir}")
    public Response seguir(@PathParam("id") String id, @PathParam("idSeguir") String idSeguir) {
        try {
            usuarioServicio.seguirUsuario(id, idSeguir);
            return Response.ok(new MensajeResponse("Ahora sigues a este usuario")).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // DELETE /usuarios/{id}/seguir/{idSeguir} - Dejar de seguir
    @DELETE
    @Path("/{id}/seguir/{idSeguir}")
    public Response dejarDeSeguir(@PathParam("id") String id, @PathParam("idSeguir") String idSeguir) {
        try {
            usuarioServicio.dejarDeSeguir(id, idSeguir);
            return Response.ok(new MensajeResponse("Dejaste de seguir a este usuario")).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /usuarios/{id}/seguidores - Obtener seguidores
    @GET
    @Path("/{id}/seguidores")
    public Response obtenerSeguidores(@PathParam("id") String id) {
        try {
            ListaEnlazada<Usuario> seguidores = usuarioServicio.obtenerSeguidores(id);
            return Response.ok(seguidores.aArray()).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /usuarios/{id}/siguiendo - Obtener usuarios que sigue
    @GET
    @Path("/{id}/siguiendo")
    public Response obtenerSiguiendo(@PathParam("id") String id) {
        try {
            ListaEnlazada<Usuario> siguiendo = usuarioServicio.obtenerSiguiendo(id);
            return Response.ok(siguiendo.aArray()).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /usuarios/{id}/amigos-comun/{id2} - Buscar amigos en común
    @GET
    @Path("/{id}/amigos-comun/{id2}")
    public Response buscarAmigosEnComun(@PathParam("id") String id, @PathParam("id2") String id2) {
        try {
            ListaEnlazada<Usuario> amigosComunes = usuarioServicio.buscarAmigosEnComun(id, id2);
            return Response.ok(amigosComunes.aArray()).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // GET /usuarios/{id}/recomendaciones - Obtener recomendaciones de amigos
    @GET
    @Path("/{id}/recomendaciones")
    public Response obtenerRecomendaciones(@PathParam("id") String id) {
        try {
            ListaEnlazada<Usuario> recomendaciones = usuarioServicio.recomendarAmigos(id);
            return Response.ok(recomendaciones.aArray()).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND)
                          .entity(new ErrorResponse(e.getMessage())).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(new ErrorResponse(e.getMessage())).build();
        }
    }
    
    // Clases auxiliares para Request/Response
    public static class UsuarioRequest {
        public String nombre;
        public String email;
        public String password;
        public String genero;
        public String nacionalidad;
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