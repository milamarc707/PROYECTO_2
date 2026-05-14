package org.example.proyecto_2.servicio;
import org.example.proyecto_2.estructuras.TablaHash;
import org.example.proyecto_2.estructuras.ColaPrioridad;
import org.example.proyecto_2.estructuras.Trie;
import org.example.proyecto_2.model.Comparadores;
import org.example.proyecto_2.model.Palabra;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
/**
 * Servicio principal del diccionario.
 * Orquesta el Trie, la HashTable y el Heap.
 * - HashTable<String, Palabra>  → búsqueda por nombre exacto
 * - HashTable<Integer, Palabra> → búsqueda por ID
 * - Trie → prefijo y comodín
 * - PriorityHeap → ordenamiento y Top-K
 */
@Service

public class Diccionario {
    // Estructuras internas
    private final TablaHash<String, Palabra> tablaPorNombre;
    private final TablaHash<Integer, Palabra> tablaPorId;
    private final Trie trie;

    // Contador para asignar IDs secuenciales
    private int contadorId;

    // Constructor
    public Diccionario() {
        this.tablaPorNombre = new TablaHash<>();
        this.tablaPorId     = new TablaHash<>();
        this.trie           = new Trie();
        this.contadorId     = 1;
    }

    //INSERTAR
    //Inserta una nueva palabra en el diccionario
    //La agrega al Trie y a ambas HashTables
    public Palabra insertar(String texto, String significado) {
        String textoNormalizado = texto.toLowerCase().trim();

        // No permite duplicados
        if (tablaPorNombre.containsKey(textoNormalizado)) {
            return null;
        }

        Palabra nueva = new Palabra(contadorId++, textoNormalizado, significado);

        tablaPorNombre.put(nueva.getPalabra(), nueva);
        tablaPorId.put(nueva.getId(), nueva);
        trie.insertar(nueva);

        return nueva; //retorna la palabra con su ID asignado
    }

    //BUSCAR
    //Incrementa la frecuencia de uso cada vez que se consulta
    //usa la tabla Hash O(1)
    public Palabra buscarPorNombre(String texto) {
        Palabra p = tablaPorNombre.get(texto.toLowerCase().trim());
        if (p != null) p.incrementarFrecuencia();
        return p;
    }

    //búsqueda por ID
    public Palabra buscarPorId(int id) {
        Palabra p = tablaPorId.get(id);
        if (p != null) p.incrementarFrecuencia();
        return p;
    }

    //Búsqueda por prefijo autocompletar O(L+K)
    //se ordena con la cola
    public List<Palabra> buscarPorPrefijo(String prefijo, int limite,
                                          String ordenarPor, String orden) {
        List<Palabra> encontradas = trie.buscarPorPrefijo(
                prefijo.toLowerCase().trim()
        );
        return ordenarConCola(encontradas, limite, ordenarPor, orden);
    }

    //búsqueda por comodín, usa el Trie con backtracking
    //se ordena con la cola
    public List<Palabra> buscarPorComodin(String patron, int limite,
                                           String ordenarPor, String orden) {
        List<Palabra> encontradas = trie.buscarPorComodin(
                patron.toLowerCase().trim()
        );
        return ordenarConCola(encontradas, limite, ordenarPor, orden);
    }


    // ACTUALIZAR
    //Actualiza una palabra existente buscándola por ID.
    //Maneja el caso donde el texto de la palabra cambia
    //elimina la clave vieja en la HashTable y la reinserta
    public Palabra actualizar(int id, String nuevoTexto,
                              String nuevoSignif, int nuevaFrecuencia) {
        Palabra existente = tablaPorId.get(id);
        if (existente == null) return null;

        String textoViejo  = existente.getPalabra();
        String textoNuevo  = nuevoTexto.toLowerCase().trim();

        // Si el texto cambia, verificar que el nuevo no exista ya
        if (!textoViejo.equals(textoNuevo)
                && tablaPorNombre.containsKey(textoNuevo)) {
            return null;
        }

        // Actualizar los campos
        existente.setPalabra(textoNuevo);
        existente.setSignificado(nuevoSignif);
        existente.setFrecuencia(nuevaFrecuencia);

        // Si el texto cambió, actualizar la clave en tablaPorNombre
        if (!textoViejo.equals(textoNuevo)) {
            tablaPorNombre.remove(textoViejo);
            tablaPorNombre.put(textoNuevo, existente);
        }

        // Actualizar el Trie
        trie.actualizar(textoViejo, existente);

        return existente;
    }

    // ELIMINAR
    //Elimina una palabra del diccionario por ID
    //la quita del trie y de las dos tablas hash
    public boolean eliminar(int id) {
        Palabra existente = tablaPorId.get(id);
        if (existente == null) return false;

        tablaPorId.remove(id);
        tablaPorNombre.remove(existente.getPalabra());
        trie.eliminar(existente.getPalabra());

        return true;
    }

    //ORDENAR CON COLA
    //Toma una lista de palabras, las mete en el Heap con el
    //comparator correcto y extrae los primeros K elementos
    //Aquí es donde el Heap y los Comparadores trabajan juntos
    private List<Palabra> ordenarConCola(List<Palabra> palabras, int limite, String ordenarPor, String orden) {
        Comparator<Palabra> comparator = Comparadores.seleccionar(ordenarPor, orden);
        ColaPrioridad<Palabra> heap = new ColaPrioridad<>(comparator);

        for (Palabra p : palabras) {
            heap.insertar(p);
        }

        return heap.obtenerTopK(limite);
    }

    //PERSISTENCIA (usado por csvService)
    //Inserta una palabra con ID y frecuencia ya definidos
    //Usado al cargar el csvService al inicio
    public void insertarDesdeCsv(int id, String texto, String significado, int frecuencia) {
        String textoNormalizado = texto.toLowerCase().trim();

        // Evita duplicados al cargar
        if (tablaPorNombre.containsKey(textoNormalizado)) return;

        Palabra p = new Palabra(id, textoNormalizado, significado, frecuencia);
        tablaPorNombre.put(p.getPalabra(), p);
        tablaPorId.put(p.getId(), p);
        trie.insertar(p);

        // Mantiene el contador por encima del ID más alto cargado
        if (id >= contadorId) {
            contadorId = id + 1;
        }
    }

    //retorna todas las palabras del diccionario
    //usado para exportar el csvService
    public List<Palabra> obtenerTodas() {
        return trie.obtenerTodas();
    }
}
