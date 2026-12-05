package interfaz.reportes;

import javax.swing.JLabel;
import javax.swing.JSpinner;

import interfaz.PanelDashboard;
import interfaz.comun.Campos;

// Barras: ingresos de tienda, cafetería y mensualidades en 5 días, sin impuestos
@SuppressWarnings("serial")
public class PanelGraficaIngresos extends PanelFiltrosGrafica {
    private final JSpinner inicio;
    private final JLabel rango;

    public PanelGraficaIngresos(PanelDashboard tablero) {
        super(tablero, "Ingresos de 5 días por rubro",
                "Compara lo que entró por tienda, cafetería y mensualidades en 5 días seguidos. A las ventas "
                        + "se les descuentan los impuestos y las propinas (que son del personal, no del club).");
        inicio = Campos.fecha(servicio.fechaUltimosIngresos().minusDays(4));
        rango = new JLabel();
        agregarFiltro("Primer día del rango:", inicio);
        agregarAviso(rango);
        actualizar();
    }

    @Override
    protected DatosGrafica calcularDatos() {
        rango.setText("(hasta el " + Campos.leerFecha(inicio).plusDays(4) + ")");
        return servicio.resumirIngresos(Campos.leerFecha(inicio));
    }

    @Override
    protected TipoGrafica getTipo() {
        return TipoGrafica.BARRAS;
    }
}
