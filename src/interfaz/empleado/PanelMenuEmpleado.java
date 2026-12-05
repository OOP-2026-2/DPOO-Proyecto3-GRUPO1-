package interfaz.empleado;

import javax.swing.JTextArea;
import javax.swing.JTextField;

import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.PanelMenu;
import interfaz.compartido.PanelCompras;
import interfaz.compartido.PanelTorneosInscripciones;
import tiendaclub.inventario.SugerenciaProducto;
import usuarios.tipos.Empleado;
import usuarios.tipos.empleados.Entrenador;

// Boceto "Menú del Empleado"; un entrenador además ve sus sesiones de entrenamiento
@SuppressWarnings("serial")
public class PanelMenuEmpleado extends PanelMenu {
    private static final String TURNOS = "TURNOS";
    private static final String TORNEOS = "TORNEOS";
    private static final String SUGERIR = "SUGERIR";
    private static final String COMPRAS = "COMPRAS";
    private static final String ENTRENAMIENTOS = "ENTRENAMIENTOS";
    private static final String CERRAR_SESION = "CERRAR_SESION";

    private final Empleado empleado;

    public PanelMenuEmpleado(PanelDashboard tablero, Empleado empleado) {
        super(tablero, "Menú del Empleado - " + empleado.getNombre());
        this.empleado = empleado;
        agregarOpcion("Turnos y solicitudes", TURNOS);
        agregarOpcion("Torneos e inscripciones", TORNEOS);
        agregarOpcion("Sugerir producto", SUGERIR);
        agregarOpcion("Compras", COMPRAS);

        if (empleado instanceof Entrenador) {
            agregarOpcion("Mis entrenamientos", ENTRENAMIENTOS);
        }

        agregarBoton("Cerrar sesión", CERRAR_SESION);
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case TURNOS:
                tablero.mostrar(new PanelTurnosSolicitudes(tablero, empleado));
                break;
            case TORNEOS:
                tablero.mostrar(new PanelTorneosInscripciones(tablero, empleado, true));
                break;
            case SUGERIR:
                sugerirProducto();
                break;
            case COMPRAS:
                tablero.mostrar(new PanelCompras(tablero, empleado));
                break;
            case ENTRENAMIENTOS:
                tablero.mostrar(new PanelSesionesEntrenador(tablero, (Entrenador) empleado));
                break;
            case CERRAR_SESION:
                tablero.cerrarSesion();
                break;
            default:
                break;
        }
    }

    // Boceto "Sugerir producto": comprueba que ambos campos estén llenos y la deja pendiente
    private void sugerirProducto() {
        Formulario formulario = new Formulario();
        JTextField nombre = formulario.texto("Nombre del producto:");
        JTextArea descripcion = formulario.area("Descripción:");

        if (ejecutarFormulario("Sugerir producto", formulario, () ->
                getClub().getTienda().registrarSugerencia(new SugerenciaProducto(
                        Campos.texto(nombre.getText(), "El nombre del producto"),
                        Campos.textoLibre(descripcion.getText(), "La descripción"), empleado)))) {
            exito("Sugerencia enviada. Queda pendiente hasta que el administrador la revise.");
        }
    }
}
