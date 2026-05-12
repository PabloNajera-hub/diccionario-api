package com.diccionario.service;

import com.diccionario.estructura.ColaPrioridad;
import com.diccionario.estructura.TablaHash;
import com.diccionario.estructura.Trie;
import com.diccionario.model.Palabra;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;

@Service
public class DiccionarioServiceImpl implements DiccionarioService {

    @Value("${diccionario.csv.ruta:diccionario.csv}")
    private String csvRuta;

    private final Trie<Palabra> trie = new Trie<>();
    private final TablaHash<Integer, Palabra> tablaPorId = new TablaHash<>();
    private final TablaHash<String, Palabra> tablaPorPalabra = new TablaHash<>();
    private int contadorId = 1;

    @PostConstruct
    public void cargar() {
        importarCSV(csvRuta);
    }

    @PreDestroy
    public void guardarAlApagar() {
        exportarCSV(csvRuta);
    }

    @Override
    public Palabra guardar(Palabra nueva) {
        String clave = nueva.getPalabra().toLowerCase();
        if (tablaPorPalabra.contiene(clave))
            throw new IllegalArgumentException("La palabra ya existe: " + nueva.getPalabra());

        nueva.setId(contadorId++);
        nueva.setFrecuencia(1);

        tablaPorId.poner(nueva.getId(), nueva);
        tablaPorPalabra.poner(clave, nueva);
        trie.insertar(clave, nueva);
        exportarCSV(csvRuta);
        return nueva;
    }

    @Override
    public Palabra actualizar(Palabra actualizada) {
        Palabra existente = tablaPorId.obtener(actualizada.getId());
        if (existente == null) return null;

        String claveVieja = existente.getPalabra().toLowerCase();
        String claveNueva = actualizada.getPalabra().toLowerCase();

        // Si cambió la palabra, actualizar índices de búsqueda
        if (!claveVieja.equals(claveNueva)) {
            tablaPorPalabra.eliminar(claveVieja);
            trie.eliminar(claveVieja);
            tablaPorPalabra.poner(claveNueva, existente);
            trie.insertar(claveNueva, existente);
        }

        // Actualizar en el objeto (mismo referencia en tablaPorId y Trie)
        existente.setPalabra(actualizada.getPalabra());
        existente.setSignificado(actualizada.getSignificado());
        existente.setFrecuencia(actualizada.getFrecuencia());

        exportarCSV(csvRuta);
        return existente;
    }

    @Override
    public boolean eliminar(int id) {
        Palabra existente = tablaPorId.obtener(id);
        if (existente == null) return false;

        String clave = existente.getPalabra().toLowerCase();
        tablaPorId.eliminar(id);
        tablaPorPalabra.eliminar(clave);
        trie.eliminar(clave);
        exportarCSV(csvRuta);
        return true;
    }

    @Override
    public Palabra buscarPorId(int id) {
        Palabra p = tablaPorId.obtener(id);
        if (p != null) {
            p.setFrecuencia(p.getFrecuencia() + 1);
            exportarCSV(csvRuta); // persiste el contador actualizado
        }
        return p;
    }

    @Override
    public Palabra buscarPorPalabra(String palabra) {
        Palabra p = tablaPorPalabra.obtener(palabra.toLowerCase());
        if (p != null) {
            p.setFrecuencia(p.getFrecuencia() + 1);
            exportarCSV(csvRuta); // persiste el contador actualizado
        }
        return p;
    }

    @Override
    public List<Palabra> buscarPorPrefijo(String prefijo, Integer limite, String ordenarPor, String orden) {
        List<Palabra> resultados = trie.buscarPorPrefijo(prefijo.toLowerCase());
        return ordenarYLimitar(resultados, limite, ordenarPor, orden);
    }

    @Override
    public List<Palabra> buscarPorComodin(String patron, Integer limite, String ordenarPor, String orden) {
        List<Palabra> resultados = trie.buscarPorComodin(patron.toLowerCase());
        return ordenarYLimitar(resultados, limite, ordenarPor, orden);
    }


    private List<Palabra> ordenarYLimitar(List<Palabra> fuente, Integer limite,
                                           String ordenarPor, String orden) {
        boolean porFrecuencia = "frecuencia".equalsIgnoreCase(ordenarPor);
        boolean descendente   = "desc".equalsIgnoreCase(orden);

        final ColaPrioridad<Palabra> cola;
        if (!porFrecuencia && !descendente) {

            cola = new ColaPrioridad<>();
        } else {

            Comparator<Palabra> comp = porFrecuencia
                    ? Comparator.comparingInt(Palabra::getFrecuencia)
                    : Comparator.naturalOrder();
            if (descendente) comp = comp.reversed();
            cola = new ColaPrioridad<>(comp);
        }

        fuente.forEach(cola::agregar);

        int total = (limite != null && limite > 0) ? Math.min(limite, cola.tamanio()) : cola.tamanio();
        List<Palabra> resultado = new ArrayList<>(total);
        for (int i = 0; i < total; i++) resultado.add(cola.extraer());
        return resultado;
    }


    @Override
    public void importarCSV(String ruta) {
        File archivo = new File(ruta);
        if (!archivo.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            br.readLine();
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = parsearLineaCSV(linea);
                if (partes.length < 4) continue;
                try {
                    int id = Integer.parseInt(partes[0].trim());
                    String palabra = partes[1].trim();
                    String significado = partes[2].trim();
                    int frecuencia = Integer.parseInt(partes[3].trim());
                    Palabra p = new Palabra(id, palabra, significado, frecuencia);
                    String clave = palabra.toLowerCase();
                    tablaPorId.poner(id, p);
                    tablaPorPalabra.poner(clave, p);
                    trie.insertar(clave, p);
                    if (id >= contadorId) contadorId = id + 1;
                } catch (NumberFormatException ignored) {}
            }
        } catch (IOException ignored) {}
    }

    @Override
    public void exportarCSV(String ruta) {
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(ruta)))) {
            pw.println("id,palabra,significado,frecuencia");
            for (Palabra p : tablaPorId.obtenerTodos()) {
                pw.printf("%d,%s,%s,%d%n",
                        p.getId(),
                        escaparCSV(p.getPalabra()),
                        escaparCSV(p.getSignificado() != null ? p.getSignificado() : ""),
                        p.getFrecuencia());
            }
        } catch (IOException ignored) {}
    }

    private String escaparCSV(String campo) {
        if (campo == null) return "";
        if (campo.contains(",") || campo.contains("\"") || campo.contains("\n"))
            return "\"" + campo.replace("\"", "\"\"") + "\"";
        return campo;
    }

    private String[] parsearLineaCSV(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean enCamillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                if (enCamillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++;
                } else enCamillas = !enCamillas;
            } else if (c == ',' && !enCamillas) {
                campos.add(sb.toString());
                sb.setLength(0);
            } else sb.append(c);
        }
        campos.add(sb.toString());
        return campos.toArray(new String[0]);
    }
}