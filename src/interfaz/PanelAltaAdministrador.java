package interfaz;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import interfaz.comun.Campos;
import interfaz.comun.Estilo;
import interfaz.comun.Formulario;
import usuarios.tipos.empleados.Administrador;

// Primera ejecución sin administradores: se registra el primero antes de poder iniciar sesión
public class PanelAltaAdministrador extends JPanel {
    private static final long serialVersionUID = 1L;
    private final ControladorAplicacion controlador;
    private final Runnable continuar;
    private final JTextField identificacion = new JTextField(22);
    private final JTextField nombre = new JTextField(22);
    private final JSpinner nacimiento = Campos.fecha(LocalDate.now().minusYears(30));
    private final JTextField usuario = new JTextField(22);
    private final JPasswordField contrasena = new JPasswordField(22);

    public PanelAltaAdministrador(ControladorAplicacion controlador, Runnable continuar) {
        super(new GridBagLayout());
        this.controlador = controlador;
        this.continuar = continuar;

        JPanel caja = new JPanel(new BorderLayout(0, 16));
        caja.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        Estilo.tarjeta(caja);

        JPanel textos = new JPanel(new BorderLayout(0, 4));
        textos.setOpaque(false);
        JLabel titulo = Estilo.titulo("Registrar el primer administrador", 22f);
        JLabel ayuda = Estilo.ayuda("El club aún no tiene administradores. Crea uno para empezar.");
        textos.add(titulo, BorderLayout.NORTH);
        textos.add(ayuda, BorderLayout.CENTER);

        Formulario formulario = new Formulario()
                .agregar("Identificación", identificacion)
                .agregar("Nombre", nombre)
                .agregar("Fecha de nacimiento", nacimiento)
                .agregar("Usuario", usuario)
                .agregar("Contraseña", contrasena);
        formulario.setOpaque(false);

        JButton registrar = new JButton("Guardar y continuar");
        Estilo.botonPrincipal(registrar);
        registrar.addActionListener(evento -> registrar());

        caja.add(textos, BorderLayout.NORTH);
        caja.add(formulario, BorderLayout.CENTER);
        caja.add(registrar, BorderLayout.SOUTH);
        add(caja);
    }

    private void registrar() {
        char[] clave = contrasena.getPassword();
        try {
            if (controlador.requiereAdministradorInicial()) {
                controlador.registrarAdministradorInicial(new Administrador(
                        Campos.leerNombre(identificacion, "La identificación"),
                        Campos.leerNombre(nombre, "El nombre"), Campos.leerFecha(nacimiento),
                        Campos.leerNombre(usuario, "El usuario"),
                        Campos.leerNombre(new JTextField(new String(clave)), "La contraseña")));
            } else {
                controlador.guardarDatos();
            }
            continuar.run();
        } catch (IllegalArgumentException error) {
            mostrarError(error.getMessage());
        } catch (IOException error) {
            mostrarError("No se pudo guardar. Pulsa Guardar y continuar para reintentar. " + error.getMessage());
        } finally {
            Arrays.fill(clave, '\0');
            contrasena.setText("");
        }
    }

    private void mostrarError(String detalle) {
        JOptionPane.showMessageDialog(this, detalle, "Registro del administrador", JOptionPane.ERROR_MESSAGE);
    }
}
