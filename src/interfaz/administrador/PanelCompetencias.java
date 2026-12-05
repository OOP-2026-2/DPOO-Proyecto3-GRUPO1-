package interfaz.administrador;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import clubdeportivo.competencias.Competencia;
import clubdeportivo.competencias.FormatoCompetencia;
import clubdeportivo.competencias.InscripcionCompetencia;
import clubdeportivo.competencias.PosicionTabla;
import clubdeportivo.competencias.TipoCompetencia;
import clubdeportivo.deportes.Categoria;
import clubdeportivo.deportes.DeporteConjunto;
import clubdeportivo.deportes.Equipo;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.Listas;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import usuarios.tipos.Socio;

// Boceto: "Registrar competencias, inscribir equipos, gestionar nómina, programar partidos y resultados"
@SuppressWarnings("serial")
public class PanelCompetencias extends PanelTabla<Competencia> {
    private static final String REGISTRAR = "REGISTRAR";
    private static final String INSCRIBIR = "INSCRIBIR";
    private static final String DETALLE = "DETALLE";
    private static final String PARTIDOS = "PARTIDOS";

    public PanelCompetencias(PanelDashboard tablero) {
        super(tablero, "Competencias externas", "Competencia", "Año", "Organizador", "Tipo", "Formato",
                "Deporte", "Categoría", "Equipos del club");
        agregarBoton("Registrar competencia", REGISTRAR);
        agregarBoton("Inscribir equipo y nómina", INSCRIBIR);
        agregarBoton("Ver tabla y nóminas", DETALLE);
        agregarBoton("Partidos", PARTIDOS);
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Competencia competencia : getClub().getCompetencias()) {
            StringBuilder equipos = new StringBuilder();

            for (InscripcionCompetencia inscripcion : competencia.getInscripciones()) {
                equipos.append(equipos.length() == 0 ? "" : ", ").append(inscripcion.getEquipo().getNombre());
            }

            tabla.agregarFila(competencia, competencia.getNombre(), competencia.getAnio(),
                    competencia.getOrganizador(), competencia.getTipo(), competencia.getFormato(),
                    competencia.getDeporte().getNombre(), competencia.getCategoria(), equipos.toString());
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case REGISTRAR:
                registrarCompetencia();
                break;
            case INSCRIBIR:
                inscribirEquipo(tabla.exigirSeleccion("una competencia"));
                break;
            case DETALLE:
                verDetalle(tabla.exigirSeleccion("una competencia"));
                break;
            case PARTIDOS:
                tablero.mostrar(new PanelPartidos(tablero));
                break;
            default:
                break;
        }
    }

    private void registrarCompetencia() {
        if (getClub().getDeportesConjunto().isEmpty()) {
            throw new IllegalStateException("Primero debe registrar un deporte de conjunto");
        }

        Formulario formulario = new Formulario();
        JComboBox<Opcion<DeporteConjunto>> deporte = formulario.lista("Deporte:",
                Opcion.crear(getClub().getDeportesConjunto(), DeporteConjunto::getNombre));
        JTextField nombre = formulario.texto("Nombre de la competencia:");
        JTextField organizador = formulario.texto("Organizador:");
        JTextField anio = formulario.texto("Año:");
        JComboBox<Categoria> categoria = formulario.lista("Categoría:", Categoria.values());
        JComboBox<TipoCompetencia> tipo = formulario.lista("Tipo de competencia:", TipoCompetencia.values());
        JComboBox<FormatoCompetencia> formato = formulario.lista("Formato:", FormatoCompetencia.values());

        if (ejecutarFormulario("Registrar competencia", formulario, () ->
                getClub().registrarCompetencia(new Competencia(
                        Campos.texto(nombre.getText(), "Nombre"),
                        Campos.texto(organizador.getText(), "Organizador"),
                        Campos.entero(anio.getText(), "Año"),
                        (Categoria) categoria.getSelectedItem(),
                        (TipoCompetencia) tipo.getSelectedItem(),
                        (FormatoCompetencia) formato.getSelectedItem(),
                        Campos.seleccion(Opcion.<DeporteConjunto>valorDe(deporte.getSelectedItem()),
                                "un deporte"))))) {
            exito("Competencia registrada correctamente.");
        }
    }

    // Inscribe el equipo (si no lo estaba) y luego deja escoger quiénes van en la nómina
    private void inscribirEquipo(Competencia competencia) {
        Formulario formulario = new Formulario();
        JComboBox<Opcion<Equipo>> equipo = formulario.lista("Equipo del club:",
                Opcion.crear(Listas.equiposActivos(getClub()), Listas::describir));
        final InscripcionCompetencia[] inscripcion = new InscripcionCompetencia[1];

        if (!ejecutarFormulario("Inscribir equipo en " + competencia.getNombre(), formulario, () -> {
            Equipo elegido = Campos.seleccion(Opcion.<Equipo>valorDe(equipo.getSelectedItem()), "un equipo");
            inscripcion[0] = competencia.buscarInscripcion(elegido);

            if (inscripcion[0] == null) {
                inscripcion[0] = getClub().inscribirEquipoEnCompetencia(competencia, elegido);
            }
        })) {
            return;
        }

        tablero.guardarCambios();
        Equipo elegido = inscripcion[0].getEquipo();
        List<Socio> disponibles = new ArrayList<Socio>();

        for (Socio socio : elegido.getJugadoresHabilitados()) {
            if (!inscripcion[0].estaEnNomina(socio)) {
                disponibles.add(socio);
            }
        }

        if (!disponibles.isEmpty()) {
            List<Socio> nomina = elegirVarios("Nómina de " + elegido.getNombre(),
                    "Equipo inscrito (" + inscripcion[0].getEstado() + "). Seleccione los jugadores de la nómina"
                            + "<br>(Ctrl + clic para escoger varios; si la nómina queda vacía juegan todos):",
                    Opcion.crear(disponibles, Listas::describir));

            if (nomina != null) {
                for (Socio socio : nomina) {
                    getClub().agregarJugadorANomina(competencia, elegido, socio);
                }
            }
        }

        exito("Inscripción lista. Nómina: " + nombres(inscripcion[0].getNomina()));
    }

    private void verDetalle(Competencia competencia) {
        StringBuilder texto = new StringBuilder();
        texto.append(competencia.getNombre()).append(" ").append(competencia.getAnio())
                .append(" | Organiza: ").append(competencia.getOrganizador()).append("\n\nEquipos del club:\n");

        for (InscripcionCompetencia inscripcion : competencia.getInscripciones()) {
            texto.append("- ").append(inscripcion.getEquipo().getNombre()).append(" | ")
                    .append(inscripcion.getEstado()).append(" | Nómina: ")
                    .append(nombres(inscripcion.getNomina())).append("\n");
        }

        texto.append("\nTabla de posiciones:\n");
        int posicion = 1;

        for (PosicionTabla fila : competencia.obtenerTablaPosiciones()) {
            texto.append(String.format("%2d. %-28s PJ %2d  V %2d  E %2d  D %2d  Puntos %3d%n", posicion,
                    fila.getInstitucion(), fila.getPartidosJugados(), fila.getVictorias(),
                    fila.getEmpates(), fila.getDerrotas(), fila.getPuntos()));
            posicion++;
        }

        if (posicion == 1) {
            texto.append("Aún no hay partidos finalizados.\n");
        }

        mostrarTexto("Detalle de la competencia", texto.toString());
    }

    static String nombres(List<Socio> socios) {
        if (socios.isEmpty()) {
            return "sin jugadores (juegan todos los integrantes del equipo)";
        }

        StringBuilder texto = new StringBuilder();

        for (Socio socio : socios) {
            texto.append(texto.length() == 0 ? "" : ", ").append(socio.getNombre());
        }

        return texto.toString();
    }
}
