package com.diccionario.estructura;

import java.util.*;


public class Trie<T> {

    private static class TrieNode<T> {
        final Map<Character, TrieNode<T>> hijos = new HashMap<>();
        T dato;
        boolean esFin;
    }

    private final TrieNode<T> raiz = new TrieNode<>();

    public void insertar(String clave, T dato) {
        TrieNode<T> nodo = raiz;
        for (char c : clave.toCharArray()) {
            nodo.hijos.putIfAbsent(c, new TrieNode<>());
            nodo = nodo.hijos.get(c);
        }
        nodo.esFin = true;
        nodo.dato = dato;
    }

    public T buscar(String clave) {
        TrieNode<T> nodo = raiz;
        for (char c : clave.toCharArray()) {
            if (!nodo.hijos.containsKey(c)) return null;
            nodo = nodo.hijos.get(c);
        }
        return nodo.esFin ? nodo.dato : null;
    }

    public boolean actualizar(String clave, T nuevoDato) {
        TrieNode<T> nodo = raiz;
        for (char c : clave.toCharArray()) {
            if (!nodo.hijos.containsKey(c)) return false;
            nodo = nodo.hijos.get(c);
        }
        if (!nodo.esFin) return false;
        nodo.dato = nuevoDato;
        return true;
    }

    public boolean eliminar(String clave) {
        return eliminarRecursivo(raiz, clave, 0);
    }

    private boolean eliminarRecursivo(TrieNode<T> nodo, String clave, int nivel) {
        if (nivel == clave.length()) {
            if (!nodo.esFin) return false;
            nodo.esFin = false;
            nodo.dato = null;
            return nodo.hijos.isEmpty();
        }
        char c = clave.charAt(nivel);
        TrieNode<T> hijo = nodo.hijos.get(c);
        if (hijo == null) return false;
        boolean debeEliminar = eliminarRecursivo(hijo, clave, nivel + 1);
        if (debeEliminar) {
            nodo.hijos.remove(c);
            return nodo.hijos.isEmpty() && !nodo.esFin;
        }
        return false;
    }

    public List<T> buscarPorPrefijo(String prefijo) {
        TrieNode<T> nodo = raiz;
        for (char c : prefijo.toCharArray()) {
            if (!nodo.hijos.containsKey(c)) return Collections.emptyList();
            nodo = nodo.hijos.get(c);
        }
        List<T> resultados = new ArrayList<>();
        recolectarTodos(nodo, resultados);
        return resultados;
    }

    private void recolectarTodos(TrieNode<T> nodo, List<T> resultados) {
        if (nodo.esFin) resultados.add(nodo.dato);
        for (TrieNode<T> hijo : nodo.hijos.values()) recolectarTodos(hijo, resultados);
    }

    public List<T> buscarPorComodin(String patron) {
        Set<T> resultados = new LinkedHashSet<>();
        buscarComodinRecursivo(raiz, patron, 0, resultados);
        return new ArrayList<>(resultados);
    }

    private void buscarComodinRecursivo(TrieNode<T> nodo, String patron, int idx, Set<T> resultados) {
        if (idx == patron.length()) {
            if (nodo.esFin) resultados.add(nodo.dato);
            return;
        }
        char c = patron.charAt(idx);
        if (c == '*') {
            // Coincide con cero caracteres (salta el *)
            buscarComodinRecursivo(nodo, patron, idx + 1, resultados);
            // Coincide con uno o más caracteres (avanza en el Trie, permanece en *)
            for (TrieNode<T> hijo : nodo.hijos.values())
                buscarComodinRecursivo(hijo, patron, idx, resultados);
        } else if (c == '?') {
            // Coincide con exactamente un carácter
            for (TrieNode<T> hijo : nodo.hijos.values())
                buscarComodinRecursivo(hijo, patron, idx + 1, resultados);
        } else {
            TrieNode<T> hijo = nodo.hijos.get(c);
            if (hijo != null) buscarComodinRecursivo(hijo, patron, idx + 1, resultados);
        }
    }
}