package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import clubdeportivo.ClubDeportivo;
import clubdeportivo.torneos.ParticipanteTorneo;
import interfaz.administrador.PanelMenuAdministrador;
import interfaz.comun.Estilo;
import interfaz.comun.PanelBase;
import interfaz.empleado.PanelMenuEmpleado;
import interfaz.participante.PanelMenuParticipante;
import usuarios.Usuario;
import usuarios.tipos.Empleado;
import usuarios.tipos.empleados.Administrador;

/*
 * Tablero del usuario que inició sesión. Rol en MVC: «controlador» de la navegación.
 * Muestra el menú de su rol (boceto) y, encima, las pantallas que se van abriendo.
 * Recuerda las anteriores para "Volver al menú sin cerrar sesión" y guarda los datos
 * después de cada operación que cambia el modelo.
 */
public class PanelDashboard extends JPanel {
    private static final long serialVersionUID = 1L;

    private final ControladorAplicacion controlador;
    private final Usuario usuario;
    private final Runnable alCerrarSesion;
    private final Deque<JPanel> historial;
    private final JPanel contenido;

    public PanelDashboard(ControladorAplicacion controlador, Usuario usuario, Runnable alCerrarSesion) {
        super(new BorderLayout());
        this.controlador = controlador;
        this.usuario = usuario;
        this.alCerrarSesion = alCerrarSesion;
        this.historial = new ArrayDeque<JPanel>();

        JLabel encabezado = new JLabel(controlador.nombreRol(usuario) + " · " + usuario.getNombre());
        encabezado.setForeground(Color.WHITE);
        Estilo.negrita(encabezado);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(new Color(20, 70, 150));
        barra.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        barra.add(encabezado, BorderLayout.WEST);
        add(barra, BorderLayout.NORTH);

        contenido = new JPanel(new BorderLayout());
        add(contenido, BorderLayout.CENTER);
        mostrar(crearMenu());
    }

    // El tipo del usuario decide qué menú ve (un solo formulario de ingreso para todos)
    private JPanel crearMenu() {
        if (usuario instanceof Administrador) {
            return new PanelMenuAdministrador(this, (Administrador) usuario);
        }

        if (usuario instanceof Empleado) {
            return new PanelMenuEmpleado(this, (Empleado) usuario);
        }

        if (usuario instanceof ParticipanteTorneo) {
            return new PanelMenuParticipante(this, (ParticipanteTorneo) usuario);
        }

        throw new IllegalArgumentException("El usuario no tiene un rol con acceso a la aplicación");
    }

    // Abre una pantalla nueva encima de la actual
    public void mostrar(JPanel panel) {
        historial.push(panel);
        cambiarContenido(panel);
    }

    // Vuelve a la pantalla anterior y le pide que se actualice con el estado del modelo
    public void volver() {
        if (historial.size() > 1) {
            historial.pop();
        }

        JPanel anterior = historial.peek();

        if (anterior instanceof PanelBase) {
            ((PanelBase) anterior).refrescar();
        }

        cambiarContenido(anterior);
    }

    // "Cerrar sesión vuelve al formulario de ingreso"
    public void cerrarSesion() {
        guardarCambios();
        alCerrarSesion.run();
    }

    public void guardarCambios() {
        try {
            controlador.guardarDatos();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No fue posible guardar los datos: " + e.getMessage(),
                    "Error al guardar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cambiarContenido(JPanel panel) {
        contenido.removeAll();
        contenido.add(panel, BorderLayout.CENTER);
        contenido.revalidate();
        contenido.repaint();
    }

    public ClubDeportivo getClub() {
        return controlador.getClub();
    }

    public ControladorAplicacion getControlador() {
        return controlador;
    }

    public Usuario getUsuario() {
        return usuario;
    }
}
