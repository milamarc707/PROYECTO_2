package org.example.proyecto_2.estructuras;
import java.util.Comparator;
/**
 * Min-Heap genérico implementado desde cero.
 * El elemento "mínimo" según el Comparator siempre está en la cima.
 * Se usa para obtener Top-K palabras por frecuencia o alfabéticamente.
 * El Comparator se inyecta desde afuera, cumpliendo el requisito
 * de inyección de comportamiento del proyecto.
 * @param <T> tipo de los elementos almacenados
 */

public class ColaPrioridad<T> {

    private Object[] datos;      // arreglo interno del heap
    private int size;            // cantidad de elementos actuales
    private int capacidad;       // tamaño máximo del arreglo
    private Comparator<T> comparator; // criterio de orden inyectado

    private static final int CAPACIDAD_INICIAL = 16;

    //Constructores
    //Crea un heap con el comparador dado.
    //El comparador define qué elemento es "menor"
    public ColaPrioridad(Comparator<T> comparator) {
        this.comparator = comparator;
        this.capacidad = CAPACIDAD_INICIAL;
        this.datos = new Object[capacidad];
        this.size = 0;
    }

    public ColaPrioridad(Comparator<T> comparator, int capacidad) {
        this.comparator = comparator;
        this.capacidad = capacidad;
        this.datos = new Object[capacidad];
        this.size = 0;
    }

    // Navegación por índices
    private int padre(int i)    { return (i - 1) / 2; }
    private int hijoIzq(int i)  { return 2 * i + 1; }
    private int hijoDer(int i)  { return 2 * i + 2; }

    // INSERT
    //Inserta un elemento en el heap.
    //Lo agrega al final y lo "sube" hasta su posición correcta.
    //O(log n)
    public void insertar(T elemento) {
        if (size == capacidad) {
            crecer();
        }
        datos[size] = elemento;
        subirUltimo(size);
        size++;
    }

    private void subirUltimo(int i) {
        while (i > 0 && comparar(i, padre(i)) < 0) {
            intercambiar(i, padre(i));
            i = padre(i);
        }
    }

    //POLL (extraer el mínimo) O(log n)
    public T poll() {
        if (size == 0) return null;
        T minimo = peek();

        // Mueve el último elemento a la cima
        datos[0] = datos[size - 1];
        datos[size - 1] = null;
        size--;

        // Baja el nuevo elemento de la cima a su posición correcta
        if (size > 0) {
            bajarDesdeRaiz(0);
        }
        return minimo;
    }

    private void bajarDesdeRaiz(int i) {
        int menor = i;
        int izq = hijoIzq(i);
        int der = hijoDer(i);

        // Compara con hijo izquierdo
        if (izq < size && comparar(izq, menor) < 0) {
            menor = izq;
        }

        // Compara con hijo derecho
        if (der < size && comparar(der, menor) < 0) {
            menor = der;
        }

        // Si algún hijo es menor, intercambia y continúa bajando
        if (menor != i) {
            intercambiar(i, menor);
            bajarDesdeRaiz(menor);
        }
    }

    // PEEK (ver la cima sin extraer) O(1)
    public T peek() {
        if (size == 0) return null;
        return (T) datos[0];
    }

    // TOP-K
    //Extrae los K elementos "menores" según el Comparator.
    //Si limite es -1, retorna todos los elementos
    //Complejidad: O(K log n)
    public java.util.List<T> obtenerTopK(int limite) {
        java.util.List<T> resultado = new java.util.ArrayList<>();
        int cantidad = (limite == -1) ? size : Math.min(limite, size);

        for (int i = 0; i < cantidad; i++) {
            T elemento = poll();
            if (elemento != null) {
                resultado.add(elemento);
            }
        }

        return resultado;
    }

    // CAMBIAR COMPARATOR (inyección de comportamiento) O(n)
    public void cambiarComparator(Comparator<T> nuevoComparator) {
        this.comparator = nuevoComparator;
        reconstruir();
    }

    //Reconstruye el heap desde cero con el comparator actual.
    private void reconstruir() {
        for (int i = (size / 2) - 1; i >= 0; i--) {
            bajarDesdeRaiz(i);
        }
    }

    // Utilidades internas
    private int comparar(int i, int j) {
        return comparator.compare((T) datos[i], (T) datos[j]);
    }

    private void intercambiar(int i, int j) {
        Object temp = datos[i];
        datos[i] = datos[j];
        datos[j] = temp;
    }

    //Duplica la capacidad del arreglo interno cuando se llena
    private void crecer() {
        capacidad *= 2;
        Object[] nuevo = new Object[capacidad];
        for (int i = 0; i < size; i++) {
            nuevo[i] = datos[i];
        }
        datos = nuevo;
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    //vacia el heap
    public void limpiar() {
        for (int i = 0; i < size; i++) {
            datos[i] = null;
        }
        size = 0;
    }
}
