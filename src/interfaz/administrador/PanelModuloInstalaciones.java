package interfaz.administrador;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;

import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.instalaciones.Instalacion;
import clubdeportivo.instalaciones.TipoInstalacion;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.Opcion;
import interfaz.comun.PanelMenu;

// Boceto "Instalaciones y entrenamientos"
@SuppressWarnings("serial")
public class PanelModuloInstalaciones extends PanelMenu {
    private static final String REGISTRAR = "REGISTRAR";
    private static final String CONSULTAR = "CONSULTAR";
    private static final String PROGRAMAR = "PROGRAMAR";
    private static final String SESIONES = "SESIONES";

    public PanelModuloInstalaciones(PanelDashboard tablero) {
        super(tablero, "Instalaciones y Entrenamientos");
        agregarOpcion("Registrar instalación", REGISTRAR);
        agregarOpcion("Consultar instalaciones", CONSULTAR);
        agregarOpcion("Programar entrenamiento", PROGRAMAR);
        agregarOpcion("Consultar entrenamientos", SESIONES);
        agregarBotonVolver("Volver al menú");
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case REGISTRAR:
                registrarInstalacion();
                break;
            case CONSULTAR:
                tablero.mostrar(new PanelInstalaciones(tablero));
                break;
            case PROGRAMAR:
                PanelSesiones sesiones = new PanelSesiones(tablero);
                tablero.mostrar(sesiones);
                sesiones.programarSesion();
                break;
            case SESIONES:
                tablero.mostrar(new PanelSesiones(tablero));
                break;
            default:
                break;
        }
    }

    // Boceto: "formulario con los datos del espacio, como su nombre y tipo"
    private void registrarInstalacion() {
        Formulario formulario = new Formulario();
        JTextField id = formulario.texto("ID de la instalación:");
        JComboBox<TipoInstalacion> tipo = formulario.lista("Tipo:", TipoInstalacion.values());
        JTextField capacidad = formulario.texto("Capacidad máxima:");
        JCheckBox techada = formulario.casilla("Es techada");
        JComboBox<Opcion<DeporteIndividual>> disciplina = formulario.lista("Deporte individual:",
                Opcion.conTodos("Ninguno", getClub().getDeportesIndividuales(), DeporteIndividual::getNombre));
        formulario.nota("Una cancha de conjunto no pertenece a un deporte individual.");

        if (ejecutarFormulario("Registrar instalación", formulario, () -> {
            TipoInstalacion tipoElegido = (TipoInstalacion) tipo.getSelectedItem();
            DeporteIndividual deporte = Opcion.valorDe(disciplina.getSelectedItem());

            if (tipoElegido == TipoInstalacion.CANCHA_CONJUNTO && deporte != null) {
                throw new IllegalArgumentException("Una cancha de conjunto no pertenece a un deporte individual");
            }

            getClub().registrarInstalacion(new Instalacion(Campos.texto(id.getText(), "ID"), tipoElegido,
                    Campos.entero(capacidad.getText(), "Capacidad máxima"), techada.isSelected(), deporte));
        })) {
            exito("Instalación registrada correctamente.");
        }
    }
}
