package interfaz.administrador;

import interfaz.PanelDashboard;
import interfaz.comun.PanelMenu;

// Boceto "Deportes y Competencias"
@SuppressWarnings("serial")
public class PanelModuloDeportes extends PanelMenu {
    private static final String DEPORTES = "DEPORTES";
    private static final String EQUIPOS = "EQUIPOS";
    private static final String COMPETENCIAS = "COMPETENCIAS";
    private static final String TORNEOS = "TORNEOS";

    public PanelModuloDeportes(PanelDashboard tablero) {
        super(tablero, "Deportes y Competencias");
        agregarOpcion("Deportes", DEPORTES);
        agregarOpcion("Equipos y Academias", EQUIPOS);
        agregarOpcion("Competencias y Partidos", COMPETENCIAS);
        agregarOpcion("Torneos internos", TORNEOS);
        agregarBotonVolver("Volver al menú");
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case DEPORTES:
                tablero.mostrar(new PanelDeportes(tablero));
                break;
            case EQUIPOS:
                tablero.mostrar(new PanelEquipos(tablero));
                break;
            case COMPETENCIAS:
                tablero.mostrar(new PanelCompetencias(tablero));
                break;
            case TORNEOS:
                tablero.mostrar(new PanelTorneos(tablero));
                break;
            default:
                break;
        }
    }
}
