package interfaz.administrador;

import interfaz.PanelDashboard;
import interfaz.comun.Formato;
import interfaz.comun.PanelTabla;
import usuarios.Usuario;
import usuarios.tipos.Empleado;
import usuarios.tipos.EstudianteUniversidad;
import usuarios.tipos.ParticipanteExterno;
import usuarios.tipos.Socio;

// Boceto: "Tabla de usuarios registrados"
@SuppressWarnings("serial")
public class PanelUsuarios extends PanelTabla<Usuario> {

    public PanelUsuarios(PanelDashboard tablero) {
        super(tablero, "Usuarios registrados", "ID", "Nombre", "Tipo", "Login", "Nacimiento", "Detalle");
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Usuario usuario : getClub().getUsuarios()) {
            tabla.agregarFila(usuario, usuario.getId(), usuario.getNombre(),
                    PanelModuloUsuarios.nombreTipo(usuario), usuario.getLogin(),
                    usuario.getFechaNacimiento(), detalle(usuario));
        }
    }

    private String detalle(Usuario usuario) {
        if (usuario instanceof Empleado) {
            return "Código de descuento: " + ((Empleado) usuario).getCodigoDescuento();
        }

        if (usuario instanceof EstudianteUniversidad) {
            EstudianteUniversidad estudiante = (EstudianteUniversidad) usuario;
            return estudiante.getUniversidad() + " | " + estudiante.getCorreoInstitucional();
        }

        if (usuario instanceof ParticipanteExterno) {
            return "Contacto: " + ((ParticipanteExterno) usuario).getContacto();
        }

        if (usuario instanceof Socio) {
            return "Puntos de fidelidad: " + Formato.puntos(((Socio) usuario).getPuntosFidelidad());
        }

        return "";
    }

    @Override
    protected void ejecutarAccion(String comando) {
    }
}
