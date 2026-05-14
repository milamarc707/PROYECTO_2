package org.example.proyecto_2.model;
import java.util.Comparator;

/**
 * Fábrica de Comparators para Palabra.
 * Permite inyectar diferentes criterios de ordenamiento
 * sin modificar las estructuras de datos.
 */
public class Comparadores {

    public static final Comparator<Palabra> ALFABETICO_ASC =
            (a, b) -> a.getPalabra().compareTo(b.getPalabra());

    public static final Comparator<Palabra> ALFABETICO_DESC =
            (a, b) -> b.getPalabra().compareTo(a.getPalabra());

    public static final Comparator<Palabra> FRECUENCIA_ASC =
            (a, b) -> Integer.compare(a.getFrecuencia(), b.getFrecuencia());

    public static final Comparator<Palabra> FRECUENCIA_DESC =
            (a, b) -> Integer.compare(b.getFrecuencia(), a.getFrecuencia());

    /**
     * Selecciona el Comparator según parámetros recibidos del API.
     * @param ordenarPor "alfabeto" o "frecuencia"
     * @param orden      "asc" o "desc"
     */

    public static Comparator<Palabra> seleccionar(String ordenarPor, String orden) {
        boolean esAsc = "asc".equalsIgnoreCase(orden);

        if ("frecuencia".equalsIgnoreCase(ordenarPor)) {
            return esAsc ? FRECUENCIA_ASC : FRECUENCIA_DESC;
        } else {
            return esAsc ? ALFABETICO_ASC : ALFABETICO_DESC;
        }
    }
}
