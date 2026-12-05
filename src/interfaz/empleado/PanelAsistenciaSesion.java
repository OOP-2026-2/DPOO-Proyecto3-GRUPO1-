package interfaz.empleado;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;

import clubdeportivo.entrenamientos.EstadoAsistencia;
import clubdeportivo.entrenamientos.RegistroAsistencia;
import clubdeportivo.entrenamientos.SesionEntrenamiento;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.PanelTabla;
import usuarios.tipos.Socio;
import usuarios.tipos.empleados.Entrenador;

/*
 * El entrenador marca la asistencia de cada socio habilitado y, si asistió o llegó tarde,
 * puede evaluarlo con una nota de 1 a 5 y un comentario.
 */
@SuppressWarnings("serial")
public class PanelAsistenciaSesion extends PanelTabla<Socio> {
    private static final String REGISTRAR = "REGISTRAR";

    private final Entrenador entrenador;
    private final SesionEntrenamiento sesion;

    public PanelAsistenciaSesion(PanelDashboard tablero, Entrenador entrenador, SesionEntrenamiento sesion) {
        super(tablero, "Asistencia - " + sesion.getFecha() + " " + sesion.getHoraInicio(), "Socio", "Asistencia",
                "Nota", "Comentario");
        this.entrenador = entrenador;
        this.sesion = sesion;
        agregarBoton("Registrar asistencia", REGISTRAR);
        agregarBotonVolver("Volver a mis sesiones");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Socio socio : sesion.getSociosHabilitados()) {
            RegistroAsistencia registro = sesion.buscarRegistro(socio);
            tabla.agregarFila(socio, socio.getNombre(), registro == null ? "Sin registro" : registro.getEstado(),
                    registro == null || registro.getNotaDesempeno() == null ? "" : registro.getNotaDesempeno(),
                    registro == null || registro.getComentario() == null ? "" : registro.getComentario());
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
        if (!REGISTRAR.equals(comando)) {
            return;
        }

        Socio socio = tabla.exigirSeleccion("un socio");
        Formulario formulario = new Formulario();
        formulario.nota("Socio: " + socio.getNombre());
        JComboBox<EstadoAsistencia> estado = formulario.lista("Asistencia:", new EstadoAsistencia[] {
                EstadoAsistencia.ASISTIO, EstadoAsistencia.TARDE, EstadoAsistencia.AUSENTE });
        JCheckBox evaluar = formulario.casilla("Evaluar su desempeño (solo si asistió o llegó tarde)");
        JTextField nota = formulario.texto("Nota de 1 a 5:");
        JTextField comentario = formulario.texto("Comentario:");
        final RegistroAsistencia[] registro = new RegistroAsistencia[1];

        if (ejecutarFormulario("Registrar asistencia", formulario, () -> {
            EstadoAsistencia elegido = (EstadoAsistencia) estado.getSelectedItem();
            Double valorNota = null;
            String textoComentario = null;

            if (evaluar.isSelected()) {
                if (elegido == EstadoAsistencia.AUSENTE) {
                    throw new IllegalArgumentException("Solo se evalúa a quien asistió o llegó tarde");
                }

                valorNota = Campos.decimal(nota.getText(), "La nota");
                textoComentario = Campos.textoOpcional(comentario.getText(), "El comentario");
            }

            registro[0] = getClub().registrarAsistenciaSesion(entrenador, sesion, socio, elegido, valorNota,
                    textoComentario);
        })) {
            exito("Registrado: " + registro[0]);
        }
    }
}
