package interfaz.compartido;

import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import clubdeportivo.deportes.Equipo;
import clubdeportivo.deportes.InscripcionEquipo;
import clubdeportivo.deportes.Modalidad;
import clubdeportivo.torneos.EstadoTorneo;
import clubdeportivo.torneos.InscripcionEquipoTorneo;
import clubdeportivo.torneos.InscripcionIndividualTorneo;
import clubdeportivo.torneos.ParticipanteTorneo;
import clubdeportivo.torneos.TipoCupo;
import clubdeportivo.torneos.TipoTorneo;
import clubdeportivo.torneos.Torneo;
import clubdeportivo.torneos.TorneoConjunto;
import clubdeportivo.torneos.TorneoIndividual;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formato;
import interfaz.comun.Formulario;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import interfaz.comun.TextosTorneo;
import usuarios.Usuario;
import usuarios.tipos.Socio;

/*
 * Boceto "Torneos e inscripciones" (empleado y participante): consultar torneos, inscribirse
 * si cumple las condiciones y ver o retirar inscripciones. Los empleados solo ven torneos
 * individuales; un socio además puede inscribir al equipo del que es integrante.
 */
@SuppressWarnings("serial")
public class PanelTorneosInscripciones extends PanelTabla<Torneo> {
    private static final String FILTRAR = "FILTRAR";
    private static final String INSCRIBIRME = "INSCRIBIRME";
    private static final String EQUIPO = "EQUIPO";
    private static final String DETALLE = "DETALLE";
    private static final String MIS_INSCRIPCIONES = "MIS_INSCRIPCIONES";

    private final ParticipanteTorneo participante;
    private final boolean soloIndividuales;
    private final JComboBox<Opcion<TipoTorneo>> filtroTipo;
    private final JComboBox<Opcion<EstadoTorneo>> filtroEstado;

    public PanelTorneosInscripciones(PanelDashboard tablero, ParticipanteTorneo participante,
            boolean soloIndividuales) {
        super(tablero, "Torneos e inscripciones", "Torneo", "Tipo", "Disciplina", "Fecha y horario", "Estado",
                "Cupos", "Tarifa para ti", "¿Puedes participar?");
        this.participante = participante;
        this.soloIndividuales = soloIndividuales;

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtroTipo = Formulario.crearLista(
                Opcion.conTodos("Todos los tipos", Arrays.asList(TipoTorneo.values()), TipoTorneo::name));
        filtroEstado = Formulario.crearLista(
                Opcion.conTodos("Todos los estados", Arrays.asList(EstadoTorneo.values()), EstadoTorneo::name));
        filtroEstado.setSelectedIndex(1 + EstadoTorneo.ABIERTO.ordinal());
        filtroTipo.setActionCommand(FILTRAR);
        filtroEstado.setActionCommand(FILTRAR);
        filtroTipo.addActionListener(this);
        filtroEstado.addActionListener(this);
        filtros.add(new JLabel("Tipo:"));
        filtros.add(filtroTipo);
        filtros.add(new JLabel("Estado:"));
        filtros.add(filtroEstado);

        if (soloIndividuales) {
            filtros.add(new JLabel("  (los empleados participan solo en torneos individuales)"));
        }

        ponerEncimaDeLaTabla(filtros);

        agregarBoton("Inscribirme", INSCRIBIRME);

        if (participante instanceof Socio) {
            agregarBoton("Inscribir mi equipo", EQUIPO);
        }

        agregarBoton("Ver detalle", DETALLE);
        agregarBoton("Mis inscripciones", MIS_INSCRIPCIONES);
        agregarBotonVolver("Volver al menú");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Torneo torneo : getClub().consultarTorneos(
                Opcion.<TipoTorneo>valorDe(filtroTipo.getSelectedItem()),
                Opcion.<EstadoTorneo>valorDe(filtroEstado.getSelectedItem()))) {
            if (soloIndividuales && !(torneo instanceof TorneoIndividual)) {
                continue;
            }

            tabla.agregarFila(torneo, torneo.getNombre(), torneo.getTipo(), TextosTorneo.disciplina(torneo),
                    TextosTorneo.horario(torneo), torneo.getEstado(), TextosTorneo.cupos(torneo),
                    Formato.dinero(torneo.calcularValorInscripcion(participante)), puedeParticipar(torneo));
        }
    }

    private String puedeParticipar(Torneo torneo) {
        if (torneo instanceof TorneoIndividual) {
            String motivo = ((TorneoIndividual) torneo).motivoRechazo(participante);
            return motivo == null ? "Sí" : "No, " + motivo;
        }

        return "Se inscribe un equipo";
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case FILTRAR:
                refrescar();
                break;
            case INSCRIBIRME:
                inscribirme(abierto());
                break;
            case EQUIPO:
                inscribirEquipo(abierto());
                break;
            case DETALLE:
                mostrarTexto("Detalle del torneo", TextosTorneo.detalle(tabla.exigirSeleccion("un torneo")));
                break;
            case MIS_INSCRIPCIONES:
                tablero.mostrar(new PanelMisInscripciones(tablero, participante));
                break;
            default:
                break;
        }
    }

    private Torneo abierto() {
        Torneo torneo = tabla.exigirSeleccion("un torneo");

        if (torneo.getEstado() != EstadoTorneo.ABIERTO) {
            throw new IllegalStateException("Solo es posible inscribirse en torneos abiertos");
        }

        return torneo;
    }

    // Boceto "Confirmar inscripción": datos del torneo, tipo de cupo y, en dobles, la pareja
    private void inscribirme(Torneo seleccionado) {
        if (!(seleccionado instanceof TorneoIndividual)) {
            throw new IllegalArgumentException("Es un torneo de conjunto: se inscribe un equipo");
        }

        TorneoIndividual torneo = (TorneoIndividual) seleccionado;
        Formulario formulario = confirmacion(torneo);
        JComboBox<Opcion<ParticipanteTorneo>> pareja = null;

        if (torneo.getModalidad() == Modalidad.DOBLES) {
            List<ParticipanteTorneo> posibles = new ArrayList<ParticipanteTorneo>();

            for (Usuario usuario : getClub().getUsuarios()) {
                if (usuario instanceof ParticipanteTorneo && usuario != participante) {
                    posibles.add((ParticipanteTorneo) usuario);
                }
            }

            pareja = formulario.lista("Pareja:", Opcion.crear(posibles, ParticipanteTorneo::getNombre));
        }

        JComboBox<TipoCupo> cupo = formulario.lista("Tipo de cupo:", TipoCupo.values());
        final JComboBox<Opcion<ParticipanteTorneo>> campoPareja = pareja;
        final InscripcionIndividualTorneo[] inscripcion = new InscripcionIndividualTorneo[1];

        if (ejecutarFormulario("Confirmar inscripción", formulario, () -> {
            List<ParticipanteTorneo> participantes = new ArrayList<ParticipanteTorneo>();
            participantes.add(participante);

            if (campoPareja != null) {
                participantes.add(Campos.seleccion(Opcion.<ParticipanteTorneo>valorDe(campoPareja.getSelectedItem()),
                        "la pareja"));
            }

            inscripcion[0] = getClub().inscribirParticipantesEnTorneo(torneo, participantes,
                    (TipoCupo) cupo.getSelectedItem());
        })) {
            exito("Inscripción registrada correctamente. Valor pagado: "
                    + Formato.dinero(inscripcion[0].getValorPagado())
                    + "\nLa inscripción aparece en Mis inscripciones.");
        }
    }

    // Solo un integrante activo puede inscribir a su equipo; se muestra si cada equipo puede o no
    private void inscribirEquipo(Torneo seleccionado) {
        if (!(seleccionado instanceof TorneoConjunto)) {
            throw new IllegalArgumentException("Es un torneo individual: use Inscribirme");
        }

        TorneoConjunto torneo = (TorneoConjunto) seleccionado;
        Socio socio = (Socio) participante;
        List<Equipo> misEquipos = new ArrayList<Equipo>();

        for (InscripcionEquipo inscripcion : getClub().consultarEquiposDe(socio)) {
            if (inscripcion.estaActiva() && inscripcion.getEquipo().isActivo()) {
                misEquipos.add(inscripcion.getEquipo());
            }
        }

        if (misEquipos.isEmpty()) {
            throw new IllegalStateException("No eres integrante activo de ningún equipo");
        }

        Formulario formulario = confirmacion(torneo);
        JComboBox<Opcion<Equipo>> equipo = formulario.lista("Equipo:", Opcion.crear(misEquipos, e -> {
            String motivo = torneo.motivoRechazo(e);
            return e.getNombre() + (motivo == null ? " (puede inscribirse)" : " (no puede: " + motivo + ")");
        }));
        JComboBox<TipoCupo> cupo = formulario.lista("Tipo de cupo:", TipoCupo.values());
        final InscripcionEquipoTorneo[] inscripcion = new InscripcionEquipoTorneo[1];

        if (ejecutarFormulario("Inscribir mi equipo", formulario, () -> inscripcion[0] = getClub()
                .inscribirEquipoEnTorneo(torneo,
                        Campos.seleccion(Opcion.<Equipo>valorDe(equipo.getSelectedItem()), "un equipo"),
                        (TipoCupo) cupo.getSelectedItem(), socio))) {
            exito("Equipo inscrito correctamente. Valor pagado: "
                    + Formato.dinero(inscripcion[0].getValorPagado()));
        }
    }

    private Formulario confirmacion(Torneo torneo) {
        Formulario formulario = new Formulario();
        formulario.nota("<b>" + torneo.getNombre() + "</b><br>" + TextosTorneo.disciplina(torneo)
                + "<br>Fecha: " + TextosTorneo.horario(torneo)
                + "<br>Cupos: " + TextosTorneo.cupos(torneo)
                + "<br>Tarifa para ti: " + Formato.dinero(torneo.calcularValorInscripcion(participante)));
        return formulario;
    }
}
