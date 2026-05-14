package org.example.proyecto_2.persistence;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Se ejecuta automáticamente al arrancar Spring Boot.
 * Carga el csvService en memoria para restaurar el estado previo.
 * CommandLineRunner es una interfaz de Spring que ejecuta
 * el método run() justo después de que el contexto está listo.
 */
@Component
public class DataLoader implements CommandLineRunner {
    private final csvService csvService;

    public DataLoader(csvService csvService) {
        this.csvService = csvService;
    }

    @Override
    public void run(String... args) {
        csvService.importar();
    }
}
