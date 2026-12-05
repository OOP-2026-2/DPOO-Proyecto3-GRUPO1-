package interfaz.reportes;

import java.time.LocalDate;
import java.util.Arrays;

import javax.swing.JComboBox;
import javax.swing.JSpinner;

import clubdeportivo.competencias.TipoCompetencia;
import clubdeportivo.deportes.Equipo;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.Listas;
import interfaz.comun.Opcion;

// Pastel: victorias, derrotas y empates de un equipo en la temporada (partidos oficiales)
@SuppressWarnings("serial")
public class PanelGraficaResultados extends PanelFiltrosGrafica {
    private final JComboBox<Opcion<Equipo>> equipo;
    private final JComboBox<Opcion<TipoCompetencia>> tipo;
    private final JSpinner desde;
    private final JSpinner hasta;

    public PanelGraficaResultados(PanelDashboard tablero) {
        super(tablero, "Resultados de un equipo en la temporada",
                "Cuenta los partidos oficiales finalizados del equipo entre las dos fechas, según su marcador "
                        + "(club-rival). Filtros: equipo, tipo de competencia y rango de fechas de la temporada.");
        int anio = LocalDate.now().getYear();
        equipo = Formulario.crearLista(Opcion.crear(getClub().getEquipos(), Listas::describir));
        tipo = Formulario.crearLista(Opcion.conTodos("Todas las competencias",
                Arrays.asList(TipoCompetencia.values()), TipoCompetencia::name));
        desde = Campos.fecha(LocalDate.of(anio, 1, 1));
        hasta = Campos.fecha(LocalDate.of(anio, 12, 31));
        agregarFiltro("Equipo:", equipo);
        agregarFiltro("Tipo de competencia:", tipo);
        agregarFiltro("Desde:", desde);
        agregarFiltro("Hasta:", hasta);
        actualizar();
    }

    @Override
    protected DatosGrafica calcularDatos() {
        return servicio.resumirResultados(Opcion.<Equipo>valorDe(equipo.getSelectedItem()),
                Opcion.<TipoCompetencia>valorDe(tipo.getSelectedItem()), Campos.leerFecha(desde),
                Campos.leerFecha(hasta));
    }

    @Override
    protected TipoGrafica getTipo() {
        return TipoGrafica.PASTEL;
    }
}
