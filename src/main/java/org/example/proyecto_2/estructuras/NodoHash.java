package org.example.proyecto_2.estructuras;
/**
 * Nodo de la lista enlazada usada para manejar colisiones.
 * Cada entrada guarda una clave, un valor y un puntero al siguiente nodo.
 */

public class NodoHash<K, V> {
    K key;
    V value;
    NodoHash<K, V> next;//puntero al siguiente nodo, para encadenar en el mismo lugar

    public NodoHash(K key, V value) {
        this.key = key;
        this.value = value;
        this.next = null;
    }
}