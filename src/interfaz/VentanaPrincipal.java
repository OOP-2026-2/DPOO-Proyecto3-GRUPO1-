package interfaz;

import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import usuarios.Usuario;

// Ventana única de la aplicación. Cambia de pantalla según el momento:
// alta del primer administrador -> inicio de sesión -> dashboard del usuario.
public class VentanaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String TITULO = "Club Deportivo Séneca";
    private final ControladorAplicacion controlador;

    public VentanaPrincipal(ControladorAplicacion controlador) {
        super(TITULO);
        this.controlador = controlador;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1320, 820);
        setLocationRelativeTo(null);

        if (controlador.requiereAdministradorInicial()) {
            mostrarPanel(new PanelAltaAdministrador(controlador, this::mostrarIngreso));
        } else {
            mostrarIngreso();
        }
    }

    public void mostrarIngreso() {
        setTitle(TITULO);
        PanelIngreso panel = new PanelIngreso(this, controlador);
        mostrarPanel(panel);
        getRootPane().setDefaultButton(panel.getBotonIngresar());
        panel.enfocar();
    }

    // Boceto: la ventana muestra el rol, por ejemplo "Club Deportivo Séneca - Administrador"
    public void mostrarDashboard(Usuario usuario) {
        setTitle(TITULO + " - " + controlador.nombreRol(usuario));
        mostrarPanel(new PanelDashboard(controlador, usuario, () -> {
            controlador.cerrarSesion();
            mostrarIngreso();
        }));
    }

    public void mostrarPanel(JPanel panel) {
        getRootPane().setDefaultButton(null);
        setContentPane(panel);
        revalidate();
        repaint();
    }
}
