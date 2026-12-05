package interfaz.reportes;

import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JSpinner;

import clubdeportivo.instalaciones.Instalacion;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.Opcion;

/*
 * Gráfica complementaria: minutos reservados por los socios en cada hora del día.
 * Responde una pregunta que las otras no cubren: en qué horarios se concentra la demanda de
 * instalaciones, para planear turnos de empleados, entrenamientos y precios de horas valle.
 */
@SuppressWarnings("serial")
public class PanelGraficaOcupacion extends PanelFiltrosGrafica {
    private final JComboBox<Opcion<Instalacion>> instalacion;
    private final JSpinner desde;
    private final JSpinner hasta;

    public PanelGraficaOcupacion(PanelDashboard tablero) {
        super(tablero, "Uso de instalaciones por hora del día",
                "Suma los minutos reservados en cada franja de una hora (una reserva de 10:30 a 11:30 aporta "
                        + "30 minutos a las 10 y 30 a las 11). Las barras más intensas marcan las horas pico.");
        LocalDate[] rango = servicio.rangoReservas();
        instalacion = Formulario.crearLista(Opcion.conTodos("Todas las instalaciones",
                getClub().getInstalaciones(), Instalacion::getId));
        desde = Campos.fecha(rango[0]);
        hasta = Campos.fecha(rango[1]);
        agregarFiltro("Instalación:", instalacion);
        agregarFiltro("Desde:", desde);
        agregarFiltro("Hasta:", hasta);
        actualizar();
    }

    @Override
    protected DatosGrafica calcularDatos() {
        return servicio.resumirReservas(Opcion.<Instalacion>valorDe(instalacion.getSelectedItem()),
                Campos.leerFecha(desde), Campos.leerFecha(hasta));
    }

    @Override
    protected TipoGrafica getTipo() {
        return TipoGrafica.OCUPACION;
    }
}
