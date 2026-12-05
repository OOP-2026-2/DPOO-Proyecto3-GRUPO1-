package interfaz.empleado;

import java.time.LocalTime;

import javax.swing.JComboBox;
import javax.swing.JSpinner;

import clubdeportivo.turnos.DiaSemana;
import clubdeportivo.turnos.SolicitudCambioTurno;
import clubdeportivo.turnos.Turno;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.PanelTabla;
import usuarios.tipos.Empleado;

/*
 * Boceto "Turnos y solicitudes": la tabla "Mis turnos" y los botones para solicitar un cambio
 * o ver las solicitudes. El turno actual se mantiene hasta que el administrador apruebe.
 */
@SuppressWarnings("serial")
public class PanelTurnosSolicitudes extends PanelTabla<Turno> {
    private static final String SOLICITAR = "SOLICITAR";
    private static final String SOLICITUDES = "SOLICITUDES";

    private final Empleado empleado;

    public PanelTurnosSolicitudes(PanelDashboard tablero, Empleado empleado) {
        super(tablero, "Turnos y solicitudes - Mis turnos", "Día", "Hora de inicio", "Hora de fin");
        this.empleado = empleado;
        agregarBoton("Solicitar cambio", SOLICITAR);
        agregarBoton("Ver mis solicitudes", SOLICITUDES);
        agregarBotonVolver("Volver al menú");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Turno turno : empleado.getTurnos()) {
            tabla.agregarFila(turno, turno.getDiaSemana(), turno.getHoraInicio(), turno.getHoraFin());
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
        if (SOLICITUDES.equals(comando)) {
            tablero.mostrar(new PanelMisSolicitudes(tablero, empleado));
        } else if (SOLICITAR.equals(comando)) {
            solicitarCambio(tabla.exigirSeleccion("el turno que desea cambiar"));
        }
    }

    // Boceto "Solicitar cambio de turno": turno actual, nuevo día y nuevas horas
    private void solicitarCambio(Turno turno) {
        Formulario formulario = new Formulario();
        formulario.nota("Turno actual: " + turno.getDiaSemana() + " de " + turno.getHoraInicio()
                + " a " + turno.getHoraFin());
        JComboBox<DiaSemana> dia = formulario.lista("Nuevo día:", DiaSemana.values());
        dia.setSelectedItem(turno.getDiaSemana());
        JSpinner inicio = formulario.hora("Nueva hora de inicio:", turno.getHoraInicio());
        JSpinner fin = formulario.hora("Nueva hora de fin:", turno.getHoraFin());
        final SolicitudCambioTurno[] solicitud = new SolicitudCambioTurno[1];

        if (ejecutarFormulario("Solicitar cambio de turno", formulario, () -> {
            LocalTime nuevaInicio = Campos.leerHora(inicio);
            LocalTime nuevaFin = Campos.leerHora(fin);
            solicitud[0] = getClub().solicitarCambioTurno(empleado, turno, (DiaSemana) dia.getSelectedItem(),
                    nuevaInicio, nuevaFin);
        })) {
            exito("Solicitud enviada (" + solicitud[0].getEstado() + "). Tu turno actual se mantiene "
                    + "hasta que el administrador la apruebe.");
        }
    }
}
