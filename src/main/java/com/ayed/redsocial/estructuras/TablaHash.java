package com.ayed.redsocial.estructuras;

public class TablaHash<K, V> {
    
    private class Entrada {
        K clave;
        V valor;
        Entrada siguiente;
        
        Entrada(K clave, V valor) {
            this.clave = clave;
            this.valor = valor;
            this.siguiente = null;
        }
    }
    
    private Object[] tabla; // Cambiado de Entrada[] a Object[]
    private int capacidad;
    private int tamanio;
    
    public TablaHash(int capacidadInicial) {
        this.capacidad = capacidadInicial;
        this.tabla = new Object[capacidad]; // Sin genéricos
        this.tamanio = 0;
    }
    
    public TablaHash() {
        this(16);
    }
    
    // Función hash
    private int hash(K clave) {
        return Math.abs(clave.hashCode()) % capacidad;
    }
    
    // Insertar o actualizar
    public void put(K clave, V valor) {
        int indice = hash(clave);
        
        @SuppressWarnings("unchecked")
        Entrada actual = (Entrada) tabla[indice];
        
        // Buscar si ya existe la clave
        while (actual != null) {
            if (actual.clave.equals(clave)) {
                actual.valor = valor;
                return;
            }
            actual = actual.siguiente;
        }
        
        // Agregar nueva entrada al inicio de la lista
        Entrada nuevaEntrada = new Entrada(clave, valor);
        
        @SuppressWarnings("unchecked")
        Entrada temp = (Entrada) tabla[indice];
        nuevaEntrada.siguiente = temp;
        tabla[indice] = nuevaEntrada;
        tamanio++;
        
        // Redimensionar si el factor de carga es alto
        if (tamanio > capacidad * 0.75) {
            redimensionar();
        }
    }
    
    // Obtener valor por clave
    public V get(K clave) {
        int indice = hash(clave);
        
        @SuppressWarnings("unchecked")
        Entrada actual = (Entrada) tabla[indice];
        
        while (actual != null) {
            if (actual.clave.equals(clave)) {
                return actual.valor;
            }
            actual = actual.siguiente;
        }
        
        return null;
    }
    
    // Eliminar por clave
    public void remove(K clave) {
        int indice = hash(clave);
        
        @SuppressWarnings("unchecked")
        Entrada actual = (Entrada) tabla[indice];
        Entrada anterior = null;
        
        while (actual != null) {
            if (actual.clave.equals(clave)) {
                if (anterior == null) {
                    tabla[indice] = actual.siguiente;
                } else {
                    anterior.siguiente = actual.siguiente;
                }
                tamanio--;
                return;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
    }
    
    // Verificar si contiene una clave
    public boolean containsKey(K clave) {
        return get(clave) != null;
    }
    
    // Obtener todas las claves
    public ListaEnlazada<K> keys() {
        ListaEnlazada<K> claves = new ListaEnlazada<>();
        
        for (int i = 0; i < capacidad; i++) {
            @SuppressWarnings("unchecked")
            Entrada actual = (Entrada) tabla[i];
            
            while (actual != null) {
                claves.agregar(actual.clave);
                actual = actual.siguiente;
            }
        }
        
        return claves;
    }
    
    // Obtener todos los valores
    public ListaEnlazada<V> values() {
        ListaEnlazada<V> valores = new ListaEnlazada<>();
        
        for (int i = 0; i < capacidad; i++) {
            @SuppressWarnings("unchecked")
            Entrada actual = (Entrada) tabla[i];
            
            while (actual != null) {
                valores.agregar(actual.valor);
                actual = actual.siguiente;
            }
        }
        
        return valores;
    }
    
    // Redimensionar la tabla
    private void redimensionar() {
        int nuevaCapacidad = capacidad * 2;
        Object[] nuevaTabla = new Object[nuevaCapacidad]; // Sin genéricos
        
        // Rehash todas las entradas
        for (int i = 0; i < capacidad; i++) {
            @SuppressWarnings("unchecked")
            Entrada actual = (Entrada) tabla[i];
            
            while (actual != null) {
                Entrada siguiente = actual.siguiente;
                int nuevoIndice = Math.abs(actual.clave.hashCode()) % nuevaCapacidad;
                
                @SuppressWarnings("unchecked")
                Entrada temp = (Entrada) nuevaTabla[nuevoIndice];
                actual.siguiente = temp;
                nuevaTabla[nuevoIndice] = actual;
                
                actual = siguiente;
            }
        }
        
        tabla = nuevaTabla;
        capacidad = nuevaCapacidad;
    }
    
    public int tamanio() {
        return tamanio;
    }
    
    public boolean estaVacia() {
        return tamanio == 0;
    }
    
    public void limpiar() {
        for (int i = 0; i < capacidad; i++) {
            tabla[i] = null;
        }
        tamanio = 0;
    }
}