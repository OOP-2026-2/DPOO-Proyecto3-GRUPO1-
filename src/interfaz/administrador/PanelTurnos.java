package interfaz.administrador;

import java.time.LocalTime;
import javax.swing.JSpinner;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;

import clubdeportivo.turnos.DiaSemana;
import clubdeportivo.turnos.Turno;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import usuarios.Usuario;
import usuarios.tipos.Empleado;

// Boceto: "Lista de empleados, sus turnos y un botón para asignar uno"
@SuppressWarnings("serial")
public class PanelTurnos extends PanelTabla<Empleado> {
    private static final String ASIGNAR = "ASIGNAR";

    public PanelTurnos(PanelDashboard tablero) {
        super(tablero, "Turnos de empleados", "ID", "Empleado", "Tipo", "Día", "Hora de inicio", "Hora de fin");
        agregarBoton("Asignar turno", ASIGNAR);
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Empleado empleado : empleados()) {
            if (empleado.getTurnos().isEmpty()) {
                tabla.agregarFila(empleado, empleado.getId(), empleado.getNombre(),
                        PanelModuloUsuarios.nombreTipo(empleado), "Sin turnos", "", "");
            }

            for (Turno turno : empleado.getTurnos()) {
                tabla.agregarFila(empleado, empleado.getId(), empleado.getNombre(),
                        PanelModuloUsuarios.nombreTipo(empleado), turno.getDiaSemana(),
                        turno.getHoraInicio(), turno.getHoraFin());
            }
        }
    }

    private List<Empleado> empleados() {
        List<Empleado> empleados = new ArrayList<Empleado>();

        for (Usuario usuario : getClub().getUsuarios()) {
            if (usuario instanceof Empleado) {
                empleados.add((Empleado) usuario);
            }
        }

        return empleados;
    }

    @Override
    protected void ejecutarAccion(String comando) {
        if (!ASIGNAR.equals(comando)) {
            return;
        }

        Formulario formulario = new Formulario();
        JComboBox<Opcion<Empleado>> empleado = formulario.lista("Empleado:",
                Opcion.crear(empleados(), e -> e.getId() + " | " + e.getNombre()));

        // Si hay una fila seleccionada, se propone ese empleado
        if (tabla.getSeleccionado() != null) {
            for (int i = 0; i < empleado.getItemCount(); i++) {
                if (empleado.getItemAt(i).getValor() == tabla.getSeleccionado()) {
                    empleado.setSelectedIndex(i);
                }
            }
        }

        JComboBox<DiaSemana> dia = formulario.lista("Día de la semana:", DiaSemana.values());
        JSpinner inicio = formulario.hora("Hora de inicio:", LocalTime.of(8, 0));
        JSpinner fin = formulario.hora("Hora de finalización:", LocalTime.of(8, 0));

        if (ejecutarFormulario("Asignar turno", formulario, () -> getClub().asignarTurno(
                Campos.seleccion(Opcion.<Empleado>valorDe(empleado.getSelectedItem()), "un empleado"),
                new Turno((DiaSemana) dia.getSelectedItem(),
                        Campos.leerHora(inicio),
                        Campos.leerHora(fin))))) {
            exito("Turno asignado correctamente.");
        }
    }
}
