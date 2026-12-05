package interfaz.administrador;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import clubdeportivo.deportes.Categoria;
import clubdeportivo.deportes.DeporteConjunto;
import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.deportes.Equipo;
import clubdeportivo.deportes.InscripcionAcademia;
import clubdeportivo.deportes.Nivel;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formato;
import interfaz.comun.Formulario;
import interfaz.comun.Listas;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import interfaz.comun.TablaDatos;
import usuarios.tipos.Socio;

// Boceto: "Crear equipos, gestionar sus integrantes e inscribir socios en academias"
@SuppressWarnings("serial")
public class PanelEquipos extends PanelTabla<Equipo> {
    private static final String REGISTRAR = "REGISTRAR";
    private static final String MIEMBROS = "MIEMBROS";
    private static final String BAJA = "BAJA";
    private static final String ACADEMIA = "ACADEMIA";
    private static final String VER_ACADEMIAS = "VER_ACADEMIAS";

    public PanelEquipos(PanelDashboard tablero) {
        super(tablero, "Equipos y Academias", "Equipo", "Deporte", "Categoría", "Integrantes",
                "Habilitados", "Puntaje histórico", "Estado");
        agregarBoton("Registrar equipo", REGISTRAR);
        agregarBoton("Miembros del equipo", MIEMBROS);
        agregarBoton("Dar de baja", BAJA);
        agregarBoton("Inscribir socio en academia", ACADEMIA);
        agregarBoton("Ver academias", VER_ACADEMIAS);
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Equipo equipo : getClub().getEquipos()) {
            tabla.agregarFila(equipo, equipo.getNombre(), equipo.getDeporte().getNombre(),
                    equipo.getCategoria(), equipo.contarMiembros() + "/" + equipo.getCupoMaximo(),
                    equipo.getJugadoresHabilitados().size() + " (mínimo "
                            + equipo.getDeporte().getMinimoJugadores() + ")",
                    equipo.getPuntajeHistorico(), equipo.isActivo() ? "Activo" : "Dado de baja");
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case REGISTRAR:
                registrarEquipo();
                break;
            case MIEMBROS:
                tablero.mostrar(new PanelMiembrosEquipo(tablero, tabla.exigirSeleccion("un equipo")));
                break;
            case BAJA:
                darDeBaja(tabla.exigirSeleccion("un equipo"));
                break;
            case ACADEMIA:
                inscribirEnAcademia();
                break;
            case VER_ACADEMIAS:
                verAcademias();
                break;
            default:
                break;
        }
    }

    // El equipo se crea vacío y enseguida se abre la pantalla para registrar sus miembros
    private void registrarEquipo() {
        if (getClub().getDeportesConjunto().isEmpty()) {
            throw new IllegalStateException("Primero debe registrar un deporte de conjunto");
        }

        Formulario formulario = new Formulario();
        JComboBox<Opcion<DeporteConjunto>> deporte = formulario.lista("Deporte:",
                Opcion.crear(getClub().getDeportesConjunto(), d -> d.getNombre()
                        + " (mínimo " + d.getMinimoJugadores() + " jugadores)"));
        JTextField nombre = formulario.texto("Nombre del equipo:");
        JComboBox<Categoria> categoria = formulario.lista("Categoría:", Categoria.values());
        JTextField cupo = formulario.texto("Cupo máximo de integrantes:");
        final Equipo[] creado = new Equipo[1];

        if (ejecutarFormulario("Registrar equipo", formulario, () -> {
            creado[0] = new Equipo(Campos.texto(nombre.getText(), "Nombre del equipo"),
                    (Categoria) categoria.getSelectedItem(),
                    Campos.entero(cupo.getText(), "Cupo máximo"),
                    Campos.seleccion(Opcion.<DeporteConjunto>valorDe(deporte.getSelectedItem()), "un deporte"));
            getClub().registrarEquipo(creado[0]);
        })) {
            exito("Equipo registrado correctamente. Ahora registre sus miembros.");
            tablero.mostrar(new PanelMiembrosEquipo(tablero, creado[0]));
        }
    }

    private void darDeBaja(Equipo equipo) {
        if (!equipo.isActivo()) {
            throw new IllegalStateException("El equipo ya está dado de baja");
        }

        if (confirmar("¿Confirma que desea dar de baja a " + equipo.getNombre() + "?\n"
                + "Se retirarán sus inscripciones en torneos abiertos y en competencias.")) {
            getClub().darDeBajaEquipo(equipo);
            exito("El equipo " + equipo.getNombre() + " fue dado de baja.");
        }
    }

    private void inscribirEnAcademia() {
        if (getClub().getDeportesIndividuales().isEmpty()) {
            throw new IllegalStateException("Primero debe registrar un deporte individual");
        }

        Formulario formulario = new Formulario();
        JComboBox<Opcion<DeporteIndividual>> deporte = formulario.lista("Academia de:",
                Opcion.crear(getClub().getDeportesIndividuales(), d -> d.getNombre()));
        JComboBox<Opcion<Socio>> socio = formulario.lista("Socio:",
                Opcion.crear(Listas.socios(getClub()), Listas::describir));
        JComboBox<Nivel> nivel = formulario.lista("Nivel:", Nivel.values());

        if (ejecutarFormulario("Inscribir socio en academia", formulario, () ->
                getClub().inscribirSocioEnAcademia(
                        Campos.seleccion(Opcion.<Socio>valorDe(socio.getSelectedItem()), "un socio"),
                        Campos.seleccion(Opcion.<DeporteIndividual>valorDe(deporte.getSelectedItem()),
                                "una academia"),
                        (Nivel) nivel.getSelectedItem()))) {
            exito("El socio quedó inscrito en la academia.");
        }
    }

    private void verAcademias() {
        TablaDatos<InscripcionAcademia> academias = new TablaDatos<InscripcionAcademia>(
                "Academia", "Socio", "Nivel", "Puntaje de ranking", "Estado");

        for (DeporteIndividual deporte : getClub().getDeportesIndividuales()) {
            for (InscripcionAcademia inscripcion : deporte.getInscripciones()) {
                academias.agregarFila(inscripcion, deporte.getNombre(), inscripcion.getSocio().getNombre(),
                        inscripcion.getNivel(), Formato.puntos(inscripcion.getPuntajeRanking()),
                        inscripcion.getEstado());
            }
        }

        mostrarTabla("Academias de deportes individuales", academias, null);
    }
}
