package com.diccionario.controller;

import com.diccionario.model.Palabra;
import com.diccionario.service.DiccionarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api")
public class PalabraController {

    private final DiccionarioService service;

    public PalabraController(DiccionarioService service) {
        this.service = service;
    }



    @PostMapping("/palabra")
    public ResponseEntity<?> guardar(@RequestBody Palabra palabra) {
        try {
            return ResponseEntity.ok(service.guardar(palabra));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/palabra")
    public ResponseEntity<?> actualizar(@RequestBody Palabra palabra) {
        Palabra resultado = service.actualizar(palabra);
        if (resultado == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(resultado);
    }

    @DeleteMapping("/palabra/{id}")
    public ResponseEntity<?> eliminar(@PathVariable int id) {
        if (!service.eliminar(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Map.of("mensaje", "Palabra eliminada correctamente"));
    }


    @GetMapping("/palabra/{identificador}")
    public ResponseEntity<?> buscar(@PathVariable String identificador) {
        Palabra resultado;
        try {
            // Si es número, buscar por ID
            resultado = service.buscarPorId(Integer.parseInt(identificador));
        } catch (NumberFormatException e) {
            // Si no es número, buscar por coincidencia exacta
            resultado = service.buscarPorPalabra(identificador);
        }
        if (resultado == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(resultado);
    }


    @GetMapping("/prefijo/{prefijo}")
    public ResponseEntity<List<Palabra>> buscarPorPrefijo(
            @PathVariable String prefijo,
            @RequestParam(required = false) Integer limite,
            @RequestParam(defaultValue = "alfabeto") String ordenarPor,
            @RequestParam(defaultValue = "asc") String orden) {
        return ResponseEntity.ok(service.buscarPorPrefijo(prefijo, limite, ordenarPor, orden));
    }


    @GetMapping("/comodin/{patron:.+}")
    public ResponseEntity<List<Palabra>> buscarPorComodin(
            @PathVariable String patron,
            @RequestParam(required = false) Integer limite,
            @RequestParam(defaultValue = "alfabeto") String ordenarPor,
            @RequestParam(defaultValue = "asc") String orden) {
        return ResponseEntity.ok(service.buscarPorComodin(patron, limite, ordenarPor, orden));
    }


    @GetMapping("/exportar")
    public ResponseEntity<?> exportar(
            @RequestParam(defaultValue = "diccionario.csv") String ruta) {
        service.exportarCSV(ruta);
        return ResponseEntity.ok(Map.of("mensaje", "Diccionario exportado a " + ruta));
    }

    @PostMapping("/importar")
    public ResponseEntity<?> importar(
            @RequestParam(defaultValue = "diccionario.csv") String ruta) {
        service.importarCSV(ruta);
        return ResponseEntity.ok(Map.of("mensaje", "Diccionario importado desde " + ruta));
    }
}