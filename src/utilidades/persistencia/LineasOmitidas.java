package utilidades.persistencia;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/*
 * Avisos de las líneas de los archivos que no se pudieron cargar.
 * Cada sub-persistencia registra aquí la línea y el motivo en lugar de detener la carga,
 * y la aplicación se los muestra al usuario porque esas líneas se pierden al volver a guardar.
 */
class LineasOmitidas {
    private final List<String> avisos;

    LineasOmitidas() {
        avisos = new ArrayList<String>();
    }

    // Ejemplo: "socios.txt: S-002;Linea incompleta (faltan datos)"
    void registrar(Path archivo, String linea, String motivo) {
        avisos.add(archivo.getFileName() + ": " + linea + " (" + motivo + ")");
    }

    void limpiar() {
        avisos.clear();
    }

    List<String> getAvisos() {
        return new ArrayList<String>(avisos);
    }
}
