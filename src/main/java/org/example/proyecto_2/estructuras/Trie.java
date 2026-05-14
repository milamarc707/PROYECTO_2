package org.example.proyecto_2.estructuras;
import org.example.proyecto_2.model.Palabra;
import java.util.ArrayList;
import java.util.List;

/**
 *  - Inserción de palabras
 *  - Búsqueda exacta
 *  - Búsqueda por prefijo (autocompletar)
 *  - Búsqueda por comodín (* = cualquier secuencia de caracteres)
 *  - Actualización y eliminación
 */
public class Trie {
    private final NodoTrie raiz;

    public Trie() {
        this.raiz = new NodoTrie();
    }

    // INSERT
    // Inserta una palabra en el Trie.
    // ya existe, actualiza la referencia al objeto Palabra.
    // O(L) L = longitud de palabra
    public void insertar(Palabra palabra) {
        NodoTrie actual = raiz;
        String texto = palabra.getPalabra();

        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            int indice = NodoTrie.charAIndice(c);

            // Si el carácter no es soportado, lo ignoramos
            if (indice == -1) continue;

            // Si el hijo no existe, lo creamos
            if (actual.hijos[indice] == null) {
                actual.hijos[indice] = new NodoTrie();
            }

            actual = actual.hijos[indice];
        }

        // Marcamos el nodo final con la palabra completa
        actual.esFin = true;
        actual.palabra = palabra;
    }

    // SEARCH EXACT O(L)
    public Palabra buscarExacto(String texto) {
        NodoTrie nodo = obtenerNodoFinal(texto);
        if (nodo != null && nodo.esFin) {
            return nodo.palabra;
        }
        return null;
    }

    //Navega el Trie hasta el último carácter del texto
    private NodoTrie obtenerNodoFinal(String texto) {
        NodoTrie actual = raiz;

        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            int indice = NodoTrie.charAIndice(c);

            if (indice == -1 || actual.hijos[indice] == null) {
                return null;
            }
            actual = actual.hijos[indice];
        }

        return actual;
    }

    // SEARCH BY PREFIX (autocompletar)
    // Retorna todas las palabras que comienzan con el prefijo dado
    // O(L + K) K = número de palabras encontradas.
    public List<Palabra> buscarPorPrefijo(String prefijo) {
        List<Palabra> resultados = new ArrayList<>();
        NodoTrie nodoInicio = obtenerNodoFinal(prefijo);

        if (nodoInicio == null) return resultados;

        // Recorre todos los descendientes desde ese nodo
        recolectarTodas(nodoInicio, resultados);
        return resultados;
    }

    //Recorre recursivamente todos los nodos descendientes
    //y recolecta las palabras completas que encuentra.
    private void recolectarTodas(NodoTrie nodo, List<Palabra> resultados) {
        if (nodo == null) return;

        // Si este nodo es fin de palabra, la agregamos
        if (nodo.esFin) {
            resultados.add(nodo.palabra);
        }
        // Recorre todos los hijos posibles
        for (int i = 0; i < NodoTrie.TAMANO; i++) {
            recolectarTodas(nodo.hijos[i], resultados);
        }
    }

    // SEARCH BY WILDCARD (comodín)
    // Busca palabras usando el patrón comodín.
    // El símbolo '*' representa caracteres cualquiera.
    public List<Palabra> buscarPorComodin(String patron) {
        List<Palabra> resultados = new ArrayList<>();
        buscarComodin(raiz, patron, 0, resultados);
        return resultados;
    }

    private void buscarComodin(NodoTrie nodo, String patron,
                                int pos, List<Palabra> resultados) {
        if (nodo == null) return;

        // Caso base: llegamos al final del patrón
        if (pos == patron.length()) {
            if (nodo.esFin) {
                resultados.add(nodo.palabra);
            }
            return;
        }

        char c = patron.charAt(pos);

        if (c == '*') {
            // El '*' puede representar CERO caracteres:
            // avanzamos en el patrón sin movernos en el Trie
            buscarComodin(nodo, patron, pos + 1, resultados);

            // El '*' puede representar UNO O MÁS caracteres:
            // nos movemos en el Trie sin avanzar en el patrón
            for (int i = 0; i < NodoTrie.TAMANO; i++) {
                if (nodo.hijos[i] != null) {
                    buscarComodin(nodo.hijos[i], patron, pos, resultados);
                }
            }

        } else {
            // Carácter normal: debe coincidir exactamente
            int indice = NodoTrie.charAIndice(c);
            if (indice != -1 && nodo.hijos[indice] != null) {
                buscarComodin(nodo.hijos[indice], patron,
                        pos + 1, resultados);
            }
        }
    }

    // UPDATE
    // Actualiza el objeto Palabra almacenado en el nodo final.
    // Si la palabra de texto cambia, elimina la entrada vieja e inserta una nueva.
    public boolean actualizar(String palabraVieja, Palabra palabraNueva) {
        // Si el texto de la palabra no cambió, solo actualizamos el nodo
        if (palabraVieja.equals(palabraNueva.getPalabra())) {
            NodoTrie nodo = obtenerNodoFinal(palabraVieja);
            if (nodo != null && nodo.esFin) {
                nodo.palabra = palabraNueva;
                return true;
            }
            return false;
        }

        // Si el texto cambió: eliminar vieja e insertar nueva
        boolean eliminado = eliminar(palabraVieja);
        if (eliminado) {
            insertar(palabraNueva);
        }
        return eliminado;
    }

    // DELETE elimina la palabra del trie O(L)
    public boolean eliminar(String texto) {
        return eliminarRecursivo(raiz, texto, 0);
    }

    private boolean eliminarRecursivo(NodoTrie nodo, String texto, int pos) {
        if (nodo == null) return false;

        // Llegamos al final de la palabra
        if (pos == texto.length()) {
            if (!nodo.esFin) return false; // no existía

            nodo.esFin = false;
            nodo.palabra = null;
            return true;
        }

        char c = texto.charAt(pos);
        int indice = NodoTrie.charAIndice(c);

        if (indice == -1) return false;

        boolean eliminado = eliminarRecursivo(nodo.hijos[indice], texto, pos + 1);

        return eliminado;
    }

    //Verifica si un nodo tiene al menos un hijo
    private boolean tieneHijos(NodoTrie nodo) {
        for (int i = 0; i < NodoTrie.TAMANO; i++) {
            if (nodo.hijos[i] != null) return true;
        }
        return false;
    }

    // Utilidades
    // Retorna todas las palabras almacenadas en el Trie.
    public List<Palabra> obtenerTodas() {
        List<Palabra> resultados = new ArrayList<>();
        recolectarTodas(raiz, resultados);
        return resultados;
    }

    public boolean contiene(String texto) {
        return buscarExacto(texto) != null;
    }
}
