package interfaz.administrador;

import interfaz.PanelDashboard;
import interfaz.comun.PanelMenu;
import usuarios.tipos.empleados.Administrador;

// Boceto "Inventario y Pagos"
@SuppressWarnings("serial")
public class PanelModuloInventario extends PanelMenu {
    private static final String PRODUCTOS = "PRODUCTOS";
    private static final String UBICACIONES = "UBICACIONES";
    private static final String EXISTENCIAS = "EXISTENCIAS";
    private static final String PAGOS = "PAGOS";

    private final Administrador administrador;

    public PanelModuloInventario(PanelDashboard tablero, Administrador administrador) {
        super(tablero, "Inventario y Pagos");
        this.administrador = administrador;
        agregarOpcion("Productos y sugerencias", PRODUCTOS);
        agregarOpcion("Ubicaciones e inventario", UBICACIONES);
        agregarOpcion("Reabastecer y trasladar", EXISTENCIAS);
        agregarOpcion("Pagos y mensualidades", PAGOS);
        agregarBotonVolver("Volver al menú");
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case PRODUCTOS:
                tablero.mostrar(new PanelProductos(tablero, administrador));
                break;
            case UBICACIONES:
                tablero.mostrar(new PanelInventario(tablero, false));
                break;
            case EXISTENCIAS:
                tablero.mostrar(new PanelInventario(tablero, true));
                break;
            case PAGOS:
                tablero.mostrar(new PanelPagos(tablero));
                break;
            default:
                break;
        }
    }
}
