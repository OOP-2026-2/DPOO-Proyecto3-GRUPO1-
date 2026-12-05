package utilidades.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import clubdeportivo.ClubDeportivo;
import clubdeportivo.competencias.Competencia;
import clubdeportivo.competencias.FormatoCompetencia;
import clubdeportivo.competencias.InscripcionCompetencia;
import clubdeportivo.competencias.TipoCompetencia;
import clubdeportivo.partidos.estadisticas.EstadisticaBaloncesto;
import clubdeportivo.partidos.estadisticas.EstadisticaFutbol;
import clubdeportivo.partidos.estadisticas.EstadisticaJugador;
import clubdeportivo.partidos.estadisticas.EstadisticaTenisMesa;
import clubdeportivo.partidos.estadisticas.EstadisticaTenisPadel;
import clubdeportivo.partidos.estadisticas.EstadisticaVoleibol;
import clubdeportivo.partidos.EstadoPartido;
import clubdeportivo.partidos.Partido;
import clubdeportivo.partidos.PartidoInterno;
import clubdeportivo.partidos.PartidoOficial;
import clubdeportivo.partidos.PartidoPractica;
import clubdeportivo.partidos.PropositoPartido;
import clubdeportivo.deportes.Categoria;
import clubdeportivo.deportes.DeporteConjunto;
import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.deportes.Equipo;
import clubdeportivo.deportes.EstadoInscripcion;
import clubdeportivo.deportes.Modalidad;
import usuarios.Usuario;
import usuarios.tipos.Socio;

// Lee y escribe en archivos de texto las competencias externas, sus inscripciones, los partidos y las estadísticas de los jugadores.
// PersistenciaClub decide en qué orden se cargan las sub-persistencias,
// porque algunos datos necesitan que otros ya estén cargados.
class PersistenciaCompetencias {
    private final LineasOmitidas omitidas;
    private final Path archivoCompetencias;
    private final Path archivoInscripcionesCompetencia;
    private final Path archivoPartidos;
    private final Path archivoEstadisticas;

    PersistenciaCompetencias(Path carpeta, LineasOmitidas omitidas) {
        this.omitidas = omitidas;
        archivoCompetencias = carpeta.resolve("competencias.txt");
        archivoInscripcionesCompetencia = carpeta.resolve("inscripciones_competencia.txt");
        archivoPartidos = carpeta.resolve("partidos.txt");
        archivoEstadisticas = carpeta.resolve("estadisticas.txt");
    }

    void guardar(ClubDeportivo club) throws IOException {
        guardarCompetencias(club);
        guardarInscripcionesCompetencia(club);
        guardarPartidos(club);
        guardarEstadisticas(club);
    }

    void cargar(ClubDeportivo club) throws IOException {
        cargarCompetencias(club);
        cargarInscripcionesCompetencia(club);
        cargarPartidos(club);
        cargarEstadisticas(club);
    }

    // Estadísticas de jugadores

    private void guardarEstadisticas(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoEstadisticas)) {
            int numeroPartido = 1;

            for (Partido partido : club.getPartidos()) {
                for (EstadisticaJugador estadistica : partido.getEstadisticas()) {
                    String tipo;
                    String valores;

                    if (estadistica instanceof EstadisticaBaloncesto) {
                        EstadisticaBaloncesto dato = (EstadisticaBaloncesto) estadistica;
                        tipo = "BALONCESTO";
                        valores = dato.getPuntos() + "," + dato.getRebotes();
                    } else if (estadistica instanceof EstadisticaFutbol) {
                        EstadisticaFutbol dato = (EstadisticaFutbol) estadistica;
                        tipo = "FUTBOL";
                        valores = dato.getGoles() + ","
                                + dato.getAsistencias() + ","
                                + dato.getTarjetasAmarillas() + ","
                                + dato.getTarjetasRojas();
                    } else if (estadistica instanceof EstadisticaTenisMesa) {
                        EstadisticaTenisMesa dato = (EstadisticaTenisMesa) estadistica;
                        tipo = "TENIS_MESA";
                        valores = dato.getSetsGanados() + ","
                                + dato.getPuntosTotales();
                    } else if (estadistica instanceof EstadisticaTenisPadel) {
                        EstadisticaTenisPadel dato = (EstadisticaTenisPadel) estadistica;
                        tipo = "TENIS_PADEL";
                        valores = dato.getSetsGanados() + ","
                                + dato.getGamesGanados() + ","
                                + dato.getAces() + ","
                                + dato.getErroresNoForzados();
                    } else if (estadistica instanceof EstadisticaVoleibol) {
                        EstadisticaVoleibol dato = (EstadisticaVoleibol) estadistica;
                        tipo = "VOLEIBOL";
                        valores = dato.getAces() + "," + dato.getBloqueos();
                    } else {
                        continue;
                    }

                    escritor.write(numeroPartido + ";"
                            + estadistica.getJugador().getId() + ";"
                            + tipo + ";"
                            + valores);
                    escritor.newLine();
                }

                numeroPartido++;
            }
        }
    }

    private void cargarEstadisticas(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoEstadisticas)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoEstadisticas)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 4) {
                    omitidas.registrar(archivoEstadisticas, linea, "faltan datos");
                    continue;
                }

                int indicePartido = Integer.parseInt(datos[0]) - 1;

                if (indicePartido < 0 || indicePartido >= club.getPartidos().size()) {
                    omitidas.registrar(archivoEstadisticas, linea, "el partido no existe");
                    continue;
                }

                Usuario usuario = club.buscarUsuario(datos[1]);

                if (!(usuario instanceof Socio)) {
                    omitidas.registrar(archivoEstadisticas, linea, "el jugador no es un socio registrado");
                    continue;
                }

                Partido partido = club.getPartidos().get(indicePartido);
                Socio socio = (Socio) usuario;
                String[] valores = datos[3].split(",", -1);
                EstadisticaJugador estadistica;

                if (datos[2].equals("BALONCESTO") && valores.length >= 2) {
                    EstadisticaBaloncesto dato = new EstadisticaBaloncesto(socio, partido);
                    dato.agregarPuntos(Integer.parseInt(valores[0]));

                    for (int i = 0; i < Integer.parseInt(valores[1]); i++) {
                        dato.registrarRebote();
                    }

                    estadistica = dato;
                } else if (datos[2].equals("FUTBOL") && valores.length >= 4) {
                    EstadisticaFutbol dato = new EstadisticaFutbol(socio, partido);

                    for (int i = 0; i < Integer.parseInt(valores[0]); i++) {
                        dato.registrarGol();
                    }
                    for (int i = 0; i < Integer.parseInt(valores[1]); i++) {
                        dato.registrarAsistencia();
                    }
                    for (int i = 0; i < Integer.parseInt(valores[2]); i++) {
                        dato.registrarTarjetaAmarilla();
                    }
                    for (int i = 0; i < Integer.parseInt(valores[3]); i++) {
                        dato.registrarTarjetaRoja();
                    }

                    estadistica = dato;
                } else if (datos[2].equals("TENIS_MESA") && valores.length >= 2) {
                    EstadisticaTenisMesa dato = new EstadisticaTenisMesa(socio, partido);

                    for (int i = 0; i < Integer.parseInt(valores[0]); i++) {
                        dato.registrarSetGanado();
                    }
                    dato.agregarPuntos(Integer.parseInt(valores[1]));
                    estadistica = dato;
                } else if (datos[2].equals("TENIS_PADEL") && valores.length >= 4) {
                    EstadisticaTenisPadel dato = new EstadisticaTenisPadel(socio, partido);

                    for (int i = 0; i < Integer.parseInt(valores[0]); i++) {
                        dato.registrarSetGanado();
                    }
                    for (int i = 0; i < Integer.parseInt(valores[1]); i++) {
                        dato.registrarGameGanado();
                    }
                    for (int i = 0; i < Integer.parseInt(valores[2]); i++) {
                        dato.registrarAce();
                    }
                    for (int i = 0; i < Integer.parseInt(valores[3]); i++) {
                        dato.registrarErrorNoForzado();
                    }

                    estadistica = dato;
                } else if (datos[2].equals("VOLEIBOL") && valores.length >= 2) {
                    EstadisticaVoleibol dato = new EstadisticaVoleibol(socio, partido);

                    for (int i = 0; i < Integer.parseInt(valores[0]); i++) {
                        dato.registrarAce();
                    }
                    for (int i = 0; i < Integer.parseInt(valores[1]); i++) {
                        dato.registrarBloqueo();
                    }

                    estadistica = dato;
                } else {
                    omitidas.registrar(archivoEstadisticas, linea, "tipo de estadística desconocido");
                    continue;
                }

                partido.cargarEstadistica(estadistica);
            }
        }
    }

    // Competencias

    private void guardarCompetencias(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoCompetencias)) {
            for (Competencia competencia : club.getCompetencias()) {
                escritor.write(competencia.getNombre() + ";"
                        + competencia.getOrganizador() + ";"
                        + competencia.getAnio() + ";"
                        + competencia.getCategoria() + ";"
                        + competencia.getTipo() + ";"
                        + competencia.getFormato() + ";"
                        + competencia.getDeporte().getNombre());
                escritor.newLine();
            }
        }
    }

    private void cargarCompetencias(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoCompetencias)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoCompetencias)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 7) {
                    omitidas.registrar(archivoCompetencias, linea, "faltan datos");
                    continue;
                }

                DeporteConjunto deporte = club.buscarDeporteConjunto(datos[6]);

                if (deporte == null) {
                    omitidas.registrar(archivoCompetencias, linea, "el deporte no existe");
                    continue;
                }

                Competencia competencia = new Competencia(
                        datos[0],
                        datos[1],
                        Integer.parseInt(datos[2]),
                        Categoria.valueOf(datos[3]),
                        TipoCompetencia.valueOf(datos[4]),
                        FormatoCompetencia.valueOf(datos[5]),
                        deporte);

                club.registrarCompetencia(competencia);
            }
        }
    }

    private void guardarInscripcionesCompetencia(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoInscripcionesCompetencia)) {
            for (Competencia competencia : club.getCompetencias()) {
                for (InscripcionCompetencia inscripcion : competencia.getInscripciones()) {
                    escritor.write(competencia.getNombre() + ";"
                            + competencia.getAnio() + ";"
                            + inscripcion.getEquipo().getNombre() + ";"
                            + inscripcion.getEstado() + ";"
                            + nominaEnTexto(inscripcion) + ";"
                            + inscripcion.getFechaInscripcion());
                    escritor.newLine();
                }
            }
        }
    }

    private String nominaEnTexto(InscripcionCompetencia inscripcion) {
        StringBuilder nomina = new StringBuilder();

        for (Socio socio : inscripcion.getNomina()) {
            if (nomina.length() > 0) {
                nomina.append(",");
            }

            nomina.append(socio.getId());
        }

        return nomina.toString();
    }

    private void cargarInscripcionesCompetencia(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoInscripcionesCompetencia)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoInscripcionesCompetencia)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 4) {
                    omitidas.registrar(archivoInscripcionesCompetencia, linea, "faltan datos");
                    continue;
                }

                Competencia competencia = club.buscarCompetencia(
                        datos[0], Integer.parseInt(datos[1]));
                Equipo equipo = club.buscarEquipo(datos[2]);

                if (competencia == null || equipo == null) {
                    omitidas.registrar(archivoInscripcionesCompetencia, linea, "la competencia o el equipo no existe");
                    continue;
                }

                LocalDate fechaInscripcion = datos.length >= 6 && !datos[5].trim().isEmpty()
                        ? LocalDate.parse(datos[5])
                        : LocalDate.now();

                InscripcionCompetencia inscripcion = competencia.cargarInscripcion(
                        equipo, fechaInscripcion);

                if (datos.length > 4 && !datos[4].trim().isEmpty()) {
                    for (String idJugador : datos[4].split(",")) {
                        Usuario jugador = club.buscarUsuario(idJugador);

                        if (jugador instanceof Socio) {
                            inscripcion.cargarJugadorNomina((Socio) jugador);
                        }
                    }
                }
            }
        }
    }

    void cargarEstadosInscripcionesCompetencia(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoInscripcionesCompetencia)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoInscripcionesCompetencia)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 4) {
                    continue;
                }

                Competencia competencia = club.buscarCompetencia(
                        datos[0], Integer.parseInt(datos[1]));
                Equipo equipo = club.buscarEquipo(datos[2]);

                if (competencia == null || equipo == null) {
                    continue;
                }

                InscripcionCompetencia inscripcion = competencia.buscarInscripcion(equipo);
                EstadoInscripcion estado = EstadoInscripcion.valueOf(datos[3]);

                if (estado == EstadoInscripcion.SUSPENDIDA) {
                    inscripcion.suspender();
                } else if (estado == EstadoInscripcion.RETIRADA) {
                    inscripcion.retirar();
                }
            }
        }
    }

    // Partidos

    private void guardarPartidos(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoPartidos)) {
            for (Partido partido : club.getPartidos()) {
                String tipo;
                String datosEspecificos;

                if (partido instanceof PartidoOficial) {
                    PartidoOficial oficial = (PartidoOficial) partido;
                    tipo = "OFICIAL";
                    datosEspecificos = oficial.getEquipo().getNombre() + ","
                            + oficial.getCompetencia().getNombre() + ","
                            + oficial.getCompetencia().getAnio() + ","
                            + oficial.getInstitucionRival() + ","
                            + oficial.getLugar();
                } else if (partido instanceof PartidoInterno) {
                    PartidoInterno interno = (PartidoInterno) partido;
                    tipo = "INTERNO";
                    datosEspecificos = interno.getEquipoLocal().getNombre() + ","
                            + interno.getEquipoVisitante().getNombre() + ","
                            + interno.getProposito();
                } else if (partido instanceof PartidoPractica) {
                    PartidoPractica practica = (PartidoPractica) partido;
                    tipo = "PRACTICA";
                    StringBuilder participantes = new StringBuilder();

                    for (Usuario participante : practica.getParticipantes()) {
                        if (participantes.length() > 0) {
                            participantes.append(",");
                        }
                        participantes.append(participante.getId());
                    }

                    datosEspecificos = practica.getDeporte().getNombre() + ","
                            + practica.getModalidad() + ","
                            + participantes;
                } else {
                    continue;
                }

                String marcador = partido.getMarcadorFinal() == null
                        ? ""
                        : partido.getMarcadorFinal();

                escritor.write(tipo + ";"
                        + partido.getFecha() + ";"
                        + partido.getEstado() + ";"
                        + marcador + ";"
                        + datosEspecificos);
                escritor.newLine();
            }
        }
    }

    private void cargarPartidos(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoPartidos)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoPartidos)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 5) {
                    omitidas.registrar(archivoPartidos, linea, "faltan datos");
                    continue;
                }

                String[] especificos = datos[4].split(",", -1);
                LocalDate fecha = LocalDate.parse(datos[1]);
                Partido partido;

                if (datos[0].equals("OFICIAL") && especificos.length >= 5) {
                    Equipo equipo = club.buscarEquipo(especificos[0]);
                    Competencia competencia = club.buscarCompetencia(
                            especificos[1], Integer.parseInt(especificos[2]));

                    if (equipo == null || competencia == null) {
                        omitidas.registrar(archivoPartidos, linea, "el equipo o la competencia no existe");
                        continue;
                    }

                    partido = new PartidoOficial(fecha, equipo, competencia,
                            especificos[3], especificos[4]);
                } else if (datos[0].equals("INTERNO") && especificos.length >= 3) {
                    Equipo local = club.buscarEquipo(especificos[0]);
                    Equipo visitante = club.buscarEquipo(especificos[1]);

                    if (local == null || visitante == null) {
                        omitidas.registrar(archivoPartidos, linea, "alguno de los equipos no existe");
                        continue;
                    }

                    partido = new PartidoInterno(fecha, local, visitante,
                            PropositoPartido.valueOf(especificos[2]));
                } else if (datos[0].equals("PRACTICA") && especificos.length >= 2) {
                    DeporteIndividual deporte = club.buscarDeporteIndividual(especificos[0]);

                    if (deporte == null) {
                        omitidas.registrar(archivoPartidos, linea, "el deporte no existe");
                        continue;
                    }

                    PartidoPractica practica = new PartidoPractica(
                            fecha, deporte, Modalidad.valueOf(especificos[1]));

                    for (int i = 2; i < especificos.length; i++) {
                        Usuario usuario = club.buscarUsuario(especificos[i]);

                        if (usuario != null) {
                            practica.cargarParticipante(usuario);
                        }
                    }

                    partido = practica;
                } else {
                    omitidas.registrar(archivoPartidos, linea, "tipo de partido desconocido");
                    continue;
                }

                club.cargarPartido(partido);

                if (!datos[3].trim().isEmpty()) {
                    partido.registrarResultado(datos[3]);
                }

                EstadoPartido estado = EstadoPartido.valueOf(datos[2]);

                if (estado == EstadoPartido.FINALIZADO) {
                    partido.finalizar();
                } else if (estado == EstadoPartido.CANCELADO) {
                    partido.cancelar();
                }
            }
        }
    }
}
