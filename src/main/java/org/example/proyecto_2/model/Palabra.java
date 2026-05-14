package org.example.proyecto_2.model;

/**
 Modelo principal del diccionario.
 Implementa Comparable para ordenamiento natural (alfabético).
 Para ordenamiento por frecuencia se usará un Comparator externo.
 */

public class Palabra implements Comparable<Palabra> {

    private int id;
    private String palabra;
    private String significado;
    private int frecuencia;

    public Palabra() {
    }

    public Palabra(int id, String palabra, String significado) {
        this.id = id;
        this.palabra = palabra.toLowerCase().trim();
        this.significado = significado.trim();
        this.frecuencia = 1;
    }

    public Palabra(int id, String palabra, String significado, int frecuencia) {
        this.id = id;
        this.palabra = palabra.toLowerCase().trim();
        this.significado = significado.trim();
        this.frecuencia = frecuencia;
    }

    // Comparable: orden natural = alfabético
    @Override
    public int compareTo(Palabra otra) {
        return this.palabra.compareTo(otra.palabra);
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPalabra() { return palabra; }
    public void setPalabra(String palabra) {
        this.palabra = palabra.toLowerCase().trim();
    }

    public String getSignificado() { return significado; }
    public void setSignificado(String significado) {
        this.significado = significado.trim();
    }

    public int getFrecuencia() { return frecuencia; }
    public void setFrecuencia(int frecuencia) { this.frecuencia = frecuencia; }

    public void incrementarFrecuencia() { this.frecuencia++; }

    // toString
    @Override
    public String toString() {
        return "Palabra{id=" + id +
                ", palabra='" + palabra + '\'' +
                ", significado='" + significado + '\'' +
                ", frecuencia=" + frecuencia + '}';
    }
}