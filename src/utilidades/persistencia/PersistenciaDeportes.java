package utilidades.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import clubdeportivo.ClubDeportivo;
import clubdeportivo.deportes.Categoria;
import clubdeportivo.deportes.DeporteConjunto;
import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.deportes.Equipo;
import clubdeportivo.deportes.EstadoInscripcion;
import clubdeportivo.deportes.InscripcionAcademia;
import clubdeportivo.deportes.InscripcionEquipo;
import clubdeportivo.deportes.Nivel;
import clubdeportivo.deportes.Posicion;
import usuarios.Usuario;
import usuarios.tipos.Socio;

// Lee y escribe en archivos de texto los deportes, los equipos y las inscripciones en equipos y academias.
// PersistenciaClub decide en qué orden se cargan las sub-persistencias,
// porque algunos datos necesitan que otros ya estén cargados.
class PersistenciaDeportes {
    private final LineasOmitidas omitidas;
    private final Path archivoDeportesConjunto;
    private final Path archivoDeportesIndividuales;
    private final Path archivoEquipos;
    private final Path archivoInscripcionesEquipo;
    private final Path archivoInscripcionesAcademia;

    PersistenciaDeportes(Path carpeta, LineasOmitidas omitidas) {
        this.omitidas = omitidas;
        archivoDeportesConjunto = carpeta.resolve("deportes_conjunto.txt");
        archivoDeportesIndividuales = carpeta.resolve("deportes_individuales.txt");
        archivoEquipos = carpeta.resolve("equipos.txt");
        archivoInscripcionesEquipo = carpeta.resolve("inscripciones_equipo.txt");
        archivoInscripcionesAcademia = carpeta.resolve("inscripciones_academia.txt");
    }

    void guardar(ClubDeportivo club) throws IOException {
        guardarDeportesConjunto(club);
        guardarDeportesIndividuales(club);
        guardarEquipos(club);
        guardarInscripcionesEquipo(club);
        guardarInscripcionesAcademia(club);
    }

    void cargar(ClubDeportivo club) throws IOException {
        cargarDeportesConjunto(club);
        cargarDeportesIndividuales(club);
        cargarEquipos(club);
        cargarInscripcionesEquipo(club);
        cargarInscripcionesAcademia(club);
    }

    // Deportes de conjunto

    private void guardarDeportesConjunto(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoDeportesConjunto)) {
            for (DeporteConjunto deporte : club.getDeportesConjunto()) {
                StringBuilder posiciones = new StringBuilder();

                for (Posicion posicion : deporte.getPosiciones()) {
                    if (posiciones.length() > 0) {
                        posiciones.append(",");
                    }

                    posiciones.append(posicion.getNombre());
                }

                escritor.write(deporte.getNombre() + ";"
                        + deporte.getMinimoJugadores() + ";"
                        + posiciones + ";"
                        + deporte.getPuntosVictoria() + ";"
                        + deporte.getPuntosEmpate() + ";"
                        + deporte.isPermiteEmpate());

                escritor.newLine();
            }
        }
    }

    private void cargarDeportesConjunto(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoDeportesConjunto)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoDeportesConjunto)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 6) {
                    omitidas.registrar(archivoDeportesConjunto, linea, "faltan datos");
                    continue;
                }

                DeporteConjunto deporte = new DeporteConjunto(
                        datos[0],
                        Integer.parseInt(datos[1]),
                        Integer.parseInt(datos[3]),
                        Integer.parseInt(datos[4]),
                        Boolean.parseBoolean(datos[5]));

                if (!datos[2].trim().isEmpty()) {
                    String[] posiciones = datos[2].split(",");

                    for (String nombrePosicion : posiciones) {
                        deporte.agregarPosicion(
                                new Posicion(nombrePosicion));
                    }
                }

                club.registrarDeporteConjunto(deporte);
            }
        }
    }

    // Deportes individuales

    private void guardarDeportesIndividuales(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoDeportesIndividuales)) {
            for (DeporteIndividual deporte : club.getDeportesIndividuales()) {
                escritor.write(deporte.getNombre() + ";"
                        + deporte.getMaximoInstalaciones());

                escritor.newLine();
            }
        }
    }

    private void cargarDeportesIndividuales(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoDeportesIndividuales)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoDeportesIndividuales)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 2) {
                    omitidas.registrar(archivoDeportesIndividuales, linea, "faltan datos");
                    continue;
                }

                DeporteIndividual deporte = new DeporteIndividual(
                        datos[0],
                        Integer.parseInt(datos[1]));

                club.registrarDeporteIndividual(deporte);
            }
        }
    }

    // Equipos

    private void guardarEquipos(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoEquipos)) {
            for (DeporteConjunto deporte : club.getDeportesConjunto()) {
                for (Equipo equipo : deporte.getEquipos()) {
                    escritor.write(deporte.getNombre() + ";"
                            + equipo.getNombre() + ";"
                            + equipo.getCategoria() + ";"
                            + equipo.getCupoMaximo() + ";"
                            + equipo.isActivo() + ";"
                            + equipo.getPuntajeHistorico());

                    escritor.newLine();
                }
            }
        }
    }

    private void cargarEquipos(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoEquipos)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoEquipos)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 5) {
                    omitidas.registrar(archivoEquipos, linea, "faltan datos");
                    continue;
                }

                DeporteConjunto deporte = club.buscarDeporteConjunto(datos[0]);

                if (deporte == null) {
                    omitidas.registrar(archivoEquipos, linea, "el deporte no existe");
                    continue;
                }

                Equipo equipo = new Equipo(
                        datos[1],
                        Categoria.valueOf(datos[2]),
                        Integer.parseInt(datos[3]),
                        deporte);

                if (datos.length >= 6) {
                    equipo.actualizarPuntajeHistorico(
                            Double.parseDouble(datos[5]));
                }

                club.registrarEquipo(equipo);
            }
        }
    }

    void cargarEstadosEquipos(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoEquipos)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoEquipos)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 5) {
                    continue;
                }

                DeporteConjunto deporte = club.buscarDeporteConjunto(datos[0]);

                Equipo equipo = club.buscarEquipo(datos[1]);

                if (deporte == null || equipo == null
                        || equipo.getDeporte() != deporte) {
                    continue;
                }

                if (!Boolean.parseBoolean(datos[4])) {
                    equipo.desactivar();
                }
            }
        }
    }

    // Inscripciones en equipos

    private void guardarInscripcionesEquipo(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoInscripcionesEquipo)) {
            for (DeporteConjunto deporte : club.getDeportesConjunto()) {
                for (Equipo equipo : deporte.getEquipos()) {
                    for (InscripcionEquipo inscripcion : equipo.getInscripciones()) {
                        escritor.write(inscripcion.getSocio().getId() + ";"
                                + deporte.getNombre() + ";"
                                + equipo.getNombre() + ";"
                                + inscripcion.getPosicion().getNombre() + ";"
                                + inscripcion.getNumeroCamiseta() + ";"
                                + inscripcion.getEstado() + ";"
                                + inscripcion.getPartidosSuspension());

                        escritor.newLine();
                    }
                }
            }
        }
    }

    private void cargarInscripcionesEquipo(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoInscripcionesEquipo)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoInscripcionesEquipo)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 6) {
                    omitidas.registrar(archivoInscripcionesEquipo, linea, "faltan datos");
                    continue;
                }

                Usuario usuario = club.buscarUsuario(datos[0]);

                DeporteConjunto deporte = club.buscarDeporteConjunto(datos[1]);

                Equipo equipo = club.buscarEquipo(datos[2]);

                if (!(usuario instanceof Socio)
                        || deporte == null
                        || equipo == null
                        || equipo.getDeporte() != deporte) {
                    omitidas.registrar(archivoInscripcionesEquipo, linea, "el socio, el deporte o el equipo no existe");
                    continue;
                }

                Posicion posicion = null;

                for (Posicion existente : deporte.getPosiciones()) {
                    if (existente.getNombre()
                            .equalsIgnoreCase(datos[3])) {
                        posicion = existente;
                        break;
                    }
                }

                if (posicion == null) {
                    omitidas.registrar(archivoInscripcionesEquipo, linea, "la posición no existe en el deporte");
                    continue;
                }

                InscripcionEquipo inscripcion = club.cargarInscripcionEquipo(
                        (Socio) usuario,
                        equipo,
                        posicion,
                        Integer.parseInt(datos[4]));

                EstadoInscripcion estado = EstadoInscripcion.valueOf(datos[5]);

                if (estado == EstadoInscripcion.SUSPENDIDA) {
                    int partidos = datos.length >= 7
                            ? Integer.parseInt(datos[6])
                            : InscripcionEquipo.PARTIDOS_SUSPENSION_POR_TARJETAS;

                    inscripcion.suspender(Math.max(1, partidos));
                } else if (estado == EstadoInscripcion.RETIRADA) {
                    inscripcion.retirar();
                }
            }
        }
    }

    // Inscripciones en academias

    private void guardarInscripcionesAcademia(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoInscripcionesAcademia)) {
            for (DeporteIndividual deporte : club.getDeportesIndividuales()) {
                for (InscripcionAcademia inscripcion : deporte.getInscripciones()) {
                    escritor.write(inscripcion.getSocio().getId() + ";"
                            + deporte.getNombre() + ";"
                            + inscripcion.getNivel() + ";"
                            + inscripcion.getPuntajeRanking() + ";"
                            + inscripcion.getEstado());

                    escritor.newLine();
                }
            }
        }
    }

    private void cargarInscripcionesAcademia(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoInscripcionesAcademia)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoInscripcionesAcademia)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 5) {
                    omitidas.registrar(archivoInscripcionesAcademia, linea, "faltan datos");
                    continue;
                }

                Usuario usuario = club.buscarUsuario(datos[0]);

                DeporteIndividual deporte = club.buscarDeporteIndividual(datos[1]);

                if (!(usuario instanceof Socio)
                        || deporte == null) {
                    omitidas.registrar(archivoInscripcionesAcademia, linea, "el socio o el deporte no existe");
                    continue;
                }

                InscripcionAcademia inscripcion = club.inscribirSocioEnAcademia(
                        (Socio) usuario,
                        deporte,
                        Nivel.valueOf(datos[2]));

                inscripcion.actualizarPuntaje(
                        Double.parseDouble(datos[3]));

                EstadoInscripcion estado = EstadoInscripcion.valueOf(datos[4]);

                if (estado == EstadoInscripcion.SUSPENDIDA) {
                    inscripcion.suspender();
                } else if (estado == EstadoInscripcion.RETIRADA) {
                    inscripcion.retirar();
                }
            }
        }
    }
}
