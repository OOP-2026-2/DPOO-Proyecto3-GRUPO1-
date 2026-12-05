package interfaz.administrador;

import javax.swing.JSpinner;
import java.time.LocalDate;
import java.util.Arrays;

import javax.swing.JOptionPane;
import javax.swing.JTextField;

import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.PanelMenu;
import usuarios.Usuario;
import usuarios.tipos.EstudianteUniversidad;
import usuarios.tipos.ParticipanteExterno;
import usuarios.tipos.Socio;
import usuarios.tipos.empleados.Administrador;
import usuarios.tipos.empleados.Entrenador;
import usuarios.tipos.empleados.Fisioterapeuta;

// Boceto "Usuarios": registrar, consultar, turnos y solicitudes de cambio de turno
@SuppressWarnings("serial")
public class PanelModuloUsuarios extends PanelMenu {
    private static final String REGISTRAR = "REGISTRAR";
    private static final String CONSULTAR = "CONSULTAR";
    private static final String TURNOS = "TURNOS";
    private static final String SOLICITUDES = "SOLICITUDES";
    private static final String[] TIPOS = { "Socio", "Estudiante universitario", "Participante externo",
            "Entrenador", "Fisioterapeuta", "Administrador" };

    private final Administrador administrador;

    public PanelModuloUsuarios(PanelDashboard tablero, Administrador administrador) {
        super(tablero, "Usuarios");
        this.administrador = administrador;

        agregarOpcion("Registrar usuario", REGISTRAR);
        agregarOpcion("Consultar usuarios", CONSULTAR);
        agregarOpcion("Asignar y consultar turnos", TURNOS);
        agregarOpcion("Solicitudes de cambio de turno", SOLICITUDES);
        agregarBotonVolver("Volver al menú");
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case REGISTRAR:
                registrarUsuario();
                break;
            case CONSULTAR:
                tablero.mostrar(new PanelUsuarios(tablero));
                break;
            case TURNOS:
                tablero.mostrar(new PanelTurnos(tablero));
                break;
            case SOLICITUDES:
                tablero.mostrar(new PanelSolicitudesTurno(tablero, administrador));
                break;
            default:
                break;
        }
    }

    // Boceto: "formulario para elegir el tipo de usuario e ingresar datos"
    private void registrarUsuario() {
        Object tipo = JOptionPane.showInputDialog(this, "Tipo de usuario:", "Registrar usuario",
                JOptionPane.PLAIN_MESSAGE, null, TIPOS, TIPOS[0]);

        if (tipo == null) {
            return;
        }

        int indiceTipo = Arrays.asList(TIPOS).indexOf(tipo);
        Formulario formulario = new Formulario();
        JTextField id = formulario.texto("ID:");
        JTextField nombre = formulario.texto("Nombre:");
        JSpinner nacimiento = formulario.fecha("Fecha de nacimiento:", LocalDate.now().minusYears(20));
        JTextField login = formulario.texto("Login:");
        JTextField contrasena = formulario.texto("Contraseña:");
        JTextField extra1 = null;
        JTextField extra2 = null;

        if (indiceTipo == 1) {
            extra1 = formulario.texto("Universidad:");
            extra2 = formulario.texto("Correo institucional:");
        } else if (indiceTipo == 2) {
            extra1 = formulario.texto("Contacto:");
        } else if (indiceTipo == 3 || indiceTipo == 4) {
            extra1 = formulario.texto("Código de descuento:");
        }

        final JTextField campoExtra1 = extra1;
        final JTextField campoExtra2 = extra2;

        if (ejecutarFormulario("Registrar " + tipo, formulario, () -> {
            String textoId = Campos.texto(id.getText(), "ID");
            String textoNombre = Campos.texto(nombre.getText(), "Nombre");
            LocalDate fecha = Campos.leerFecha(nacimiento);
            String textoLogin = Campos.texto(login.getText(), "Login");
            String textoClave = Campos.texto(contrasena.getText(), "Contraseña");
            Usuario usuario;

            switch (indiceTipo) {
                case 0:
                    usuario = new Socio(textoId, textoNombre, fecha, textoLogin, textoClave);
                    break;
                case 1:
                    usuario = new EstudianteUniversidad(textoId, textoNombre, fecha, textoLogin, textoClave,
                            Campos.texto(campoExtra1.getText(), "Universidad"),
                            Campos.texto(campoExtra2.getText(), "Correo institucional"));
                    break;
                case 2:
                    usuario = new ParticipanteExterno(textoId, textoNombre, fecha, textoLogin, textoClave,
                            Campos.texto(campoExtra1.getText(), "Contacto"));
                    break;
                case 3:
                    usuario = new Entrenador(textoId, textoNombre, fecha, textoLogin, textoClave,
                            Campos.texto(campoExtra1.getText(), "Código de descuento"));
                    break;
                case 4:
                    usuario = new Fisioterapeuta(textoId, textoNombre, fecha, textoLogin, textoClave,
                            Campos.texto(campoExtra1.getText(), "Código de descuento"));
                    break;
                default:
                    usuario = new Administrador(textoId, textoNombre, fecha, textoLogin, textoClave);
            }

            getClub().registrarUsuario(usuario);
        })) {
            exito(tipo + " registrado correctamente.");
        }
    }

    // Nombre del tipo de un usuario, compartido con las tablas de usuarios y turnos
    static String nombreTipo(Usuario usuario) {
        if (usuario instanceof Socio) {
            return TIPOS[0];
        }

        if (usuario instanceof EstudianteUniversidad) {
            return TIPOS[1];
        }

        if (usuario instanceof ParticipanteExterno) {
            return TIPOS[2];
        }

        if (usuario instanceof Entrenador) {
            return TIPOS[3];
        }

        if (usuario instanceof Fisioterapeuta) {
            return TIPOS[4];
        }

        return TIPOS[5];
    }
}
