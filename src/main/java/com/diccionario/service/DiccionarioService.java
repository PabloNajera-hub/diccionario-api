package com.diccionario.service;

import com.diccionario.model.Palabra;
import java.util.List;

public interface DiccionarioService {

    Palabra guardar(Palabra palabra);

    Palabra actualizar(Palabra palabra);

    boolean eliminar(int id);

    Palabra buscarPorId(int id);

    Palabra buscarPorPalabra(String palabra);

    List<Palabra> buscarPorPrefijo(String prefijo, Integer limite, String ordenarPor, String orden);

    List<Palabra> buscarPorComodin(String patron, Integer limite, String ordenarPor, String orden);

    void importarCSV(String ruta);

    void exportarCSV(String ruta);
}