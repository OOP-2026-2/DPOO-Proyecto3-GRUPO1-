package interfaz.administrador;

import java.util.ArrayList;
import java.util.List;

import clubdeportivo.turnos.SolicitudCambioTurno;
import interfaz.PanelDashboard;
import interfaz.comun.Formato;
import interfaz.comun.PanelTabla;
import usuarios.tipos.empleados.Administrador;

// Boceto: "Lista de solicitudes pendientes con opciones para aprobarlas o rechazarlas"
@SuppressWarnings("serial")
public class PanelSolicitudesTurno extends PanelTabla<SolicitudCambioTurno> {
    private static final String APROBAR = "APROBAR";
    private static final String RECHAZAR = "RECHAZAR";

    private final Administrador administrador;

    public PanelSolicitudesTurno(PanelDashboard tablero, Administrador administrador) {
        super(tablero, "Solicitudes de cambio de turno pendientes", "Empleado", "Turno actual",
                "Turno propuesto", "Fecha de solicitud", "¿Conserva la cobertura mínima?");
        this.administrador = administrador;
        agregarBoton("Aprobar", APROBAR);
        agregarBoton("Rechazar", RECHAZAR);
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (SolicitudCambioTurno solicitud : pendientes()) {
            tabla.agregarFila(solicitud, solicitud.getEmpleadoSolicitante().getNombre(),
                    solicitud.getTurnoOriginal(),
                    solicitud.getNuevoDia() + " " + solicitud.getNuevaHoraInicio()
                            + " - " + solicitud.getNuevaHoraFin(),
                    solicitud.getFechaSolicitud(),
                    Formato.siNo(getClub().validarCobertura(solicitud)));
        }
    }

    private List<SolicitudCambioTurno> pendientes() {
        List<SolicitudCambioTurno> pendientes = new ArrayList<SolicitudCambioTurno>();

        for (SolicitudCambioTurno solicitud : getClub().getSolicitudesCambioTurno()) {
            if (solicitud.estaPendiente()) {
                pendientes.add(solicitud);
            }
        }

        return pendientes;
    }

    @Override
    protected void ejecutarAccion(String comando) {
        SolicitudCambioTurno solicitud = tabla.exigirSeleccion("una solicitud");

        if (APROBAR.equals(comando)) {
            getClub().aprobarCambioTurno(solicitud, administrador);
            exito("Solicitud aprobada: el turno del empleado cambió.");
        } else if (RECHAZAR.equals(comando)) {
            getClub().rechazarCambioTurno(solicitud, administrador);
            exito("Solicitud rechazada: el empleado conserva su turno.");
        }
    }
}
