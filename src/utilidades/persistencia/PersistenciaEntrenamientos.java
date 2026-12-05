package utilidades.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import clubdeportivo.ClubDeportivo;
import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.deportes.Equipo;
import clubdeportivo.entrenamientos.EstadoAsistencia;
import clubdeportivo.entrenamientos.RegistroAsistencia;
import clubdeportivo.entrenamientos.SesionEntrenamiento;
import clubdeportivo.entrenamientos.TipoSesion;
import clubdeportivo.instalaciones.Instalacion;
import usuarios.Usuario;
import usuarios.tipos.Socio;
import usuarios.tipos.empleados.Entrenador;

// Lee y escribe en archivos de texto las sesiones de entrenamiento y la asistencia a ellas.
// PersistenciaClub decide en qué orden se cargan las sub-persistencias,
// porque algunos datos necesitan que otros ya estén cargados.
class PersistenciaEntrenamientos {
    private final LineasOmitidas omitidas;
    private final Path archivoSesiones;
    private final Path archivoAsistencias;

    PersistenciaEntrenamientos(Path carpeta, LineasOmitidas omitidas) {
        this.omitidas = omitidas;
        archivoSesiones = carpeta.resolve("sesiones.txt");
        archivoAsistencias = carpeta.resolve("asistencias.txt");
    }

    void guardar(ClubDeportivo club) throws IOException {
        guardarSesiones(club);
        guardarAsistencias(club);
    }

    void cargar(ClubDeportivo club) throws IOException {
        cargarSesiones(club);
        cargarAsistencias(club);
    }

    // Sesiones de entrenamiento

    private void guardarSesiones(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoSesiones)) {
            int numero = 1;

            for (SesionEntrenamiento sesion : club.getSesionesEntrenamiento()) {
                String equipo = sesion.getEquipo() == null
                        ? ""
                        : sesion.getEquipo().getNombre();
                String deporte = sesion.getDeporteIndividual() == null
                        ? ""
                        : sesion.getDeporteIndividual().getNombre();

                escritor.write(numero + ";"
                        + sesion.getFecha() + ";"
                        + sesion.getHoraInicio() + ";"
                        + sesion.getDuracionMinutos() + ";"
                        + sesion.getEntrenador().getId() + ";"
                        + sesion.getInstalacion().getId() + ";"
                        + sesion.getTipo() + ";"
                        + equipo + ";"
                        + deporte);
                escritor.newLine();
                numero++;
            }
        }
    }

    private void cargarSesiones(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoSesiones)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoSesiones)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 9) {
                    omitidas.registrar(archivoSesiones, linea, "faltan datos");
                    continue;
                }

                Usuario usuario = club.buscarUsuario(datos[4]);
                Instalacion instalacion = club.buscarInstalacion(datos[5]);

                if (!(usuario instanceof Entrenador) || instalacion == null) {
                    omitidas.registrar(archivoSesiones, linea, "el entrenador o la instalación no existe");
                    continue;
                }

                SesionEntrenamiento sesion = SesionEntrenamiento.crearDesdePersistencia(
                        LocalDate.parse(datos[1]),
                        LocalTime.parse(datos[2]),
                        Integer.parseInt(datos[3]),
                        (Entrenador) usuario,
                        instalacion,
                        TipoSesion.valueOf(datos[6]));

                if (!datos[7].trim().isEmpty()) {
                    Equipo equipo = club.buscarEquipo(datos[7]);

                    if (equipo == null) {
                        omitidas.registrar(archivoSesiones, linea, "el equipo no existe");
                        continue;
                    }

                    sesion.asignarEquipoDesdePersistencia(equipo);
                } else {
                    DeporteIndividual deporte = club.buscarDeporteIndividual(datos[8]);

                    if (deporte == null) {
                        omitidas.registrar(archivoSesiones, linea, "el deporte no existe");
                        continue;
                    }

                    sesion.asignarDeporteIndividual(deporte);
                }

                club.cargarSesion(sesion);
            }
        }
    }

    private void guardarAsistencias(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoAsistencias)) {
            int numeroSesion = 1;

            for (SesionEntrenamiento sesion : club.getSesionesEntrenamiento()) {
                for (RegistroAsistencia registro : sesion.getRegistros()) {
                    String nota = registro.getNotaDesempeno() == null
                            ? ""
                            : registro.getNotaDesempeno().toString();
                    String comentario = registro.getComentario() == null
                            ? ""
                            : registro.getComentario().replace(";", ",");

                    escritor.write(numeroSesion + ";"
                            + registro.getSocio().getId() + ";"
                            + registro.getEstado() + ";"
                            + nota + ";"
                            + comentario);
                    escritor.newLine();
                }

                numeroSesion++;
            }
        }
    }

    private void cargarAsistencias(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoAsistencias)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoAsistencias)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 5) {
                    omitidas.registrar(archivoAsistencias, linea, "faltan datos");
                    continue;
                }

                int indiceSesion = Integer.parseInt(datos[0]) - 1;

                if (indiceSesion < 0
                        || indiceSesion >= club.getSesionesEntrenamiento().size()) {
                    omitidas.registrar(archivoAsistencias, linea, "la sesión no existe");
                    continue;
                }

                Usuario usuario = club.buscarUsuario(datos[1]);

                if (!(usuario instanceof Socio)) {
                    omitidas.registrar(archivoAsistencias, linea, "el socio no existe");
                    continue;
                }

                SesionEntrenamiento sesion = club.getSesionesEntrenamiento()
                        .get(indiceSesion);
                RegistroAsistencia registro = new RegistroAsistencia(
                        sesion,
                        (Socio) usuario,
                        EstadoAsistencia.PENDIENTE);

                sesion.agregarRegistroDesdePersistencia(
                        registro);
                EstadoAsistencia estado = EstadoAsistencia.valueOf(datos[2]);

                if (estado != EstadoAsistencia.PENDIENTE) {
                    registro.registrarAsistencia(estado);
                }

                if (!datos[3].trim().isEmpty()) {
                    registro.registrarEvaluacion(
                            Double.parseDouble(datos[3]), datos[4]);
                }
            }
        }
    }
}
