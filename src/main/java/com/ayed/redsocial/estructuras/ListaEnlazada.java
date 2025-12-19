package com.ayed.redsocial.estructuras;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.ArrayList;
import java.util.List;

public class ListaEnlazada<T> {
    
    private class Nodo {
        T dato;
        Nodo siguiente;
        
        Nodo(T dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }
    
    private Nodo cabeza;
    private int tamanio;
    
    public ListaEnlazada() {
        this.cabeza = null;
        this.tamanio = 0;
    }
    
    // Agregar al final de la lista
    public void agregar(T dato) {
        Nodo nuevoNodo = new Nodo(dato);
        
        if (cabeza == null) {
            cabeza = nuevoNodo;
        } else {
            Nodo actual = cabeza;
            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }
            actual.siguiente = nuevoNodo;
        }
        tamanio++;
    }
    
    // Obtener elemento por índice
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamanio) {
            throw new IndexOutOfBoundsException("Índice fuera de rango");
        }
        
        Nodo actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }
    
    // Eliminar elemento por índice
    public void eliminar(int indice) {
        if (indice < 0 || indice >= tamanio) {
            throw new IndexOutOfBoundsException("Índice fuera de rango");
        }
        
        if (indice == 0) {
            cabeza = cabeza.siguiente;
        } else {
            Nodo actual = cabeza;
            for (int i = 0; i < indice - 1; i++) {
                actual = actual.siguiente;
            }
            actual.siguiente = actual.siguiente.siguiente;
        }
        tamanio--;
    }
    
    // Verificar si la lista contiene un elemento
    public boolean contiene(T dato) {
        Nodo actual = cabeza;
        while (actual != null) {
            if (actual.dato.equals(dato)) {
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }
    
    // Obtener el tamaño
    public int tamanio() {
        return tamanio;
    }
    
    // Verificar si está vacía
    public boolean estaVacia() {
        return tamanio == 0;
    }
    
    // Convertir a array (para uso interno)
    public T[] aArray() {
        @SuppressWarnings("unchecked")
        T[] array = (T[]) new Object[tamanio];
        Nodo actual = cabeza;
        int i = 0;
        while (actual != null) {
            array[i++] = actual.dato;
            actual = actual.siguiente;
        }
        return array;
    }
    
    // Convertir a List de Java (para Jackson)
    @JsonValue
    public List<T> toList() {
        List<T> list = new ArrayList<>();
        Nodo actual = cabeza;
        while (actual != null) {
            list.add(actual.dato);
            actual = actual.siguiente;
        }
        return list;
    }
    
    // Limpiar la lista
    public void limpiar() {
        cabeza = null;
        tamanio = 0;
    }
}
