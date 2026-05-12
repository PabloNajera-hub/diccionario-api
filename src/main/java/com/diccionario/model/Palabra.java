package com.diccionario.model;


public class Palabra implements Comparable<Palabra> {

    private int id;
    private String palabra;
    private String significado;
    private int frecuencia;

    public Palabra() {}

    public Palabra(int id, String palabra, String significado, int frecuencia) {
        this.id = id;
        this.palabra = palabra;
        this.significado = significado;
        this.frecuencia = frecuencia;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPalabra() { return palabra; }
    public void setPalabra(String palabra) { this.palabra = palabra; }

    public String getSignificado() { return significado; }
    public void setSignificado(String significado) { this.significado = significado; }

    public int getFrecuencia() { return frecuencia; }
    public void setFrecuencia(int frecuencia) { this.frecuencia = frecuencia; }

    @Override
    public int compareTo(Palabra otra) {
        return this.palabra.compareToIgnoreCase(otra.palabra);
    }

    @Override
    public String toString() {
        return "Palabra{id=" + id + ", palabra='" + palabra + "', frecuencia=" + frecuencia + "}";
    }
}