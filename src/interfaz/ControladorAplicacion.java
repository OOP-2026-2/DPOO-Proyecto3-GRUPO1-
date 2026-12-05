package interfaz;

import java.io.IOException;
import java.util.List;
import clubdeportivo.ClubDeportivo;
import usuarios.Usuario;
import usuarios.tipos.Empleado;
import usuarios.tipos.Socio;
import usuarios.tipos.empleados.Administrador;
import usuarios.tipos.empleados.Entrenador;
import utilidades.persistencia.PersistenciaClub;

// Controlador de la interfaz gráfica: carga y guarda los datos con la persistencia, maneja la sesión
// y entrega el ClubDeportivo a las secciones, que llaman al modelo directamente.
public class ControladorAplicacion {
    private final PersistenciaClub persistencia;
    private ClubDeportivo club;
    private Usuario usuarioActual;

    public ControladorAplicacion(PersistenciaClub persistencia) {
        this.persistencia = persistencia;
    }

    public void cargarDatos() throws IOException {
        ClubDeportivo datosCargados = new ClubDeportivo();
        persistencia.cargar(datosCargados);
        club = datosCargados;
        usuarioActual = null;
    }

    public Usuario iniciarSesion(String usuario, String contrasena) {
        if (club == null) {
            throw new IllegalStateException("Primero hay que cargar los datos del club.");
        }
        usuarioActual = club.autenticar(usuario, contrasena);
        return usuarioActual;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public void cerrarSesion() {
        usuarioActual = null;
    }

    public ClubDeportivo getClub() {
        return club;
    }

    public boolean requiereAdministradorInicial() {
        for (Usuario usuario : club.getUsuarios()) {
            if (usuario instanceof Administrador) {
                return false;
            }
        }
        return true;
    }

    public void registrarAdministradorInicial(Administrador administrador) throws IOException {
        if (!requiereAdministradorInicial()) {
            throw new IllegalStateException("Ya existe un administrador.");
        }
        club.registrarUsuario(administrador);
        guardarDatos();
    }

    // Líneas de los archivos que la última carga no pudo leer (vacía si todo se cargó)
    public List<String> getLineasOmitidas() {
        return persistencia.getLineasOmitidas();
    }

    public void guardarDatos() throws IOException {
        persistencia.guardar(club);
    }

    public String nombreRol(Usuario usuario) {
        if (usuario instanceof Administrador) {
            return "Administrador";
        }
        if (usuario instanceof Entrenador) {
            return "Entrenador";
        }
        if (usuario instanceof Empleado) {
            return "Empleado";
        }
        if (usuario instanceof Socio) {
            return "Socio";
        }
        return "Participante";
    }
}
