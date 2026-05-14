package org.example.proyecto_2.estructuras;
/**
 * Tabla Hash genérica implementada desde cero.
 * Maneja colisiones por encadenamiento (cada bucket es una HashLinkedList).
 * No usa HashMap ni ninguna colección de Java para su lógica interna.
 *
 * @param <K> tipo de la clave (debe implementar hashCode() y equals())
 * @param <V> tipo del valor
 */

public class TablaHash<K, V> {

    // Constantes y atributos
    private static final int CAPACIDAD_INICIAL = 16;

    private HashLinkedList<K, V>[] posiciones;
    private int size;
    private int capacidad;

    // Constructor
    public TablaHash() {
        this.capacidad = CAPACIDAD_INICIAL;
        this.posiciones = new HashLinkedList[capacidad];
        this.size = 0;
        inicializarPosiciones();
    }

    public TablaHash(int capacidadInicial) {
        this.capacidad = capacidadInicial;
        this.posiciones = new HashLinkedList[capacidad];
        this.size = 0;
        inicializarPosiciones();
    }

    private void inicializarPosiciones() {
        for (int i = 0; i < capacidad; i++) {
            posiciones[i] = new HashLinkedList<>();
        }
    }

    //Función hash
    //Convierte una clave en un índice válido del arreglo
    //El operador % con Math.abs garantiza un índice positivo
    private int hash(K key) {
        return Math.abs(key.hashCode()) % capacidad;
    }

    //PUT
    //Inserta o actualiza un par clave-valor.
    public void put(K key, V value) {
        int index = hash(key);
        int prevSize = posiciones[index].size();
        posiciones[index].put(key, value);

        // Solo incrementa size si fue una inserción nueva (no actualización)
        if (posiciones[index].size() > prevSize) {
            size++;
        }
    }

    //GET
    //Retorna el valor asociado a la clave, o null si no existe
    public V get(K key) {
        int index = hash(key);
        return posiciones[index].get(key);
    }

    // REMOVE
    public boolean remove(K key) {
        int index = hash(key);
        boolean eliminado = posiciones[index].remove(key);
        if (eliminado) size--;
        return eliminado;
    }

    // CONTAINS
    public boolean containsKey(K key) {
        int index = hash(key);
        return posiciones[index].containsKey(key);
    }

    // Recorrer todos los valores
    public void forEach(java.util.function.Consumer<V> action) {
        for (int i = 0; i < capacidad; i++) {
            NodoHash<K, V> current = posiciones[i].getHead();
            while (current != null) {
                action.accept(current.value);
                current = current.next;
            }
        }
    }

    // Utilidades
    public int size() { return size; }

    public boolean isEmpty() { return size == 0; }

    public int getCapacidad() { return capacidad; }
}