package org.example.proyecto_2.controlador;
import org.example.proyecto_2.estructuras.ColaPrioridad;
import org.example.proyecto_2.model.Comparadores;
import org.example.proyecto_2.model.Palabra;
import org.example.proyecto_2.servicio.Diccionario;
import org.example.proyecto_2.persistence.csvService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Comparator;
import static org.example.proyecto_2.persistence.csvService.*;

/**
 * @PostMapping para POST, @PutMapping para PUT, @DeleteMapping para DELETE, @GetMapping para GET.
 * Los parámetros se capturas con @RequestParam y el body con @RequestBody
 * 200 si todo bien, 404 si no existe, 409 si ya existe.
 */

@RestController
@RequestMapping("/palabra")
public class controlador {
    private final Diccionario servicio;
    private final csvService csvService;

    // Spring inyecta el DictionaryService automáticamente
    public controlador(Diccionario servicio, csvService csvService) {
        this.servicio = servicio;
        this.csvService = csvService;
    }

    // POST — Insertar nueva palabra
    @PostMapping
    public ResponseEntity<Palabra> insertar(@RequestBody PalabraRequest request) {
        Palabra creada = servicio.insertar(request.getPalabra(), request.getSignificado());
        if (creada == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        csvService.exportar();
        return ResponseEntity.ok(creada);
    }

    // PUT — Actualizar palabra existente
    @PutMapping
    public ResponseEntity<Palabra> actualizar(@RequestBody PalabraUpdateRequest request) {
        Palabra actualizada = servicio.actualizar(
                request.getId(),
                request.getPalabra(),
                request.getSignificado(),
                request.getFrecuencia()
        );
        if (actualizada == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        csvService.exportar();
        return ResponseEntity.ok(actualizada);
    }

    // DELETE — Eliminar palabra por ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        boolean eliminado = servicio.eliminar(id);
        if (!eliminado) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        csvService.exportar();
        return ResponseEntity.ok().build();
    }

    // GET — Buscar por ID
    @GetMapping("/id/{id}")
    public ResponseEntity<Palabra> buscarPorId(@PathVariable int id) {
        Palabra encontrada = servicio.buscarPorId(id);
        if (encontrada == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(encontrada);
    }

    // GET — Buscar por coincidencia exacta
    @GetMapping("/{texto}")
    public ResponseEntity<Palabra> buscarPorNombre(@PathVariable String texto) {
        Palabra encontrada = servicio.buscarPorNombre(texto);
        if (encontrada == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(encontrada);
    }

    // GET — Buscar por prefijo
    @GetMapping("/prefijo/{prefijo}")
    public ResponseEntity<List<Palabra>> buscarPorPrefijo(
            @PathVariable String prefijo,
            @RequestParam(defaultValue = "-1") int limite,
            @RequestParam(defaultValue = "alfabeto") String ordenarPor,
            @RequestParam(defaultValue = "asc") String orden) {

        List<Palabra> resultados = servicio.buscarPorPrefijo(
                prefijo, limite, ordenarPor, orden
        );
        return ResponseEntity.ok(resultados);
    }

    // GET — Buscar por comodín
    @GetMapping("/comodin/{patron}")
    public ResponseEntity<List<Palabra>> buscarPorComodin(
            @PathVariable String patron,
            @RequestParam(defaultValue = "-1") int limite,
            @RequestParam(defaultValue = "alfabeto") String ordenarPor,
            @RequestParam(defaultValue = "asc") String orden) {

        List<Palabra> resultados = servicio.buscarPorComodin(
                patron, limite, ordenarPor, orden
        );
        return ResponseEntity.ok(resultados);
    }

    //Retorna todas las palabras del diccionario ordenadas.
    @GetMapping
    public ResponseEntity<List<Palabra>> obtenerTodas(
            @RequestParam(defaultValue = "alfabeto") String ordenarPor,
            @RequestParam(defaultValue = "asc") String orden) {

        List<Palabra> todas = servicio.obtenerTodas();
        Comparator<Palabra> comparator = Comparadores.seleccionar(ordenarPor, orden);
        ColaPrioridad<Palabra> heap = new ColaPrioridad<>(comparator);

        for (Palabra p : todas) {
            heap.insertar(p);
        }

        List<Palabra> resultado = heap.obtenerTopK(-1);
        return ResponseEntity.ok(resultado);
    }

    // Clases internas para los Request Body
    public static class PalabraRequest {
        private String palabra;
        private String significado;

        public String getPalabra()            { return palabra; }
        public void setPalabra(String p)      { this.palabra = p; }
        public String getSignificado()        { return significado; }
        public void setSignificado(String s)  { this.significado = s; }
    }

    //Body del PUT — necesita id, palabra, significado y frecuencia.
    public static class PalabraUpdateRequest {
        private int id;
        private String palabra;
        private String significado;
        private int frecuencia;

        public int getId()                    { return id; }
        public void setId(int id)             { this.id = id; }
        public String getPalabra()            { return palabra; }
        public void setPalabra(String p)      { this.palabra = p; }
        public String getSignificado()        { return significado; }
        public void setSignificado(String s)  { this.significado = s; }
        public int getFrecuencia()            { return frecuencia; }
        public void setFrecuencia(int f)      { this.frecuencia = f; }
    }
}
