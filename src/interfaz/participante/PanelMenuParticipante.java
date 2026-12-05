package interfaz.participante;

import javax.swing.JButton;

import clubdeportivo.torneos.ParticipanteTorneo;
import interfaz.PanelDashboard;
import interfaz.comun.PanelMenu;
import interfaz.compartido.PanelCompras;
import interfaz.compartido.PanelTorneosInscripciones;
import usuarios.Comprador;
import usuarios.tipos.Socio;

/*
 * Boceto "Menú del Participante". Reservas, bonos y la actividad deportiva solo están
 * habilitados para socios; las compras, para quien puede comprar en el club.
 */
@SuppressWarnings("serial")
public class PanelMenuParticipante extends PanelMenu {
    private static final String TORNEOS = "TORNEOS";
    private static final String RESERVAS = "RESERVAS";
    private static final String COMPRAS = "COMPRAS";
    private static final String BONOS = "BONOS";
    private static final String ACTIVIDAD = "ACTIVIDAD";
    private static final String CERRAR_SESION = "CERRAR_SESION";

    private final ParticipanteTorneo participante;

    public PanelMenuParticipante(PanelDashboard tablero, ParticipanteTorneo participante) {
        super(tablero, "Menú del Participante - " + participante.getNombre());
        this.participante = participante;
        boolean esSocio = participante instanceof Socio;

        agregarOpcion("Torneos e inscripciones", TORNEOS);
        soloSi(agregarOpcion("Reservas", RESERVAS), esSocio, "Solo los socios pueden reservar instalaciones");
        soloSi(agregarOpcion("Compras", COMPRAS), participante instanceof Comprador,
                "Este tipo de participante no compra en la tienda ni en la cafetería");
        soloSi(agregarOpcion("Mis bonos", BONOS), esSocio, "Solo los socios reciben bonos de torneo");
        soloSi(agregarOpcion("Mi actividad deportiva", ACTIVIDAD), esSocio,
                "Academias, equipos, entrenamientos y mensualidades son de los socios");
        agregarBoton("Cerrar sesión", CERRAR_SESION);
    }

    private void soloSi(JButton boton, boolean habilitado, String motivo) {
        boton.setEnabled(habilitado);

        if (!habilitado) {
            boton.setToolTipText(motivo);
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case TORNEOS:
                tablero.mostrar(new PanelTorneosInscripciones(tablero, participante, false));
                break;
            case RESERVAS:
                tablero.mostrar(new PanelReservas(tablero, (Socio) participante));
                break;
            case COMPRAS:
                tablero.mostrar(new PanelCompras(tablero, (Comprador) participante));
                break;
            case BONOS:
                tablero.mostrar(new PanelMisBonos(tablero, (Socio) participante));
                break;
            case ACTIVIDAD:
                tablero.mostrar(new PanelMiActividad(tablero, (Socio) participante));
                break;
            case CERRAR_SESION:
                tablero.cerrarSesion();
                break;
            default:
                break;
        }
    }
}
