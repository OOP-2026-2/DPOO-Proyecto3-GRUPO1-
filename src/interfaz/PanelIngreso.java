package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import interfaz.comun.Estilo;
import usuarios.Usuario;

// Pantalla de inicio de sesión: a la izquierda la marca del club, a la derecha el formulario
public class PanelIngreso extends JPanel {
    private static final long serialVersionUID = 1L;
    private final VentanaPrincipal ventana;
    private final ControladorAplicacion controlador;
    private final JTextField campoUsuario = new JTextField(22);
    private final JPasswordField campoContrasena = new JPasswordField(22);
    private final JButton botonIngresar = new JButton("Ingresar");
    private final JLabel error = new JLabel(" ");

    public PanelIngreso(VentanaPrincipal ventana, ControladorAplicacion controlador) {
        super(new GridLayout(1, 2));
        this.ventana = ventana;
        this.controlador = controlador;
        add(new PanelMarca());
        add(formulario());
    }

    private JComponent formulario() {
        Estilo.botonPrincipal(botonIngresar);
        botonIngresar.addActionListener(evento -> ingresar());
        error.setForeground(Estilo.ERROR);

        JPanel caja = new JPanel();
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        caja.setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));
        Estilo.tarjeta(caja);

        JLabel titulo = Estilo.titulo("Iniciar sesión", 26f);
        JLabel subtitulo = Estilo.ayuda("Ingresa con tu usuario del club");

        for (JComponent componente : new JComponent[] { titulo, subtitulo, campoUsuario,
                campoContrasena, botonIngresar, error }) {
            componente.setAlignmentX(LEFT_ALIGNMENT);
        }
        for (JComponent campo : new JComponent[] { campoUsuario, campoContrasena, botonIngresar }) {
            campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            campo.setPreferredSize(new Dimension(300, 38));
        }

        caja.add(titulo);
        caja.add(Box.createVerticalStrut(4));
        caja.add(subtitulo);
        caja.add(Box.createVerticalStrut(28));
        caja.add(etiqueta("Usuario", campoUsuario));
        caja.add(Box.createVerticalStrut(6));
        caja.add(campoUsuario);
        caja.add(Box.createVerticalStrut(16));
        caja.add(etiqueta("Contraseña", campoContrasena));
        caja.add(Box.createVerticalStrut(6));
        caja.add(campoContrasena);
        caja.add(Box.createVerticalStrut(24));
        caja.add(botonIngresar);
        caja.add(Box.createVerticalStrut(10));
        caja.add(error);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.add(caja);
        return centro;
    }

    private static JLabel etiqueta(String texto, JComponent campo) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setLabelFor(campo);
        Estilo.negrita(etiqueta);
        etiqueta.setAlignmentX(LEFT_ALIGNMENT);
        return etiqueta;
    }

    public JButton getBotonIngresar() {
        return botonIngresar;
    }

    public void enfocar() {
        campoUsuario.requestFocusInWindow();
    }

    private void ingresar() {
        char[] contrasena = campoContrasena.getPassword();
        Usuario usuario;
        try {
            usuario = controlador.iniciarSesion(campoUsuario.getText().trim(), new String(contrasena));
        } catch (IllegalStateException excepcion) {
            JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Inicio de sesión",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } finally {
            Arrays.fill(contrasena, '\0');
            campoContrasena.setText("");
        }
        if (usuario == null) {
            error.setText("Usuario o contraseña incorrectos.");
            campoContrasena.requestFocusInWindow();
            return;
        }
        ventana.mostrarDashboard(usuario);
    }

    // Mitad izquierda: degradado azul con el nombre del club
    private static class PanelMarca extends JPanel {
        private static final long serialVersionUID = 1L;

        PanelMarca() {
            super(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));
            JPanel textos = new JPanel(new GridLayout(0, 1, 0, 6));
            textos.setOpaque(false);
            JLabel nombre = Estilo.titulo("Club Deportivo Séneca", 34f);
            JLabel lema = new JLabel("Torneos, entrenamientos, reservas y tienda en un solo lugar.");
            lema.setFont(lema.getFont().deriveFont(16f));
            nombre.setForeground(Color.WHITE);
            lema.setForeground(new Color(220, 232, 250));
            textos.add(nombre);
            textos.add(lema);
            add(textos, BorderLayout.SOUTH);
        }

        @Override
        protected void paintComponent(Graphics grafico) {
            Graphics2D g = (Graphics2D) grafico.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(20, 70, 150), getWidth(), getHeight(),
                    new Color(40, 150, 200)));
            g.fillRect(0, 0, getWidth(), getHeight());
            // Círculos decorativos
            g.setColor(new Color(255, 255, 255, 25));
            g.fillOval(getWidth() - 260, -120, 420, 420);
            g.fillOval(-140, getHeight() / 3, 320, 320);
            g.dispose();
        }
    }
}
