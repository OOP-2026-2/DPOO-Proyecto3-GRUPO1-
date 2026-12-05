package interfaz.administrador;

import clubdeportivo.instalaciones.Instalacion;
import interfaz.PanelDashboard;
import interfaz.comun.Formato;
import interfaz.comun.PanelTabla;

// Boceto: "Lista de espacios registrados"
@SuppressWarnings("serial")
public class PanelInstalaciones extends PanelTabla<Instalacion> {

    public PanelInstalaciones(PanelDashboard tablero) {
        super(tablero, "Instalaciones registradas", "ID", "Tipo", "Capacidad máxima", "Techada",
                "Deporte individual", "Reservas");
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Instalacion instalacion : getClub().getInstalaciones()) {
            tabla.agregarFila(instalacion, instalacion.getId(), instalacion.getTipo(),
                    instalacion.getCapacidadMaxima(), Formato.siNo(instalacion.isTechada()),
                    instalacion.getDisciplina() == null ? "Sin disciplina individual"
                            : instalacion.getDisciplina().getNombre(),
                    instalacion.getReservas().size());
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
    }
}
