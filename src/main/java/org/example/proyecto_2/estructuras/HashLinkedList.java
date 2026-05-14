package org.example.proyecto_2.estructuras;
/**
 * Lista enlazada propia para manejar colisiones en la HashTable.
 * No usa LinkedList de Java — implementada desde cero.
 * @param <K> tipo de la clave
 * @param <V> tipo del valor
 */

public class HashLinkedList<K, V> {

    private NodoHash<K, V> head;
    private int size;

    public HashLinkedList() {
        this.head = null;
        this.size = 0;
    }

    // PUT:Inserta una nueva entrada o actualiza el valor si la clave ya existe.
    public void put(K key, V value) {
        NodoHash<K, V> current = head;

        // Recorre la lista buscando si la clave ya existe
        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value; // actualiza el valor
                return;
            }
            current = current.next;
        }

        //si no existe, inserta al inicio O(1)
        NodoHash<K, V> newEntry = new NodoHash<>(key, value);
        newEntry.next = head;
        head = newEntry;
        size++;
    }

    // GET: buscar por clave o null si no existe.
    public V get(K key) {
        NodoHash<K, V> current = head;

        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }

        return null;
    }

    //REMOVE: eliminar por clave return true si se eliminó, false si no existía.
    public boolean remove(K key) {
        if (head == null) return false;

        // Caso especial: el nodo a eliminar es la cabeza
        if (head.key.equals(key)) {
            head = head.next;
            size--;
            return true;
        }

        //busca el nodo anterior al que se quiere eliminar
        NodoHash<K, V> prev = head;
        NodoHash<K, V> current = head.next;

        while (current != null) {
            if (current.key.equals(key)) {
                prev.next = current.next; //salta el nodo eliminado
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }

        return false;
    }

    //Utilidades
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    //retorna la cabeza de la lista
    public NodoHash<K, V> getHead() {
        return head;
    }
}
