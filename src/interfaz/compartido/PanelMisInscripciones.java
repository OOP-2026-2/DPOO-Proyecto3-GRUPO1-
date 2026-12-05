package interfaz.compartido;

import clubdeportivo.torneos.EstadoTorneo;
import clubdeportivo.torneos.InscripcionTorneo;
import clubdeportivo.torneos.ParticipanteTorneo;
import interfaz.PanelDashboard;
import interfaz.comun.Formato;
import interfaz.comun.PanelTabla;
import interfaz.comun.TextosTorneo;

/*
 * Boceto "Mis inscripciones": el usuario selecciona una fila y confirma el retiro en un cuadro
 * de diálogo. Si el torneo lo permite el estado pasa de activa a retirada; si no, se muestra el motivo.
 */
@SuppressWarnings("serial")
public class PanelMisInscripciones extends PanelTabla<InscripcionTorneo> {
    private static final String RETIRAR = "RETIRAR";

    private final ParticipanteTorneo participante;

    public PanelMisInscripciones(PanelDashboard tablero, ParticipanteTorneo participante) {
        super(tablero, "Mis inscripciones", "Torneo", "Modalidad", "Inscritos", "Tipo de cupo", "Estado",
                "Estado del torneo", "Valor pagado");
        this.participante = participante;
        agregarBoton("Retirar inscripción", RETIRAR);
        agregarBotonVolver("Volver a torneos");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (InscripcionTorneo inscripcion : getClub().consultarInscripcionesDe(participante)) {
            tabla.agregarFila(inscripcion, inscripcion.getTorneo().getNombre(),
                    TextosTorneo.disciplina(inscripcion.getTorneo()), inscripcion.getDescripcion(),
                    inscripcion.getTipoCupo(), inscripcion.getEstado(), inscripcion.getTorneo().getEstado(),
                    Formato.dinero(inscripcion.getValorPagado()));
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
        if (!RETIRAR.equals(comando)) {
            return;
        }

        InscripcionTorneo inscripcion = tabla.exigirSeleccion("una inscripción");

        if (!inscripcion.estaActiva()) {
            throw new IllegalStateException("La inscripción ya está retirada");
        }

        if (inscripcion.getTorneo().getEstado() != EstadoTorneo.ABIERTO) {
            throw new IllegalStateException("Solo se puede retirar la inscripción de un torneo abierto; este está "
                    + inscripcion.getTorneo().getEstado());
        }

        if (confirmar("¿Retirar la inscripción en " + inscripcion.getTorneo().getNombre() + "?")) {
            getClub().retirarInscripcionTorneo(participante, inscripcion);
            exito("Inscripción retirada correctamente.");
        }
    }
}
