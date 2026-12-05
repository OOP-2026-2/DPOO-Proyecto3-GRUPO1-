package interfaz.empleado;

import clubdeportivo.turnos.SolicitudCambioTurno;
import interfaz.PanelDashboard;
import interfaz.comun.PanelTabla;
import usuarios.tipos.Empleado;

// Boceto "Mis solicitudes": el estado cambia de pendiente a aprobada o rechazada cuando el administrador responde
@SuppressWarnings("serial")
public class PanelMisSolicitudes extends PanelTabla<SolicitudCambioTurno> {
    private final Empleado empleado;

    public PanelMisSolicitudes(PanelDashboard tablero, Empleado empleado) {
        super(tablero, "Mis solicitudes", "Turno original", "Turno propuesto", "Fecha de solicitud", "Estado");
        this.empleado = empleado;
        agregarBotonVolver("Volver a mis turnos");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (SolicitudCambioTurno solicitud : empleado.getSolicitudesCambio()) {
            tabla.agregarFila(solicitud, solicitud.getTurnoOriginal(),
                    solicitud.getNuevoDia() + " " + solicitud.getNuevaHoraInicio() + " - " + solicitud.getNuevaHoraFin(),
                    solicitud.getFechaSolicitud(), solicitud.getEstado());
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
    }
}
