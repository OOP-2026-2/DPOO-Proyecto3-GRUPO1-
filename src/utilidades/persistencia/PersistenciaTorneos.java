package utilidades.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import clubdeportivo.ClubDeportivo;
import clubdeportivo.deportes.Categoria;
import clubdeportivo.deportes.DeporteConjunto;
import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.deportes.Equipo;
import clubdeportivo.deportes.Modalidad;
import clubdeportivo.deportes.Nivel;
import clubdeportivo.torneos.BonoDescuento;
import clubdeportivo.torneos.EncuentroTorneo;
import clubdeportivo.torneos.EstadoBono;
import clubdeportivo.torneos.EstadoEncuentro;
import clubdeportivo.torneos.EstadoInscripcionTorneo;
import clubdeportivo.torneos.EstadoTorneo;
import clubdeportivo.torneos.FormatoTorneo;
import clubdeportivo.torneos.InscripcionEquipoTorneo;
import clubdeportivo.torneos.InscripcionIndividualTorneo;
import clubdeportivo.torneos.InscripcionTorneo;
import clubdeportivo.torneos.ParticipanteTorneo;
import clubdeportivo.torneos.PoliticaPremio;
import clubdeportivo.torneos.PosicionTorneo;
import clubdeportivo.torneos.PremioCompetitivo;
import clubdeportivo.torneos.PremioMonetario;
import clubdeportivo.torneos.PremioRecreativo;
import clubdeportivo.torneos.PremioTorneo;
import clubdeportivo.torneos.TipoCupo;
import clubdeportivo.torneos.TipoTorneo;
import clubdeportivo.torneos.Torneo;
import clubdeportivo.torneos.TorneoConjunto;
import clubdeportivo.torneos.TorneoIndividual;
import usuarios.Usuario;
import usuarios.tipos.Socio;

// Lee y escribe en archivos de texto los torneos internos: inscripciones, encuentros, posiciones y premios.
// PersistenciaClub decide en qué orden se cargan las sub-persistencias,
// porque algunos datos necesitan que otros ya estén cargados.
class PersistenciaTorneos {
    private final LineasOmitidas omitidas;
    private final Path archivoTorneos;
    private final Path archivoInscripcionesTorneo;
    private final Path archivoEncuentrosTorneo;
    private final Path archivoPosicionesTorneo;
    private final Path archivoPremiosTorneo;

    PersistenciaTorneos(Path carpeta, LineasOmitidas omitidas) {
        this.omitidas = omitidas;
        archivoTorneos = carpeta.resolve("torneos.txt");
        archivoInscripcionesTorneo = carpeta.resolve("inscripciones_torneo.txt");
        archivoEncuentrosTorneo = carpeta.resolve("encuentros_torneo.txt");
        archivoPosicionesTorneo = carpeta.resolve("posiciones_torneo.txt");
        archivoPremiosTorneo = carpeta.resolve("premios_torneo.txt");
    }

    void guardar(ClubDeportivo club) throws IOException {
        guardarTorneos(club);
        guardarInscripcionesTorneo(club);
        guardarEncuentrosTorneo(club);
        guardarPosicionesTorneo(club);
        guardarPremiosTorneo(club);
    }

    void cargar(ClubDeportivo club) throws IOException {
        cargarTorneos(club);
        cargarInscripcionesTorneo(club);
        cargarEncuentrosTorneo(club);
        cargarPosicionesTorneo(club);
        cargarPremiosTorneo(club);
    }

    // Torneos

    private void guardarTorneos(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoTorneos)) {
            for (Torneo torneo : club.getTorneos()) {
                String clase;
                String deporte;
                String clasificacion;
                String modalidad;

                if (torneo instanceof TorneoConjunto) {
                    TorneoConjunto conjunto = (TorneoConjunto) torneo;
                    clase = "CONJUNTO";
                    deporte = conjunto.getDeporte().getNombre();
                    clasificacion = conjunto.getCategoria().name();
                    modalidad = "";
                } else {
                    TorneoIndividual individual = (TorneoIndividual) torneo;
                    clase = "INDIVIDUAL";
                    deporte = individual.getDeporte().getNombre();
                    clasificacion = individual.getNivel().name();
                    modalidad = individual.getModalidad().name();
                }

                PoliticaPremio politica = torneo.getPoliticaPremio();
                String tipoPolitica;
                double parametroUno;
                int parametroDos;

                if (politica instanceof PremioRecreativo) {
                    PremioRecreativo premio = (PremioRecreativo) politica;
                    tipoPolitica = "RECREATIVO";
                    parametroUno = premio.getPorcentajeBono();
                    parametroDos = premio.getDiasVigencia();
                } else {
                    PremioCompetitivo premio = (PremioCompetitivo) politica;
                    tipoPolitica = "COMPETITIVO";
                    parametroUno = premio.getPorcentajeRecaudo();
                    parametroDos = 0;
                }

                escritor.write(clase + ";"
                        + torneo.getId() + ";"
                        + torneo.getNombre() + ";"
                        + torneo.getFechaInicio() + ";"
                        + torneo.getHoraInicio() + ";"
                        + torneo.getHoraFin() + ";"
                        + torneo.getFormato() + ";"
                        + torneo.getCapacidad() + ";"
                        + torneo.getTipo() + ";"
                        + torneo.getEstado() + ";"
                        + torneo.getFechaLiberacionPreferenciales() + ";"
                        + tipoPolitica + ";"
                        + parametroUno + ";"
                        + parametroDos + ";"
                        + torneo.getTarifaInscripcion() + ";"
                        + torneo.isCuposPreferencialesLiberados() + ";"
                        + deporte + ";"
                        + clasificacion + ";"
                        + modalidad);
                escritor.newLine();
            }
        }
    }

    private void cargarTorneos(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoTorneos)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoTorneos)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linea.split(";", -1);

                if (partes.length != 19 || club.buscarTorneo(partes[1]) != null) {
                    omitidas.registrar(archivoTorneos, linea, "faltan datos o el torneo está repetido");
                    continue;
                }

                PoliticaPremio politica;

                if (partes[11].equals("RECREATIVO")) {
                    politica = new PremioRecreativo(
                            Double.parseDouble(partes[12]),
                            Integer.parseInt(partes[13]));
                } else {
                    politica = new PremioCompetitivo(
                            Double.parseDouble(partes[12]));
                }

                Torneo torneo;

                if (partes[0].equals("CONJUNTO")) {
                    DeporteConjunto deporte = club.buscarDeporteConjunto(partes[16]);

                    if (deporte == null) {
                        omitidas.registrar(archivoTorneos, linea, "el deporte no existe");
                        continue;
                    }

                    torneo = new TorneoConjunto(
                            partes[1], partes[2], LocalDate.parse(partes[3]),
                            LocalTime.parse(partes[4]), LocalTime.parse(partes[5]),
                            FormatoTorneo.valueOf(partes[6]), Integer.parseInt(partes[7]),
                            TipoTorneo.valueOf(partes[8]), LocalDateTime.parse(partes[10]),
                            politica, Double.parseDouble(partes[14]), deporte,
                            Categoria.valueOf(partes[17]));
                } else {
                    DeporteIndividual deporte = club.buscarDeporteIndividual(partes[16]);

                    if (deporte == null) {
                        omitidas.registrar(archivoTorneos, linea, "el deporte no existe");
                        continue;
                    }

                    torneo = new TorneoIndividual(
                            partes[1], partes[2], LocalDate.parse(partes[3]),
                            LocalTime.parse(partes[4]), LocalTime.parse(partes[5]),
                            FormatoTorneo.valueOf(partes[6]), Integer.parseInt(partes[7]),
                            TipoTorneo.valueOf(partes[8]), LocalDateTime.parse(partes[10]),
                            politica, Double.parseDouble(partes[14]), deporte,
                            Nivel.valueOf(partes[17]), Modalidad.valueOf(partes[18]));
                }

                club.cargarTorneo(torneo);
                torneo.cargarEstado(
                        EstadoTorneo.valueOf(partes[9]),
                        Boolean.parseBoolean(partes[15]));
            }
        }
    }

    private void guardarInscripcionesTorneo(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoInscripcionesTorneo)) {
            for (Torneo torneo : club.getTorneos()) {
                List<InscripcionTorneo> inscripciones = torneo.getInscripciones();

                for (int indice = 0; indice < inscripciones.size(); indice++) {
                    InscripcionTorneo inscripcion = inscripciones.get(indice);
                    String clase;
                    String participantes;

                    if (inscripcion instanceof InscripcionEquipoTorneo) {
                        clase = "EQUIPO";
                        participantes = ((InscripcionEquipoTorneo) inscripcion)
                                .getEquipo().getNombre();
                    } else {
                        clase = "INDIVIDUAL";
                        participantes = obtenerIdsParticipantes(
                                ((InscripcionIndividualTorneo) inscripcion).getParticipantes());
                    }

                    escritor.write(torneo.getId() + ";"
                            + indice + ";"
                            + clase + ";"
                            + inscripcion.getFechaInscripcion() + ";"
                            + inscripcion.getEstado() + ";"
                            + inscripcion.getTipoCupo() + ";"
                            + inscripcion.getValorPagado() + ";"
                            + participantes);
                    escritor.newLine();
                }
            }
        }
    }

    private String obtenerIdsParticipantes(List<ParticipanteTorneo> participantes) {
        StringBuilder resultado = new StringBuilder();

        for (ParticipanteTorneo participante : participantes) {
            if (resultado.length() > 0) {
                resultado.append(",");
            }

            resultado.append(participante.getId());
        }

        return resultado.toString();
    }

    private void cargarInscripcionesTorneo(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoInscripcionesTorneo)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoInscripcionesTorneo)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linea.split(";", -1);

                if (partes.length != 8) {
                    omitidas.registrar(archivoInscripcionesTorneo, linea, "faltan datos");
                    continue;
                }

                Torneo torneo = club.buscarTorneo(partes[0]);

                if (torneo == null) {
                    omitidas.registrar(archivoInscripcionesTorneo, linea, "el torneo no existe");
                    continue;
                }

                InscripcionTorneo inscripcion;

                if (partes[2].equals("EQUIPO")) {
                    Equipo equipo = club.buscarEquipo(partes[7]);

                    if (equipo == null) {
                        omitidas.registrar(archivoInscripcionesTorneo, linea, "el equipo no existe");
                        continue;
                    }

                    inscripcion = new InscripcionEquipoTorneo(
                            LocalDate.parse(partes[3]), torneo,
                            TipoCupo.valueOf(partes[5]), Double.parseDouble(partes[6]), equipo);
                } else {
                    InscripcionIndividualTorneo individual = new InscripcionIndividualTorneo(
                            LocalDate.parse(partes[3]), torneo,
                            TipoCupo.valueOf(partes[5]), Double.parseDouble(partes[6]));

                    if (!partes[7].isEmpty()) {
                        String[] ids = partes[7].split(",");

                        for (String id : ids) {
                            Usuario usuario = club.buscarUsuario(id);

                            if (!(usuario instanceof ParticipanteTorneo)) {
                                throw new IOException("No existe el participante de torneo con ID " + id);
                            }

                            individual.agregarParticipante((ParticipanteTorneo) usuario);
                        }
                    }

                    inscripcion = individual;
                }

                torneo.cargarInscripcion(inscripcion);

                if (EstadoInscripcionTorneo.valueOf(partes[4]) == EstadoInscripcionTorneo.RETIRADA) {
                    inscripcion.retirar();
                }
            }
        }
    }

    private void guardarEncuentrosTorneo(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoEncuentrosTorneo)) {
            for (Torneo torneo : club.getTorneos()) {
                List<InscripcionTorneo> inscripciones = torneo.getInscripciones();

                for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
                    escritor.write(torneo.getId() + ";"
                            + encuentro.getId() + ";"
                            + encuentro.getFecha() + ";"
                            + encuentro.getHoraInicio() + ";"
                            + inscripciones.indexOf(encuentro.getInscripcionLocal()) + ";"
                            + inscripciones.indexOf(encuentro.getInscripcionVisitante()) + ";"
                            + encuentro.getRonda() + ";"
                            + encuentro.getEstado() + ";"
                            + (encuentro.getMarcador() == null ? "" : encuentro.getMarcador()));
                    escritor.newLine();
                }
            }
        }
    }

    private void cargarEncuentrosTorneo(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoEncuentrosTorneo)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoEncuentrosTorneo)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linea.split(";", -1);

                if (partes.length != 8 && partes.length != 9) {
                    omitidas.registrar(archivoEncuentrosTorneo, linea, "faltan datos");
                    continue;
                }

                Torneo torneo = club.buscarTorneo(partes[0]);

                if (torneo == null) {
                    omitidas.registrar(archivoEncuentrosTorneo, linea, "el torneo no existe");
                    continue;
                }

                InscripcionTorneo local = buscarInscripcionTorneo(
                        torneo, Integer.parseInt(partes[4]));
                InscripcionTorneo visitante = buscarInscripcionTorneo(
                        torneo, Integer.parseInt(partes[5]));

                int desplazamiento = partes.length == 9 ? 1 : 0;
                int ronda = partes.length == 9
                        ? Integer.parseInt(partes[6])
                        : 1;

                EncuentroTorneo encuentro = new EncuentroTorneo(
                        partes[1], LocalDate.parse(partes[2]), LocalTime.parse(partes[3]),
                        local, visitante, ronda);

                EstadoEncuentro estado = EstadoEncuentro.valueOf(partes[6 + desplazamiento]);

                if (estado == EstadoEncuentro.FINALIZADO) {
                    encuentro.registrarResultado(partes[7 + desplazamiento]);
                    encuentro.finalizar();
                } else if (estado == EstadoEncuentro.CANCELADO) {
                    encuentro.cancelar();
                }

                torneo.cargarEncuentro(encuentro);
            }
        }
    }

    private void guardarPosicionesTorneo(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoPosicionesTorneo)) {
            for (Torneo torneo : club.getTorneos()) {
                List<InscripcionTorneo> inscripciones = torneo.getInscripciones();

                for (PosicionTorneo posicion : torneo.getPosiciones()) {
                    escritor.write(torneo.getId() + ";"
                            + inscripciones.indexOf(posicion.getInscripcion()) + ";"
                            + posicion.getPartidosJugados() + ";"
                            + posicion.getVictorias() + ";"
                            + posicion.getEmpates() + ";"
                            + posicion.getDerrotas() + ";"
                            + posicion.getPuntos() + ";"
                            + posicion.getPosicion() + ";"
                            + posicion.getPuntosAFavor() + ";"
                            + posicion.getPuntosEnContra());
                    escritor.newLine();
                }
            }
        }
    }

    private void cargarPosicionesTorneo(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoPosicionesTorneo)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoPosicionesTorneo)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linea.split(";", -1);

                if (partes.length != 8 && partes.length != 10) {
                    omitidas.registrar(archivoPosicionesTorneo, linea, "faltan datos");
                    continue;
                }

                Torneo torneo = club.buscarTorneo(partes[0]);

                if (torneo == null) {
                    omitidas.registrar(archivoPosicionesTorneo, linea, "el torneo no existe");
                    continue;
                }

                int aFavor = partes.length == 10 ? Integer.parseInt(partes[8]) : 0;
                int enContra = partes.length == 10 ? Integer.parseInt(partes[9]) : 0;

                PosicionTorneo posicion = new PosicionTorneo(
                        buscarInscripcionTorneo(torneo, Integer.parseInt(partes[1])),
                        Integer.parseInt(partes[2]), Integer.parseInt(partes[3]),
                        Integer.parseInt(partes[4]), Integer.parseInt(partes[5]),
                        Integer.parseInt(partes[6]), Integer.parseInt(partes[7]),
                        aFavor, enContra);

                torneo.cargarPosicion(posicion);
            }
        }
    }

    private void guardarPremiosTorneo(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoPremiosTorneo)) {
            for (Torneo torneo : club.getTorneos()) {
                List<InscripcionTorneo> inscripciones = torneo.getInscripciones();

                for (PremioTorneo premio : torneo.getPremiosOtorgados()) {
                    int ganador = inscripciones.indexOf(premio.getGanador());

                    if (premio instanceof PremioMonetario) {
                        PremioMonetario monetario = (PremioMonetario) premio;
                        escritor.write("MONETARIO;" + torneo.getId() + ";"
                                + ganador + ";"
                                + monetario.getValor() + ";"
                                + monetario.getFecha() + ";"
                                + monetario.fueEntregado());
                    } else if (premio instanceof BonoDescuento) {
                        BonoDescuento bono = (BonoDescuento) premio;
                        escritor.write("BONO;" + torneo.getId() + ";"
                                + ganador + ";"
                                + bono.getPorcentaje() + ";"
                                + bono.getSocio().getId() + ";"
                                + bono.getFechaCreacion() + ";"
                                + bono.getFechaVencimiento() + ";"
                                + bono.getEstado());
                    }

                    escritor.newLine();
                }
            }
        }
    }

    private void cargarPremiosTorneo(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoPremiosTorneo)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoPremiosTorneo)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linea.split(";", -1);
                Torneo torneo = partes.length >= 6 ? club.buscarTorneo(partes[1]) : null;

                if (torneo == null) {
                    omitidas.registrar(archivoPremiosTorneo, linea, "faltan datos o el torneo no existe");
                    continue;
                }

                InscripcionTorneo ganador = buscarInscripcionTorneo(
                        torneo, Integer.parseInt(partes[2]));

                if (partes[0].equals("MONETARIO") && partes.length == 6) {
                    PremioMonetario premio = new PremioMonetario(
                            ganador, Double.parseDouble(partes[3]),
                            LocalDate.parse(partes[4]), Boolean.parseBoolean(partes[5]));
                    torneo.cargarPremio(premio);
                } else if (partes[0].equals("BONO") && partes.length == 8) {
                    Usuario usuario = club.buscarUsuario(partes[4]);

                    if (!(usuario instanceof Socio)) {
                        omitidas.registrar(archivoPremiosTorneo, linea, "el socio no existe");
                        continue;
                    }

                    BonoDescuento bono = new BonoDescuento(
                            (Socio) usuario, Double.parseDouble(partes[3]),
                            LocalDate.parse(partes[5]), LocalDate.parse(partes[6]),
                            EstadoBono.valueOf(partes[7]), ganador);

                    ((Socio) usuario).agregarBono(bono);
                    torneo.cargarPremio(bono);
                }
            }
        }
    }

    private InscripcionTorneo buscarInscripcionTorneo(Torneo torneo, int indice) throws IOException {
        List<InscripcionTorneo> inscripciones = torneo.getInscripciones();

        if (indice < 0 || indice >= inscripciones.size()) {
            throw new IOException("No existe la inscripción " + indice
                    + " del torneo " + torneo.getId());
        }

        return inscripciones.get(indice);
    }
}
