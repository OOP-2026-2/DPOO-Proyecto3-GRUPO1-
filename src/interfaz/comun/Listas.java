package interfaz.comun;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import clubdeportivo.ClubDeportivo;
import clubdeportivo.deportes.Equipo;
import clubdeportivo.entrenamientos.SesionEntrenamiento;
import usuarios.Usuario;
import usuarios.tipos.Socio;
import usuarios.tipos.empleados.Entrenador;

// Listas del club que varias pantallas usan para llenar sus listas desplegables
public final class Listas {
    private Listas() {
    }

    public static List<Socio> socios(ClubDeportivo club) {
        List<Socio> socios = new ArrayList<Socio>();

        for (Usuario usuario : club.getUsuarios()) {
            if (usuario instanceof Socio) {
                socios.add((Socio) usuario);
            }
        }

        return socios;
    }

    public static List<Entrenador> entrenadores(ClubDeportivo club) {
        List<Entrenador> entrenadores = new ArrayList<Entrenador>();

        for (Usuario usuario : club.getUsuarios()) {
            if (usuario instanceof Entrenador) {
                entrenadores.add((Entrenador) usuario);
            }
        }

        return entrenadores;
    }

    public static List<Equipo> equiposActivos(ClubDeportivo club) {
        List<Equipo> equipos = new ArrayList<Equipo>();

        for (Equipo equipo : club.getEquipos()) {
            if (equipo.isActivo()) {
                equipos.add(equipo);
            }
        }

        return equipos;
    }

    // Sesiones en orden de fecha y hora (Comparator anónimo, guía 4.3)
    public static List<SesionEntrenamiento> ordenarPorFecha(List<SesionEntrenamiento> sesiones) {
        List<SesionEntrenamiento> ordenadas = new ArrayList<SesionEntrenamiento>(sesiones);
        Collections.sort(ordenadas, new Comparator<SesionEntrenamiento>() {
            @Override
            public int compare(SesionEntrenamiento una, SesionEntrenamiento otra) {
                int porFecha = una.getFecha().compareTo(otra.getFecha());
                return porFecha != 0 ? porFecha : una.getHoraInicio().compareTo(otra.getHoraInicio());
            }
        });
        return ordenadas;
    }

    public static String describir(Usuario usuario) {
        return usuario.getId() + " | " + usuario.getNombre();
    }

    public static String describir(Equipo equipo) {
        return equipo.getNombre() + " (" + equipo.getDeporte().getNombre() + ", " + equipo.getCategoria() + ")";
    }
}
