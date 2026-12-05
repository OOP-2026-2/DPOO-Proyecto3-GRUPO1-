package interfaz.administrador;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;

import clubdeportivo.deportes.Equipo;
import clubdeportivo.deportes.EstadoInscripcion;
import clubdeportivo.deportes.InscripcionEquipo;
import clubdeportivo.deportes.Posicion;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.Listas;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import usuarios.tipos.Socio;

// Integrantes de un equipo: agregar o retirar miembros y ver si cumple el mínimo del deporte
@SuppressWarnings("serial")
public class PanelMiembrosEquipo extends PanelTabla<InscripcionEquipo> {
    private static final String AGREGAR = "AGREGAR";
    private static final String RETIRAR = "RETIRAR";

    private final Equipo equipo;
    private final JLabel estadoPlantilla;

    public PanelMiembrosEquipo(PanelDashboard tablero, Equipo equipo) {
        super(tablero, "Integrantes de " + equipo.getNombre(), "ID", "Socio", "Posición", "Camiseta", "Estado");
        this.equipo = equipo;
        estadoPlantilla = new JLabel();
        ponerEncimaDeLaTabla(estadoPlantilla);
        agregarBoton("Agregar miembro", AGREGAR);
        agregarBoton("Retirar miembro", RETIRAR);
        agregarBotonVolver("Volver a equipos");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (InscripcionEquipo inscripcion : equipo.getInscripciones()) {
            if (inscripcion.getEstado() != EstadoInscripcion.RETIRADA) {
                tabla.agregarFila(inscripcion, inscripcion.getSocio().getId(), inscripcion.getSocio().getNombre(),
                        inscripcion.getPosicion(), inscripcion.getNumeroCamiseta(),
                        inscripcion.getEstado() + (inscripcion.estaSuspendida()
                                ? " (" + inscripcion.getPartidosSuspension() + " partido(s))" : ""));
            }
        }

        int habilitados = equipo.getJugadoresHabilitados().size();
        estadoPlantilla.setText(equipo.cumpleMinimoJugadores()
                ? "Integrantes: " + equipo.contarMiembros() + "/" + equipo.getCupoMaximo() + ". Tiene "
                        + habilitados + " jugadores habilitados: cumple el mínimo del deporte."
                : "Aviso: no hay miembros suficientes. Tiene " + habilitados + " habilitados y "
                        + equipo.getDeporte().getNombre() + " exige " + equipo.getDeporte().getMinimoJugadores()
                        + " (faltan " + equipo.calcularJugadoresFaltantes() + ").");
    }

    @Override
    protected void ejecutarAccion(String comando) {
        if (AGREGAR.equals(comando)) {
            agregarMiembro();
        } else if (RETIRAR.equals(comando)) {
            InscripcionEquipo inscripcion = tabla.exigirSeleccion("un integrante");

            if (confirmar("¿Retirar a " + inscripcion.getSocio().getNombre() + " del equipo?")) {
                getClub().retirarSocioDeEquipo(inscripcion.getSocio(), equipo);
                exito(inscripcion.getSocio().getNombre() + " fue retirado del equipo.");
            }
        }
    }

    private void agregarMiembro() {
        if (!equipo.tieneCupo()) {
            throw new IllegalStateException("El equipo completó su cupo máximo");
        }

        Formulario formulario = new Formulario();
        JComboBox<Opcion<Socio>> socio = formulario.lista("Socio:",
                Opcion.crear(Listas.socios(getClub()), Listas::describir));
        JComboBox<Opcion<Posicion>> posicion = formulario.lista("Posición:",
                Opcion.crear(equipo.getDeporte().getPosiciones(), p -> p.toString()));
        JTextField camiseta = formulario.texto("Número de camiseta:");

        if (ejecutarFormulario("Agregar miembro a " + equipo.getNombre(), formulario, () ->
                getClub().inscribirSocioEnEquipo(
                        Campos.seleccion(Opcion.<Socio>valorDe(socio.getSelectedItem()), "un socio"),
                        equipo,
                        Campos.seleccion(Opcion.<Posicion>valorDe(posicion.getSelectedItem()), "una posición"),
                        Campos.entero(camiseta.getText(), "Número de camiseta")))) {
            exito("El socio quedó inscrito en " + equipo.getNombre() + ".");
        }
    }
}
