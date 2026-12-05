package interfaz.reportes;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import interfaz.PanelDashboard;
import interfaz.comun.PanelBase;

/*
 * Pantalla de una gráfica: filtros arriba, la gráfica (PanelGrafica) en el centro y una
 * explicación abajo. Rol en MVC: «controlador». Observa sus filtros (ActionListener en las listas,
 * ChangeListener en los selectores de fecha y número) y, cuando cambian, le pide los datos
 * al modelo (ServicioReportes) y se los entrega a la vista para que los dibuje.
 * Método plantilla: cada subclase solo define sus filtros y qué datos calcula.
 */
@SuppressWarnings("serial")
public abstract class PanelFiltrosGrafica extends PanelBase implements ChangeListener {
    protected static final String ACTUALIZAR = "ACTUALIZAR";

    protected final ServicioReportes servicio;
    private final PanelGrafica grafica;
    private final JPanel filtros;
    private final JLabel explicacion;

    protected PanelFiltrosGrafica(PanelDashboard tablero, String titulo, String explicacion) {
        super(tablero, titulo);
        servicio = new ServicioReportes(getClub());
        grafica = new PanelGrafica();
        grafica.setBorder(BorderFactory.createLineBorder(new java.awt.Color(210, 218, 230)));
        filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        this.explicacion = new JLabel("<html>" + explicacion + "</html>");

        JPanel centro = new JPanel(new BorderLayout(5, 8));
        centro.add(filtros, BorderLayout.NORTH);
        centro.add(grafica, BorderLayout.CENTER);
        centro.add(this.explicacion, BorderLayout.SOUTH);
        add(centro);

        agregarBoton("Actualizar", ACTUALIZAR);
        agregarBotonVolver("Volver a gráficas");
    }

    protected void agregarFiltro(String etiqueta, JComponent campo) {
        filtros.add(new JLabel(etiqueta));
        filtros.add(campo);

        if (campo instanceof JComboBox) {
            ((JComboBox<?>) campo).setActionCommand(ACTUALIZAR);
            ((JComboBox<?>) campo).addActionListener(this);
        } else if (campo instanceof JSpinner) {
            ((JSpinner) campo).addChangeListener(this);
        }
    }

    protected void agregarAviso(JComponent componente) {
        filtros.add(componente);
    }

    @Override
    public void stateChanged(ChangeEvent evento) {
        actionPerformed(new java.awt.event.ActionEvent(evento.getSource(), 0, ACTUALIZAR));
    }

    @Override
    protected void ejecutarAccion(String comando) {
        if (ACTUALIZAR.equals(comando)) {
            actualizar();
        }
    }

    // Los datos se calculan cada vez desde el club: la gráfica siempre refleja el estado actual
    protected void actualizar() {
        grafica.mostrar(calcularDatos(), getTipo());
    }

    @Override
    public void refrescar() {
        actualizar();
    }

    protected abstract DatosGrafica calcularDatos();

    protected abstract TipoGrafica getTipo();
}
