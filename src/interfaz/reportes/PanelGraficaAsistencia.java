package interfaz.reportes;

import java.time.DayOfWeek;
import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JSpinner;

import clubdeportivo.deportes.Equipo;
import clubdeportivo.entrenamientos.SesionEntrenamiento;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.Listas;
import interfaz.comun.Opcion;

// Líneas: asistencia de un equipo a sus entrenamientos durante varias semanas
@SuppressWarnings("serial")
public class PanelGraficaAsistencia extends PanelFiltrosGrafica {
    private static final int SEMANAS = 8;

    private final JComboBox<Opcion<Equipo>> equipo;
    private final JSpinner semanaInicial;
    private final JSpinner semanas;

    public PanelGraficaAsistencia(PanelDashboard tablero) {
        super(tablero, "Asistencia semanal a entrenamientos",
                "Cada punto es el número de asistencias (asistió o llegó tarde) del equipo en una semana. "
                        + "Una semana sin registros de asistencia no se dibuja (no es lo mismo que cero asistentes).");
        equipo = Formulario.crearLista(Opcion.crear(getClub().getEquipos(), Listas::describir));
        semanaInicial = Campos.fecha(semanaInicialSugerida());
        semanas = Campos.numero(SEMANAS, 1, 52);
        agregarFiltro("Equipo:", equipo);
        agregarFiltro("Primera semana desde:", semanaInicial);
        agregarFiltro("Número de semanas:", semanas);
        actualizar();
    }

    // Las semanas que terminan en la última sesión con asistencia registrada
    private LocalDate semanaInicialSugerida() {
        LocalDate ultima = null;

        for (SesionEntrenamiento sesion : getClub().getSesionesEntrenamiento()) {
            if (!sesion.getRegistros().isEmpty() && (ultima == null || sesion.getFecha().isAfter(ultima))) {
                ultima = sesion.getFecha();
            }
        }

        LocalDate base = ultima == null ? LocalDate.now() : ultima;
        return base.with(DayOfWeek.MONDAY).minusWeeks(SEMANAS - 1);
    }

    @Override
    protected DatosGrafica calcularDatos() {
        return servicio.resumirAsistencia(Opcion.<Equipo>valorDe(equipo.getSelectedItem()),
                Campos.leerFecha(semanaInicial), Campos.leerNumero(semanas));
    }

    @Override
    protected TipoGrafica getTipo() {
        return TipoGrafica.LINEAS;
    }
}
