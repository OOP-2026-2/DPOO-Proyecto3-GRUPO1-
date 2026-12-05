package interfaz.participante;

import clubdeportivo.deportes.Equipo;
import clubdeportivo.deportes.InscripcionAcademia;
import clubdeportivo.deportes.InscripcionEquipo;
import clubdeportivo.entrenamientos.RegistroAsistencia;
import clubdeportivo.entrenamientos.SesionEntrenamiento;
import clubdeportivo.membresias.PagoMensualidad;
import interfaz.PanelDashboard;
import interfaz.comun.Formato;
import interfaz.comun.PanelMenu;
import interfaz.comun.TablaDatos;
import usuarios.tipos.Socio;

// Consultas del socio que el boceto no tenía (opciones 14 a 16 de la consola del Proyecto 2)
@SuppressWarnings("serial")
public class PanelMiActividad extends PanelMenu {
    private static final String ACADEMIAS = "ACADEMIAS";
    private static final String SESIONES = "SESIONES";
    private static final String PAGOS = "PAGOS";

    private final Socio socio;

    public PanelMiActividad(PanelDashboard tablero, Socio socio) {
        super(tablero, "Mi actividad deportiva");
        this.socio = socio;
        agregarOpcion("Mis academias y equipos", ACADEMIAS);
        agregarOpcion("Mis entrenamientos y asistencia", SESIONES);
        agregarOpcion("Mis pagos de mensualidad", PAGOS);
        agregarBotonVolver("Volver al menú");
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case ACADEMIAS:
                academiasYEquipos();
                break;
            case SESIONES:
                sesiones();
                break;
            case PAGOS:
                pagos();
                break;
            default:
                break;
        }
    }

    private void academiasYEquipos() {
        TablaDatos<Object> tabla = new TablaDatos<Object>("Grupo", "Nombre", "Nivel o posición", "Detalle",
                "Puntaje", "Estado");

        for (InscripcionAcademia inscripcion : getClub().consultarAcademiasDe(socio)) {
            tabla.agregarFila(inscripcion, "Academia", inscripcion.getDeporte().getNombre(), inscripcion.getNivel(),
                    "", Formato.puntos(inscripcion.getPuntajeRanking()), inscripcion.getEstado());
        }

        for (InscripcionEquipo inscripcion : getClub().consultarEquiposDe(socio)) {
            Equipo equipo = inscripcion.getEquipo();
            tabla.agregarFila(inscripcion, "Equipo", equipo.getNombre() + (equipo.isActivo() ? "" : " (dado de baja)"),
                    inscripcion.getPosicion(), "Camiseta " + inscripcion.getNumeroCamiseta() + " | "
                            + equipo.getDeporte().getNombre() + ", " + equipo.getCategoria(),
                    equipo.getPuntajeHistorico(), inscripcion.getEstado() + (inscripcion.estaSuspendida()
                            ? " (" + inscripcion.getPartidosSuspension() + " partido(s))" : ""));
        }

        mostrarTabla("Mis academias y equipos", tabla, tabla.getCantidad() == 0
                ? "No estás inscrito en academias ni equipos." : null);
    }

    private void sesiones() {
        TablaDatos<SesionEntrenamiento> tabla = new TablaDatos<SesionEntrenamiento>("Fecha", "Horario", "Grupo",
                "Entrenador", "Mi asistencia", "Nota", "Comentario");

        for (SesionEntrenamiento sesion : getClub().consultarSesionesDe(socio)) {
            RegistroAsistencia registro = sesion.buscarRegistro(socio);
            tabla.agregarFila(sesion, sesion.getFecha(), sesion.getHoraInicio() + " - " + sesion.calcularHoraFin(),
                    sesion.getEquipo() != null ? sesion.getEquipo().getNombre()
                            : "Academia de " + sesion.getDeporteIndividual().getNombre(),
                    sesion.getEntrenador().getNombre(), registro == null ? "Sin registro" : registro.getEstado(),
                    registro == null || registro.getNotaDesempeno() == null ? "" : registro.getNotaDesempeno(),
                    registro == null || registro.getComentario() == null ? "" : registro.getComentario());
        }

        mostrarTabla("Mis entrenamientos", tabla, tabla.getCantidad() == 0
                ? "No tienes sesiones de entrenamiento." : null);
    }

    private void pagos() {
        TablaDatos<PagoMensualidad> tabla = new TablaDatos<PagoMensualidad>("Periodo", "Pagado el", "Valor");
        double total = 0;

        for (PagoMensualidad pago : getClub().consultarPagosDe(socio)) {
            tabla.agregarFila(pago, pago.getPeriodo(), pago.getFecha(), Formato.dinero(pago.getValor()));
            total += pago.getValor();
        }

        mostrarTabla("Mis pagos de mensualidad", tabla, "Total pagado: " + Formato.dinero(total));
    }
}
