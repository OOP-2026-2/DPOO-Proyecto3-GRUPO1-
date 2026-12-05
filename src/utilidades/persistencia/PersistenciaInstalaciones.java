package utilidades.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import clubdeportivo.ClubDeportivo;
import clubdeportivo.deportes.DeporteConjunto;
import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.deportes.Modalidad;
import clubdeportivo.instalaciones.Instalacion;
import clubdeportivo.instalaciones.Reserva;
import clubdeportivo.instalaciones.TipoInstalacion;
import usuarios.Usuario;
import usuarios.tipos.Socio;

// Lee y escribe en archivos de texto las instalaciones del club y sus reservas.
// PersistenciaClub decide en qué orden se cargan las sub-persistencias,
// porque algunos datos necesitan que otros ya estén cargados.
class PersistenciaInstalaciones {
    private final LineasOmitidas omitidas;
    private final Path archivoInstalaciones;
    private final Path archivoReservas;

    PersistenciaInstalaciones(Path carpeta, LineasOmitidas omitidas) {
        this.omitidas = omitidas;
        archivoInstalaciones = carpeta.resolve("instalaciones.txt");
        archivoReservas = carpeta.resolve("reservas.txt");
    }

    void guardar(ClubDeportivo club) throws IOException {
        guardarInstalaciones(club);
        guardarReservas(club);
    }

    void cargar(ClubDeportivo club) throws IOException {
        cargarInstalaciones(club);
        cargarReservas(club);
    }

    // Instalaciones

    private void guardarInstalaciones(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoInstalaciones)) {
            for (Instalacion instalacion : club.getInstalaciones()) {

                escritor.write(instalacion.getTipo() + ";"
                        + instalacion.getId() + ";"
                        + instalacion.getCapacidadMaxima() + ";"
                        + instalacion.isTechada() + ";"
                        + (instalacion.getDisciplina() == null ? "" : instalacion.getDisciplina().getNombre()));

                escritor.newLine();
            }
        }
    }

    private void cargarInstalaciones(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoInstalaciones)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoInstalaciones)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 4) {
                    omitidas.registrar(archivoInstalaciones, linea, "faltan datos");
                    continue;
                }

                DeporteIndividual disciplina = null;

                if (datos.length > 4) {
                    disciplina = club.buscarDeporteIndividual(datos[4]);
                }

                Instalacion instalacion = new Instalacion(
                        datos[1],
                        TipoInstalacion.valueOf(datos[0]),
                        Integer.parseInt(datos[2]),
                        Boolean.parseBoolean(datos[3]),
                        disciplina);

                club.registrarInstalacion(instalacion);
            }
        }
    }

    // Reservas

    private void guardarReservas(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoReservas)) {
            for (Reserva reserva : club.getReservas()) {
                escritor.write(reserva.getSocio().getId() + ";"
                        + reserva.getInstalacion().getId() + ";"
                        + reserva.getFecha() + ";"
                        + reserva.getHoraInicio() + ";"
                        + reserva.getDuracionMinutos() + ";"
                        + reserva.getNumeroJugadores() + ";"
                        + (reserva.getModalidad() == null ? "" : reserva.getModalidad().name()) + ";"
                        + (reserva.getDeporteConjunto() == null
                                ? ""
                                : reserva.getDeporteConjunto().getNombre()));

                escritor.newLine();
            }
        }
    }

    private void cargarReservas(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoReservas)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoReservas)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 7) {
                    omitidas.registrar(archivoReservas, linea, "faltan datos");
                    continue;
                }

                Usuario usuario = club.buscarUsuario(datos[0]);

                Instalacion instalacion = club.buscarInstalacion(datos[1]);

                LocalDate fecha = LocalDate.parse(datos[2]);

                if (!(usuario instanceof Socio)
                        || instalacion == null) {
                    omitidas.registrar(archivoReservas, linea, "el socio o la instalación no existe");
                    continue;
                }

                Modalidad modalidad = datos[6].trim().isEmpty()
                        || datos[6].equals("null")
                                ? null
                                : Modalidad.valueOf(datos[6]);

                DeporteConjunto deporte = datos.length >= 8 && !datos[7].trim().isEmpty()
                        ? club.buscarDeporteConjunto(datos[7])
                        : null;

                Reserva reserva = new Reserva(
                        (Socio) usuario,
                        instalacion,
                        fecha,
                        LocalTime.parse(datos[3]),
                        Integer.parseInt(datos[4]),
                        Integer.parseInt(datos[5]),
                        modalidad,
                        deporte);

                club.cargarReserva(reserva);
            }
        }
    }
}
