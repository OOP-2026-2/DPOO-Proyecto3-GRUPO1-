package interfaz.administrador;

import javax.swing.JSpinner;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import clubdeportivo.competencias.Competencia;
import clubdeportivo.competencias.InscripcionCompetencia;
import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.deportes.Equipo;
import clubdeportivo.deportes.Modalidad;
import clubdeportivo.partidos.EstadoPartido;
import clubdeportivo.partidos.Partido;
import clubdeportivo.partidos.PartidoInterno;
import clubdeportivo.partidos.PartidoOficial;
import clubdeportivo.partidos.PartidoPractica;
import clubdeportivo.partidos.PropositoPartido;
import clubdeportivo.partidos.estadisticas.EstadisticaJugador;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.Listas;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import usuarios.Usuario;
import usuarios.tipos.Socio;
import usuarios.tipos.empleados.Entrenador;

// Partidos oficiales, internos y de práctica: programar, registrar resultado y estadísticas, cancelar
@SuppressWarnings("serial")
public class PanelPartidos extends PanelTabla<Partido> {
    private static final String PROGRAMAR = "PROGRAMAR";
    private static final String RESULTADO = "RESULTADO";
    private static final String CANCELAR = "CANCELAR";
    private static final String ESTADISTICAS = "ESTADISTICAS";
    private static final String[] TIPOS = { "Partido oficial de una competencia",
            "Partido interno entre equipos del club", "Partido de práctica de un deporte individual" };

    public PanelPartidos(PanelDashboard tablero) {
        super(tablero, "Partidos", "Fecha", "Tipo", "Descripción", "Estado", "Marcador");
        agregarBoton("Programar partido", PROGRAMAR);
        agregarBoton("Registrar resultado", RESULTADO);
        agregarBoton("Cancelar partido", CANCELAR);
        agregarBoton("Ver estadísticas", ESTADISTICAS);
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Partido partido : getClub().getPartidos()) {
            tabla.agregarFila(partido, partido.getFecha(), tipo(partido), describir(partido),
                    partido.getEstado(), partido.getMarcadorFinal() == null ? "" : partido.getMarcadorFinal());
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case PROGRAMAR:
                programarPartido();
                break;
            case RESULTADO:
                registrarResultado(programado(tabla.exigirSeleccion("un partido")));
                break;
            case CANCELAR:
                Partido partido = programado(tabla.exigirSeleccion("un partido"));

                if (confirmar("¿Cancelar el partido del " + partido.getFecha() + "?")) {
                    getClub().cancelarPartido(partido);
                    exito("Partido cancelado.");
                }

                break;
            case ESTADISTICAS:
                verEstadisticas(tabla.exigirSeleccion("un partido"));
                break;
            default:
                break;
        }
    }

    private Partido programado(Partido partido) {
        if (partido.getEstado() != EstadoPartido.PROGRAMADO) {
            throw new IllegalStateException("El partido ya está " + partido.getEstado());
        }

        return partido;
    }

    // ===================== Programar =====================

    private void programarPartido() {
        Object tipo = JOptionPane.showInputDialog(this, "Tipo de partido:", "Programar partido",
                JOptionPane.PLAIN_MESSAGE, null, TIPOS, TIPOS[0]);

        if (TIPOS[0].equals(tipo)) {
            programarOficial();
        } else if (TIPOS[1].equals(tipo)) {
            programarInterno();
        } else if (TIPOS[2].equals(tipo)) {
            programarPractica();
        }
    }

    private void programarOficial() {
        List<InscripcionCompetencia> activas = new ArrayList<InscripcionCompetencia>();

        for (Competencia competencia : getClub().getCompetencias()) {
            for (InscripcionCompetencia inscripcion : competencia.getInscripciones()) {
                if (inscripcion.estaActiva()) {
                    activas.add(inscripcion);
                }
            }
        }

        if (activas.isEmpty()) {
            throw new IllegalStateException("No hay equipos del club inscritos en competencias");
        }

        Formulario formulario = new Formulario();
        JComboBox<Opcion<InscripcionCompetencia>> inscripcion = formulario.lista("Competencia y equipo:",
                Opcion.crear(activas, i -> i.getCompetencia().getNombre() + " " + i.getCompetencia().getAnio()
                        + " | " + i.getEquipo().getNombre()));
        JSpinner fecha = formulario.fecha("Fecha:", LocalDate.now());
        JTextField rival = formulario.texto("Institución rival:");
        JTextField lugar = formulario.texto("Lugar:");

        if (ejecutarFormulario("Programar partido oficial", formulario, () -> {
            InscripcionCompetencia elegida = Campos.seleccion(
                    Opcion.<InscripcionCompetencia>valorDe(inscripcion.getSelectedItem()), "una competencia");
            getClub().registrarPartido(new PartidoOficial(Campos.leerFecha(fecha),
                    elegida.getEquipo(), elegida.getCompetencia(),
                    Campos.texto(rival.getText(), "Institución rival"),
                    Campos.texto(lugar.getText(), "Lugar")));
        })) {
            exito("Partido oficial programado.");
        }
    }

    private void programarInterno() {
        Formulario formulario = new Formulario();
        List<Opcion<Equipo>> equipos = Opcion.crear(Listas.equiposActivos(getClub()), Listas::describir);
        JComboBox<Opcion<Equipo>> local = formulario.lista("Equipo local:", equipos);
        JComboBox<Opcion<Equipo>> visitante = formulario.lista("Equipo visitante:", equipos);
        JSpinner fecha = formulario.fecha("Fecha:", LocalDate.now());
        JComboBox<PropositoPartido> proposito = formulario.lista("Propósito:", PropositoPartido.values());

        if (ejecutarFormulario("Programar partido interno", formulario, () ->
                getClub().registrarPartido(new PartidoInterno(Campos.leerFecha(fecha),
                        Campos.seleccion(Opcion.<Equipo>valorDe(local.getSelectedItem()), "el equipo local"),
                        Campos.seleccion(Opcion.<Equipo>valorDe(visitante.getSelectedItem()),
                                "el equipo visitante"),
                        (PropositoPartido) proposito.getSelectedItem())))) {
            exito("Partido interno programado.");
        }
    }

    // Juegan socios de la academia o entrenadores: 2 en sencillos y 4 en dobles
    private void programarPractica() {
        if (getClub().getDeportesIndividuales().isEmpty()) {
            throw new IllegalStateException("Primero debe registrar un deporte individual");
        }

        List<Usuario> candidatos = new ArrayList<Usuario>(Listas.socios(getClub()));
        candidatos.addAll(Listas.entrenadores(getClub()));

        Formulario formulario = new Formulario();
        JComboBox<Opcion<DeporteIndividual>> deporte = formulario.lista("Deporte:",
                Opcion.crear(getClub().getDeportesIndividuales(), DeporteIndividual::getNombre));
        JComboBox<Modalidad> modalidad = formulario.lista("Modalidad:", Modalidad.values());
        JSpinner fecha = formulario.fecha("Fecha:", LocalDate.now());
        final LocalDate[] fechaElegida = new LocalDate[1];

        if (!ejecutarFormulario("Programar partido de práctica", formulario, () ->
                fechaElegida[0] = Campos.leerFecha(fecha))) {
            return;
        }

        Modalidad elegida = (Modalidad) modalidad.getSelectedItem();
        int necesarios = elegida == Modalidad.SENCILLOS ? 2 : 4;
        List<Usuario> participantes = elegirVarios("Participantes",
                "Seleccione exactamente " + necesarios + " participantes (Ctrl + clic):",
                Opcion.crear(candidatos, u -> Listas.describir(u) + (u instanceof Entrenador ? " (entrenador)" : "")));

        if (participantes == null) {
            return;
        }

        PartidoPractica partido = new PartidoPractica(fechaElegida[0],
                Opcion.<DeporteIndividual>valorDe(deporte.getSelectedItem()), elegida);

        for (Usuario participante : participantes) {
            partido.agregarParticipante(participante);
        }

        if (!partido.cantidadParticipantesValida()) {
            throw new IllegalArgumentException("Se necesitan " + necesarios + " participantes");
        }

        getClub().registrarPartido(partido);
        exito("Partido de práctica programado.");
    }

    // ===================== Resultado y estadísticas =====================

    /*
     * Un solo formulario: el marcador y una fila por jugador con las métricas de su deporte.
     * Las métricas salen de EstadisticaJugador (polimorfismo), así sirve para cualquier deporte.
     */
    private void registrarResultado(Partido partido) {
        String deporte = nombreDeporte(partido);
        String[] metricas = metricasDe(deporte);
        Formulario formulario = new Formulario();
        JTextField marcador = formulario.texto(partido instanceof PartidoOficial
                ? "Marcador club-rival (ej. 3-1):" : "Marcador (ej. 3-1):");
        Map<Socio, JTextField[]> campos = new LinkedHashMap<Socio, JTextField[]>();

        if (metricas.length > 0) {
            formulario.nota("Estadísticas de " + deporte + " (deje vacío o en 0 lo que no aplique): "
                    + String.join(", ", metricas));

            for (Socio jugador : jugadoresDe(partido)) {
                JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
                JTextField[] valores = new JTextField[metricas.length];

                for (int i = 0; i < metricas.length; i++) {
                    fila.add(new JLabel(metricas[i] + ":"));
                    valores[i] = new JTextField(3);
                    fila.add(valores[i]);
                }

                formulario.agregar(jugador.getNombre() + ":", fila);
                campos.put(jugador, valores);
            }
        }

        JScrollPane contenido = new JScrollPane(formulario);
        contenido.setPreferredSize(new Dimension(780, Math.min(520, 120 + 38 * campos.size())));
        final List<Socio> suspendidos = new ArrayList<Socio>();

        if (!ejecutarFormulario("Resultado del partido", contenido, () -> {
            List<EstadisticaJugador> estadisticas = new ArrayList<EstadisticaJugador>();

            for (Map.Entry<Socio, JTextField[]> entrada : campos.entrySet()) {
                EstadisticaJugador estadistica = null;

                for (int i = 0; i < metricas.length; i++) {
                    String texto = entrada.getValue()[i].getText().trim();
                    int valor = texto.isEmpty() ? 0 : Campos.enteroNoNegativo(texto,
                            metricas[i] + " de " + entrada.getKey().getNombre());

                    if (valor > 0) {
                        if (estadistica == null) {
                            estadistica = EstadisticaJugador.crearPara(deporte, entrada.getKey(), partido);
                        }

                        estadistica.registrarValor(metricas[i], valor);
                    }
                }

                if (estadistica != null) {
                    estadisticas.add(estadistica);
                }
            }

            suspendidos.clear();
            suspendidos.addAll(getClub().registrarResultadoPartido(partido,
                    Campos.texto(marcador.getText(), "Marcador"), estadisticas));
        })) {
            return;
        }

        StringBuilder mensaje = new StringBuilder("Resultado registrado: " + describir(partido));

        if (partido instanceof PartidoOficial) {
            PartidoOficial oficial = (PartidoOficial) partido;
            mensaje.append("\nPuntos obtenidos: ").append(oficial.getCompetencia().calcularPuntosObtenidos(oficial))
                    .append(" | Puntaje histórico de ").append(oficial.getEquipo().getNombre()).append(": ")
                    .append(oficial.getEquipo().getPuntajeHistorico());

            for (Socio socio : suspendidos) {
                mensaje.append("\nSuspendido para el próximo partido oficial: ").append(socio.getNombre());
            }
        }

        exito(mensaje.toString());
    }

    private String[] metricasDe(String deporte) {
        try {
            return EstadisticaJugador.metricasPara(deporte);
        } catch (IllegalArgumentException e) {
            return new String[0];
        }
    }

    private void verEstadisticas(Partido partido) {
        StringBuilder texto = new StringBuilder(describir(partido)).append("\n\n");

        if (partido.getEstadisticas().isEmpty()) {
            texto.append("El partido no tiene estadísticas registradas.");
        }

        for (EstadisticaJugador estadistica : partido.getEstadisticas()) {
            texto.append(estadistica.getJugador().getNombre()).append(": ");

            for (String metrica : estadistica.getMetricas()) {
                texto.append(metrica).append(" ").append(estadistica.obtenerValor(metrica)).append("  ");
            }

            texto.append("\n");
        }

        mostrarTexto("Estadísticas del partido", texto.toString());
    }

    // Jugadores que pueden tener estadísticas: los habilitados (y en la nómina, si la hay)
    private List<Socio> jugadoresDe(Partido partido) {
        List<Socio> jugadores = new ArrayList<Socio>();

        if (partido instanceof PartidoOficial) {
            PartidoOficial oficial = (PartidoOficial) partido;
            List<Socio> nomina = oficial.getCompetencia().buscarInscripcion(oficial.getEquipo()).getNomina();

            for (Socio socio : oficial.getEquipo().getJugadoresHabilitados()) {
                if (nomina.isEmpty() || nomina.contains(socio)) {
                    jugadores.add(socio);
                }
            }
        } else if (partido instanceof PartidoInterno) {
            PartidoInterno interno = (PartidoInterno) partido;
            jugadores.addAll(interno.getEquipoLocal().getJugadoresHabilitados());
            jugadores.addAll(interno.getEquipoVisitante().getJugadoresHabilitados());
        } else {
            for (Usuario usuario : ((PartidoPractica) partido).getParticipantes()) {
                if (usuario instanceof Socio) {
                    jugadores.add((Socio) usuario);
                }
            }
        }

        return jugadores;
    }

    private String nombreDeporte(Partido partido) {
        if (partido instanceof PartidoOficial) {
            return ((PartidoOficial) partido).getCompetencia().getDeporte().getNombre();
        }

        if (partido instanceof PartidoInterno) {
            return ((PartidoInterno) partido).getEquipoLocal().getDeporte().getNombre();
        }

        return ((PartidoPractica) partido).getDeporte().getNombre();
    }

    private String tipo(Partido partido) {
        if (partido instanceof PartidoOficial) {
            return "Oficial";
        }

        return partido instanceof PartidoInterno ? "Interno" : "Práctica";
    }

    private String describir(Partido partido) {
        if (partido instanceof PartidoOficial) {
            PartidoOficial oficial = (PartidoOficial) partido;
            return oficial.getCompetencia().getNombre() + " | " + oficial.getEquipo().getNombre()
                    + " vs " + oficial.getInstitucionRival() + " en " + oficial.getLugar();
        }

        if (partido instanceof PartidoInterno) {
            PartidoInterno interno = (PartidoInterno) partido;
            return interno.getProposito() + " | " + interno.getEquipoLocal().getNombre()
                    + " vs " + interno.getEquipoVisitante().getNombre();
        }

        PartidoPractica practica = (PartidoPractica) partido;
        StringBuilder participantes = new StringBuilder();

        for (Usuario usuario : practica.getParticipantes()) {
            participantes.append(participantes.length() == 0 ? "" : ", ").append(usuario.getNombre());
        }

        return practica.getDeporte().getNombre() + " (" + practica.getModalidad() + ") | " + participantes;
    }
}
