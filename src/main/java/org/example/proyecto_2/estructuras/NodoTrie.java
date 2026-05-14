package org.example.proyecto_2.estructuras;
import org.example.proyecto_2.model.Palabra;

public class NodoTrie {
    //26 letras del alfabeto, sin contar la ñ
    static final int TAMANO = 26;

    // Arreglo de hijos: cada índice corresponde a un carácter
    NodoTrie[] hijos;

    // Si este nodo marca el fin de una palabra, aquí se guarda
    // la referencia al objeto Palabra completo
    Palabra palabra;

    // Indica si este nodo es el último carácter de alguna palabra
    boolean esFin;

    // Constructor
    public NodoTrie() {
        this.hijos = new NodoTrie[TAMANO];
        this.palabra = null;
        this.esFin = false;
    }

    // Conversión carácter → índice
    /**
     * Convierte un carácter en su índice dentro del arreglo de hijos.
     * a=0, b=1 etc
     * @return índice válido, o -1 si el carácter no es valido
     */
    public static int charAIndice(char c) {
        if (c >= 'a' && c <= 'z') return c - 'a';
        return -1; // carácter no soportado
    }

    //Convierte un índice de vuelta a carácter
    public static char indiceAChar(int i) {
        return (char) ('a' + i);
    }
}
