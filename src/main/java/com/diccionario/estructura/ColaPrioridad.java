package com.diccionario.estructura;

import java.util.Arrays;
import java.util.Comparator;


public class ColaPrioridad<T> {

    private Object[] heap;
    private int tamanio;
    private int capacidad;
    private final Comparator<T> comparador;


    public ColaPrioridad() {
        this((Comparator<T>) Comparator.naturalOrder());
    }


    public ColaPrioridad(Comparator<T> comparador) {
        this.comparador = comparador;
        this.capacidad = 16;
        this.heap = new Object[capacidad];
        this.tamanio = 0;
    }

    public void agregar(T elemento) {
        if (tamanio == capacidad) {
            capacidad *= 2;
            heap = Arrays.copyOf(heap, capacidad);
        }
        heap[tamanio] = elemento;
        subirBurbuja(tamanio++);
    }


    public T extraer() {
        if (tamanio == 0) return null;
        T raiz = (T) heap[0];
        heap[0] = heap[--tamanio];
        heap[tamanio] = null;
        if (tamanio > 0) bajarBurbuja(0);
        return raiz;
    }

    public T ver() { return tamanio > 0 ? (T) heap[0] : null; }

    public int tamanio() { return tamanio; }

    public boolean estaVacia() { return tamanio == 0; }

    @SuppressWarnings("unchecked")
    private void subirBurbuja(int i) {
        while (i > 0) {
            int padre = (i - 1) / 2;
            if (comparador.compare((T) heap[i], (T) heap[padre]) < 0) {
                intercambiar(i, padre);
                i = padre;
            } else break;
        }
    }

    @SuppressWarnings("unchecked")
    private void bajarBurbuja(int i) {
        while (true) {
            int izq = 2 * i + 1, der = 2 * i + 2, min = i;
            if (izq < tamanio && comparador.compare((T) heap[izq], (T) heap[min]) < 0) min = izq;
            if (der < tamanio && comparador.compare((T) heap[der], (T) heap[min]) < 0) min = der;
            if (min == i) break;
            intercambiar(i, min);
            i = min;
        }
    }

    private void intercambiar(int i, int j) {
        Object tmp = heap[i];
        heap[i] = heap[j];
        heap[j] = tmp;
    }
}