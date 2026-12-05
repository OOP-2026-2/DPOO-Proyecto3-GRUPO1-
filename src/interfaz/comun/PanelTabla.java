package interfaz.comun;

import java.awt.BorderLayout;
import java.awt.Component;

import javax.swing.JPanel;

import interfaz.PanelDashboard;

/*
 * Pantalla de consulta: una tabla en el centro y botones de acción abajo.
 * Encima de la tabla se pueden poner filtros o un resumen. refrescar() vuelve a llenar
 * la tabla con el estado actual del modelo.
 */
@SuppressWarnings("serial")
public abstract class PanelTabla<T> extends PanelBase {
    protected final TablaDatos<T> tabla;
    private final JPanel centro;

    protected PanelTabla(PanelDashboard tablero, String titulo, String... columnas) {
        super(tablero, titulo);
        tabla = new TablaDatos<T>(columnas);
        centro = new JPanel(new BorderLayout(5, 5));
        centro.add(tabla, BorderLayout.CENTER);
        add(centro);
    }

    protected void ponerEncimaDeLaTabla(Component componente) {
        centro.add(componente, BorderLayout.NORTH);
    }

    protected void ponerDebajoDeLaTabla(Component componente) {
        centro.add(componente, BorderLayout.SOUTH);
    }

    // Al actualizar se conserva la fila que el usuario tenía seleccionada
    @Override
    public void refrescar() {
        T seleccionado = tabla.getSeleccionado();
        tabla.limpiar();
        llenar();

        if (seleccionado != null) {
            tabla.seleccionar(seleccionado);
        }
    }

    protected abstract void llenar();
}
