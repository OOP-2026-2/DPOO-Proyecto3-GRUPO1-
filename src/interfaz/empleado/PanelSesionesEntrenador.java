package interfaz.empleado;

import clubdeportivo.entrenamientos.SesionEntrenamiento;
import interfaz.PanelDashboard;
import interfaz.comun.Listas;
import interfaz.comun.PanelTabla;
import usuarios.tipos.empleados.Entrenador;

// Sesiones del entrenador: desde aquí registra la asistencia y la evaluación de cada socio
@SuppressWarnings("serial")
public class PanelSesionesEntrenador extends PanelTabla<SesionEntrenamiento> {
    private static final String ASISTENCIA = "ASISTENCIA";

    private final Entrenador entrenador;

    public PanelSesionesEntrenador(PanelDashboard tablero, Entrenador entrenador) {
        super(tablero, "Mis sesiones de entrenamiento", "Fecha", "Horario", "Grupo", "Tipo", "Instalación",
                "Socios habilitados", "Registros");
        this.entrenador = entrenador;
        agregarBoton("Registrar asistencia y evaluación", ASISTENCIA);
        agregarBotonVolver("Volver al menú");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (SesionEntrenamiento sesion : Listas.ordenarPorFecha(getClub().consultarSesionesDe(entrenador))) {
            tabla.agregarFila(sesion, sesion.getFecha(), sesion.getHoraInicio() + " - " + sesion.calcularHoraFin(),
                    sesion.getEquipo() != null ? "Equipo " + sesion.getEquipo().getNombre()
                            : "Academia de " + sesion.getDeporteIndividual().getNombre(),
                    sesion.getTipo(), sesion.getInstalacion().getId(), sesion.getSociosHabilitados().size(),
                    sesion.getRegistros().size());
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
        if (ASISTENCIA.equals(comando)) {
            tablero.mostrar(new PanelAsistenciaSesion(tablero, entrenador, tabla.exigirSeleccion("una sesión")));
        }
    }
}
