package com.ayed.redsocial.modelo;

import com.ayed.redsocial.estructuras.ListaEnlazada;
import java.time.LocalDateTime;

public class Usuario {
    
    private String id;
    private String nombre;
    private String email;
    private String password;
    private String genero;
    private String nacionalidad;
    private LocalDateTime fechaRegistro;
    private int indiceGrafo; // pa el grafo de conexione
    private ListaEnlazada<String> seguidores;
    private ListaEnlazada<String> siguiendo;
    
    public Usuario() {
        this.seguidores = new ListaEnlazada<>();
        this.siguiendo = new ListaEnlazada<>();
        this.fechaRegistro = LocalDateTime.now();
    }
    
    public Usuario(String id, String nombre, String email, String password, String genero, String nacionalidad) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.genero = genero;
        this.nacionalidad = nacionalidad;
        this.fechaRegistro = LocalDateTime.now();
        this.seguidores = new ListaEnlazada<>();
        this.siguiendo = new ListaEnlazada<>();
    }
    // Getters y Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getGenero() {
        return genero;
    }
    
    public void setGenero(String genero) {
        this.genero = genero;
    }
    
    public String getNacionalidad() {
        return nacionalidad;
    }
    
    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = nacionalidad;
    }
    
    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
    
    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
    
    public int getIndiceGrafo() {
        return indiceGrafo;
    }
    
    public void setIndiceGrafo(int indiceGrafo) {
        this.indiceGrafo = indiceGrafo;
    }
    
    public ListaEnlazada<String> getSeguidores() {
        return seguidores;
    }
    
    public void setSeguidores(ListaEnlazada<String> seguidores) {
        this.seguidores = seguidores;
    }
    
    public ListaEnlazada<String> getSiguiendo() {
        return siguiendo;
    }
    
    public void setSiguiendo(ListaEnlazada<String> siguiendo) {
        this.siguiendo = siguiendo;
    }
    
    // metodos auxiliares
    public void agregarSeguidor(String usuarioId) {
        if (!seguidores.contiene(usuarioId)) {
            seguidores.agregar(usuarioId);
        }
    }
    
    public void eliminarSeguidor(String usuarioId) {
        for (int i = 0; i < seguidores.tamanio(); i++) {
            if (seguidores.obtener(i).equals(usuarioId)) {
                seguidores.eliminar(i);
                return;
            }
        }
    }
    
    public void seguirUsuario(String usuarioId) {
        if (!siguiendo.contiene(usuarioId)) {
            siguiendo.agregar(usuarioId);
        }
    }
    
    public void dejarDeSeguir(String usuarioId) {
        for (int i = 0; i < siguiendo.tamanio(); i++) {
            if (siguiendo.obtener(i).equals(usuarioId)) {
                siguiendo.eliminar(i);
                return;
            }
        }
    }
}