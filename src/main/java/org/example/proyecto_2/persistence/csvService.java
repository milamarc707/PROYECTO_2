package org.example.proyecto_2.persistence;
import org.example.proyecto_2.model.Palabra;
import org.example.proyecto_2.servicio.Diccionario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.*;
import java.util.List;

/**
 * Servicio de persistencia csvService.
 * Importa palabras desde un archivo csvService al iniciar.
 * Exporta todas las palabras al csvService cuando se llama.
 * Formato del csvService:
 * id,palabra,significado,frecuencia
 * 1,hola,saludo,3
 * 2,adios,despedida,1
 */
@Service
public class csvService {
    // Inyecta la ruta del csvService desde application.properties
    @Value("${dictionary.csv.path}")
    private String csvPath;

    private final Diccionario dictionaryService;

    public csvService(Diccionario dictionaryService) {
        this.dictionaryService = dictionaryService;
    }

    // IMPORTAR
    //Se llama automáticamente al arrancar la app
    public void importar() {
        File archivo = new File(csvPath);

        // Si no existe el archivo, es la primera vez que corre
        if (!archivo.exists()) {
            System.out.println("No se encontró csvService. Iniciando diccionario vacío.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            boolean primeraLinea = true;

            while ((linea = reader.readLine()) != null) {
                // Salta la cabecera
                if (primeraLinea) {
                    primeraLinea = false;
                    continue;
                }

                // Ignora líneas vacías
                if (linea.trim().isEmpty()) continue;

                String[] partes = linea.split(",", 4);

                //Valida que tenga exactamente 4 columnas
                if (partes.length < 4) continue;

                try {
                    int id           = Integer.parseInt(partes[0].trim());
                    String texto     = partes[1].trim();
                    String significado = partes[2].trim();
                    int frecuencia   = Integer.parseInt(partes[3].trim());

                    dictionaryService.insertarDesdeCsv(
                            id, texto, significado, frecuencia
                    );
                } catch (NumberFormatException e) {
                    // Si una línea tiene datos inválidos, la salta
                    System.out.println("Línea inválida en csvService: " + linea);
                }
            }

            System.out.println("csvService cargado correctamente desde: " + csvPath);

        } catch (IOException e) {
            System.out.println("Error al leer el csvService: " + e.getMessage());
        }
    }

    // EXPORTAR
    //Escribe todas las palabras del diccionario en el csvService
    //Sobreescribe el archivo completo cada vez
    //Se llama después de cada inserción, actualización o eliminación
    public void exportar() {
        List<Palabra> todas = dictionaryService.obtenerTodas();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvPath))) {
            // Escribe la cabecera
            writer.write("id,palabra,significado,frecuencia");
            writer.newLine();

            // Escribe cada palabra
            for (Palabra p : todas) {
                // Escapa comas dentro del significado
                String significadoSeguro = p.getSignificado()
                        .replace(",", ";");

                writer.write(p.getId()       + ","
                        + p.getPalabra()  + ","
                        + significadoSeguro + ","
                        + p.getFrecuencia());
                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error al escribir el csvService: " + e.getMessage());
        }
    }
}
