package interfaz.comun;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/*
 * Tabla de solo lectura (MVC dentro de Swing: el DefaultTableModel es el modelo de la JTable).
 * Además de los textos de cada fila guarda el objeto del dominio que representa, para que
 * la pantalla sepa sobre qué elemento actuar cuando el usuario selecciona una fila.
 */
@SuppressWarnings("serial")
public class TablaDatos<T> extends JScrollPane {
    private final DefaultTableModel modelo;
    private final JTable tabla;
    private final List<T> elementos;

    public TablaDatos(String... columnas) {
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);
        tabla.setFillsViewportHeight(true);
        elementos = new ArrayList<T>();
        setViewportView(tabla);
    }

    public void limpiar() {
        modelo.setRowCount(0);
        elementos.clear();
    }

    public void agregarFila(T elemento, Object... valores) {
        modelo.addRow(valores);
        elementos.add(elemento);
    }

    // Devuelve el elemento de la fila seleccionada o null si no hay selección
    public T getSeleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : elementos.get(tabla.convertRowIndexToModel(fila));
    }

    // Lanza una excepción con el mensaje que verá el usuario si no seleccionó nada
    public T exigirSeleccion(String queSeleccionar) {
        T seleccionado = getSeleccionado();

        if (seleccionado == null) {
            throw new IllegalArgumentException("Seleccione " + queSeleccionar + " en la tabla");
        }

        return seleccionado;
    }

    // Vuelve a seleccionar un elemento (por ejemplo, después de actualizar la tabla)
    public void seleccionar(T elemento) {
        int fila = elementos.indexOf(elemento);

        if (fila >= 0) {
            int vista = tabla.convertRowIndexToView(fila);
            tabla.setRowSelectionInterval(vista, vista);
        }
    }

    public int getCantidad() {
        return elementos.size();
    }

    public void agregarObservadorSeleccion(ListSelectionListener observador) {
        tabla.getSelectionModel().addListSelectionListener(observador);
    }

    public JTable getTabla() {
        return tabla;
    }
}
