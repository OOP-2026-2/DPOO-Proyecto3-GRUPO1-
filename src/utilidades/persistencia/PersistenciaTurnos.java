package utilidades.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import clubdeportivo.ClubDeportivo;
import clubdeportivo.turnos.DiaSemana;
import clubdeportivo.turnos.EstadoSolicitud;
import clubdeportivo.turnos.SolicitudCambioTurno;
import clubdeportivo.turnos.Turno;
import usuarios.Usuario;
import usuarios.tipos.Empleado;
import usuarios.tipos.empleados.Administrador;

// Lee y escribe en archivos de texto los turnos de los empleados y las solicitudes de cambio de turno.
// PersistenciaClub decide en qué orden se cargan las sub-persistencias,
// porque algunos datos necesitan que otros ya estén cargados.
class PersistenciaTurnos {
    private final LineasOmitidas omitidas;
    private final Path archivoSolicitudesTurno;
    private final Path archivoTurnos;

    PersistenciaTurnos(Path carpeta, LineasOmitidas omitidas) {
        this.omitidas = omitidas;
        archivoSolicitudesTurno = carpeta.resolve("solicitudes_turno.txt");
        archivoTurnos = carpeta.resolve("turnos.txt");
    }

    void guardar(ClubDeportivo club) throws IOException {
        guardarTurnos(club);
        guardarSolicitudesTurno(club);
    }

    void cargar(ClubDeportivo club) throws IOException {
        cargarTurnos(club);
        cargarSolicitudesTurno(club);
    }

    // Turnos

    private void guardarTurnos(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoTurnos)) {
            for (Usuario usuario : club.getUsuarios()) {
                if (!(usuario instanceof Empleado)) {
                    continue;
                }

                Empleado empleado = (Empleado) usuario;

                for (Turno turno : empleado.getTurnos()) {
                    escritor.write(empleado.getId() + ";"
                            + turno.getDiaSemana() + ";"
                            + turno.getHoraInicio() + ";"
                            + turno.getHoraFin());
                    escritor.newLine();
                }
            }
        }
    }

    private void cargarTurnos(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoTurnos)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoTurnos)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 4) {
                    omitidas.registrar(archivoTurnos, linea, "faltan datos");
                    continue;
                }

                Usuario usuario = club.buscarUsuario(datos[0]);

                if (!(usuario instanceof Empleado)) {
                    omitidas.registrar(archivoTurnos, linea, "el empleado no existe");
                    continue;
                }

                Empleado empleado = (Empleado) usuario;
                DiaSemana dia = DiaSemana.valueOf(datos[1]);
                LocalTime inicio = LocalTime.parse(datos[2]);
                LocalTime fin = LocalTime.parse(datos[3]);

                if (buscarTurno(empleado, dia, inicio, fin) == null) {
                    club.asignarTurno(empleado, new Turno(dia, inicio, fin));
                }
            }
        }
    }

    private Turno buscarTurno(Empleado empleado, DiaSemana dia,
            LocalTime inicio, LocalTime fin) {

        for (Turno turno : empleado.getTurnos()) {
            if (turno.getDiaSemana() == dia
                    && turno.getHoraInicio().equals(inicio)
                    && turno.getHoraFin().equals(fin)) {
                return turno;
            }
        }

        return null;
    }

    // Solicitudes de cambio de turno

    private void guardarSolicitudesTurno(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoSolicitudesTurno)) {
            for (SolicitudCambioTurno solicitud : club.getSolicitudesCambioTurno()) {
                String idAdministrador = solicitud.getAdministradorDecision() == null
                        ? ""
                        : solicitud.getAdministradorDecision().getId();

                escritor.write(solicitud.getEmpleadoSolicitante().getId() + ";"
                        + solicitud.getTurnoOriginal().getDiaSemana() + ";"
                        + solicitud.getTurnoOriginal().getHoraInicio() + ";"
                        + solicitud.getTurnoOriginal().getHoraFin() + ";"
                        + solicitud.getNuevoDia() + ";"
                        + solicitud.getNuevaHoraInicio() + ";"
                        + solicitud.getNuevaHoraFin() + ";"
                        + solicitud.getEstado() + ";"
                        + idAdministrador + ";"
                        + solicitud.getFechaSolicitud());
                escritor.newLine();
            }
        }
    }

    private void cargarSolicitudesTurno(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoSolicitudesTurno)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoSolicitudesTurno)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 9) {
                    omitidas.registrar(archivoSolicitudesTurno, linea, "faltan datos");
                    continue;
                }

                Usuario usuario = club.buscarUsuario(datos[0]);

                if (!(usuario instanceof Empleado)) {
                    omitidas.registrar(archivoSolicitudesTurno, linea, "el empleado no existe");
                    continue;
                }

                Empleado empleado = (Empleado) usuario;
                DiaSemana diaOriginal = DiaSemana.valueOf(datos[1]);
                LocalTime inicioOriginal = LocalTime.parse(datos[2]);
                LocalTime finOriginal = LocalTime.parse(datos[3]);
                EstadoSolicitud estado = EstadoSolicitud.valueOf(datos[7]);
                Administrador administrador = null;

                if (estado != EstadoSolicitud.PENDIENTE) {
                    Usuario usuarioAdministrador = club.buscarUsuario(datos[8]);

                    if (!(usuarioAdministrador instanceof Administrador)) {
                        omitidas.registrar(archivoSolicitudesTurno, linea, "el administrador no existe");
                        continue;
                    }

                    administrador = (Administrador) usuarioAdministrador;
                }

                Turno turnoOriginal = new Turno(
                        diaOriginal, inicioOriginal, finOriginal);
                LocalDate fechaSolicitud = datos.length > 9
                        ? LocalDate.parse(datos[9])
                        : LocalDate.now();
                SolicitudCambioTurno solicitud = SolicitudCambioTurno.cargar(
                        empleado,
                        turnoOriginal,
                        DiaSemana.valueOf(datos[4]),
                        LocalTime.parse(datos[5]),
                        LocalTime.parse(datos[6]),
                        fechaSolicitud,
                        estado,
                        administrador);

                club.cargarSolicitudCambio(solicitud);
            }
        }
    }
}
