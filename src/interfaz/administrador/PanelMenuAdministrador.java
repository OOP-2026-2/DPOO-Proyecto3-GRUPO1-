package interfaz.administrador;

import interfaz.PanelDashboard;
import interfaz.comun.PanelMenu;
import interfaz.reportes.PanelMenuGraficas;
import usuarios.tipos.empleados.Administrador;

// Boceto "Menú del Administrador": cada botón abre las opciones de su módulo
@SuppressWarnings("serial")
public class PanelMenuAdministrador extends PanelMenu {
    private static final String USUARIOS = "USUARIOS";
    private static final String DEPORTES = "DEPORTES";
    private static final String INSTALACIONES = "INSTALACIONES";
    private static final String INVENTARIO = "INVENTARIO";
    private static final String REPORTES = "REPORTES";
    private static final String GRAFICAS = "GRAFICAS";
    private static final String CERRAR_SESION = "CERRAR_SESION";

    private final Administrador administrador;

    public PanelMenuAdministrador(PanelDashboard tablero, Administrador administrador) {
        super(tablero, "Menú del Administrador - " + administrador.getNombre());
        this.administrador = administrador;

        agregarOpcion("Usuarios", USUARIOS);
        agregarOpcion("Deportes y Competencias", DEPORTES);
        agregarOpcion("Instalaciones y Entrenamientos", INSTALACIONES);
        agregarOpcion("Inventario y Pagos", INVENTARIO);
        agregarOpcion("Reportes", REPORTES);
        agregarOpcion("Gráficas", GRAFICAS);
        agregarBoton("Cerrar sesión", CERRAR_SESION);
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case USUARIOS:
                tablero.mostrar(new PanelModuloUsuarios(tablero, administrador));
                break;
            case DEPORTES:
                tablero.mostrar(new PanelModuloDeportes(tablero));
                break;
            case INSTALACIONES:
                tablero.mostrar(new PanelModuloInstalaciones(tablero));
                break;
            case INVENTARIO:
                tablero.mostrar(new PanelModuloInventario(tablero, administrador));
                break;
            case REPORTES:
                tablero.mostrar(new PanelReportes(tablero));
                break;
            case GRAFICAS:
                tablero.mostrar(new PanelMenuGraficas(tablero));
                break;
            case CERRAR_SESION:
                tablero.cerrarSesion();
                break;
            default:
                break;
        }
    }
}
