package interfaz.reportes;

import interfaz.PanelDashboard;
import interfaz.comun.PanelMenu;

// Gráficas del administrador (Proyecto 3): cada botón abre una gráfica con sus filtros
@SuppressWarnings("serial")
public class PanelMenuGraficas extends PanelMenu {
    private static final String RESULTADOS = "RESULTADOS";
    private static final String INGRESOS = "INGRESOS";
    private static final String ASISTENCIA = "ASISTENCIA";
    private static final String OCUPACION = "OCUPACION";

    public PanelMenuGraficas(PanelDashboard tablero) {
        super(tablero, "Gráficas");
        agregarOpcion("Resultados de un equipo<br>(pastel)", RESULTADOS);
        agregarOpcion("Ingresos de 5 días sin impuestos<br>(barras)", INGRESOS);
        agregarOpcion("Asistencia semanal a entrenamientos<br>(líneas)", ASISTENCIA);
        agregarOpcion("Uso de instalaciones por hora<br>(complementaria)", OCUPACION);
        agregarBotonVolver("Volver al menú");
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case RESULTADOS:
                tablero.mostrar(new PanelGraficaResultados(tablero));
                break;
            case INGRESOS:
                tablero.mostrar(new PanelGraficaIngresos(tablero));
                break;
            case ASISTENCIA:
                tablero.mostrar(new PanelGraficaAsistencia(tablero));
                break;
            case OCUPACION:
                tablero.mostrar(new PanelGraficaOcupacion(tablero));
                break;
            default:
                break;
        }
    }
}
