package utilidades.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import clubdeportivo.ClubDeportivo;
import clubdeportivo.membresias.PagoMensualidad;
import usuarios.Usuario;
import usuarios.tipos.Socio;

// Lee y escribe en archivos de texto los pagos de mensualidad de los socios.
// PersistenciaClub decide en qué orden se cargan las sub-persistencias,
// porque algunos datos necesitan que otros ya estén cargados.
class PersistenciaMensualidades {
    private final LineasOmitidas omitidas;
    private final Path archivoPagos;

    PersistenciaMensualidades(Path carpeta, LineasOmitidas omitidas) {
        this.omitidas = omitidas;
        archivoPagos = carpeta.resolve("pagos.txt");
    }

    void guardar(ClubDeportivo club) throws IOException {
        guardarPagos(club);
    }

    void cargar(ClubDeportivo club) throws IOException {
        cargarPagos(club);
    }

    // Pagos

    private void guardarPagos(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoPagos)) {
            for (PagoMensualidad pago : club.getPagosMensualidad()) {

                escritor.write(pago.getFecha() + ";"
                        + pago.getPeriodo() + ";"
                        + pago.getValor() + ";"
                        + pago.getSocio().getId());

                escritor.newLine();
            }
        }
    }

    private void cargarPagos(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoPagos)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoPagos)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 4) {
                    omitidas.registrar(archivoPagos, linea, "faltan datos");
                    continue;
                }

                Usuario usuario = club.buscarUsuario(datos[3]);

                if (!(usuario instanceof Socio)) {
                    omitidas.registrar(archivoPagos, linea, "el socio no existe");
                    continue;
                }

                PagoMensualidad pago = new PagoMensualidad(
                        LocalDate.parse(datos[0]),
                        datos[1],
                        Double.parseDouble(datos[2]),
                        (Socio) usuario);

                club.registrarPagoMensualidad(pago);
            }
        }
    }
}
