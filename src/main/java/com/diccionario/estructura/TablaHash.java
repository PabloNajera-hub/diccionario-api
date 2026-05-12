package com.diccionario.estructura;

import java.util.*;


public class TablaHash<K, V> {

    private static class Entrada<K, V> {
        final K clave;
        V valor;
        Entrada<K, V> siguiente;

        Entrada(K clave, V valor) {
            this.clave = clave;
            this.valor = valor;
        }
    }

    private static final int CAPACIDAD_INICIAL = 16;
    private static final double FACTOR_CARGA_MAX = 0.75;

    @SuppressWarnings("unchecked")
    private Entrada<K, V>[] tabla = new Entrada[CAPACIDAD_INICIAL];
    private int tamanio = 0;
    private int capacidad = CAPACIDAD_INICIAL;

    private int indice(K clave) {
        return Math.abs(clave.hashCode() % capacidad);
    }

    public void poner(K clave, V valor) {
        if ((double) tamanio / capacidad >= FACTOR_CARGA_MAX) redimensionar();
        int idx = indice(clave);
        for (Entrada<K, V> e = tabla[idx]; e != null; e = e.siguiente) {
            if (e.clave.equals(clave)) { e.valor = valor; return; }
        }
        Entrada<K, V> nueva = new Entrada<>(clave, valor);
        nueva.siguiente = tabla[idx];
        tabla[idx] = nueva;
        tamanio++;
    }

    public V obtener(K clave) {
        for (Entrada<K, V> e = tabla[indice(clave)]; e != null; e = e.siguiente)
            if (e.clave.equals(clave)) return e.valor;
        return null;
    }

    public boolean eliminar(K clave) {
        int idx = indice(clave);
        Entrada<K, V> actual = tabla[idx], anterior = null;
        while (actual != null) {
            if (actual.clave.equals(clave)) {
                if (anterior == null) tabla[idx] = actual.siguiente;
                else anterior.siguiente = actual.siguiente;
                tamanio--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }

    public boolean contiene(K clave) { return obtener(clave) != null; }

    public int tamanio() { return tamanio; }

    public List<V> obtenerTodos() {
        List<V> todos = new ArrayList<>(tamanio);
        for (Entrada<K, V> cabeza : tabla)
            for (Entrada<K, V> e = cabeza; e != null; e = e.siguiente)
                todos.add(e.valor);
        return todos;
    }

    @SuppressWarnings("unchecked")
    private void redimensionar() {
        capacidad *= 2;
        Entrada<K, V>[] nueva = new Entrada[capacidad];
        for (Entrada<K, V> cabeza : tabla) {
            for (Entrada<K, V> e = cabeza; e != null; ) {
                Entrada<K, V> sig = e.siguiente;
                int idx = Math.abs(e.clave.hashCode() % capacidad);
                e.siguiente = nueva[idx];
                nueva[idx] = e;
                e = sig;
            }
        }
        tabla = nueva;
    }
}