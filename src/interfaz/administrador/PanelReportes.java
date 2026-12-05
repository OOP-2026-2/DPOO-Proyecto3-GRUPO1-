package interfaz.administrador;

import java.util.List;
import java.util.Map;

import javax.swing.JSpinner;

import clubdeportivo.deportes.DeporteConjunto;
import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.deportes.Equipo;
import clubdeportivo.deportes.InscripcionAcademia;
import clubdeportivo.deportes.InscripcionEquipo;
import clubdeportivo.torneos.BonoDescuento;
import clubdeportivo.torneos.EstadoTorneo;
import clubdeportivo.torneos.PremioMonetario;
import clubdeportivo.torneos.PremioTorneo;
import clubdeportivo.torneos.Torneo;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formato;
import interfaz.comun.Formulario;
import interfaz.comun.PanelMenu;
import interfaz.comun.TablaDatos;
import tiendaclub.inventario.MovimientoInventario;
import tiendaclub.inventario.TipoMovimiento;
import tiendaclub.ventas.ReporteVentas;
import tiendaclub.ventas.ResumenRubro;

// Boceto "Reportes" (más los tres reportes del Proyecto 2 que el boceto no tenía)
@SuppressWarnings("serial")
public class PanelReportes extends PanelMenu {
    private static final String ESTADOS = "ESTADOS";
    private static final String PARTICIPACION = "PARTICIPACION";
    private static final String PREMIOS = "PREMIOS";
    private static final String MOVIMIENTOS = "MOVIMIENTOS";
    private static final String VENTAS = "VENTAS";
    private static final String RANKING = "RANKING";
    private static final String SUSPENDIDOS = "SUSPENDIDOS";

    public PanelReportes(PanelDashboard tablero) {
        super(tablero, "Reportes");
        agregarOpcion("Torneos por estado", ESTADOS);
        agregarOpcion("Participación en torneos", PARTICIPACION);
        agregarOpcion("Premios y bonos", PREMIOS);
        agregarOpcion("Movimientos de inventario", MOVIMIENTOS);
        agregarOpcion("Ventas por rango de fechas", VENTAS);
        agregarOpcion("Ranking de equipos y academias", RANKING);
        agregarOpcion("Jugadores suspendidos", SUSPENDIDOS);
        agregarBotonVolver("Volver al menú");
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case ESTADOS:
                torneosPorEstado();
                break;
            case PARTICIPACION:
                participacion();
                break;
            case PREMIOS:
                premiosYBonos();
                break;
            case MOVIMIENTOS:
                movimientos();
                break;
            case VENTAS:
                ventas();
                break;
            case RANKING:
                ranking();
                break;
            case SUSPENDIDOS:
                suspendidos();
                break;
            default:
                break;
        }
    }

    // Boceto: "Nombre, tipo y estado de cada torneo"
    private void torneosPorEstado() {
        TablaDatos<Torneo> reporte = new TablaDatos<Torneo>("Estado", "Torneo", "Tipo", "Fecha");
        StringBuilder resumen = new StringBuilder();

        for (EstadoTorneo estado : EstadoTorneo.values()) {
            List<Torneo> torneos = getClub().consultarTorneos(null, estado);
            resumen.append(estado).append(": ").append(torneos.size()).append("   ");

            for (Torneo torneo : torneos) {
                reporte.agregarFila(torneo, estado, torneo.getNombre(), torneo.getTipo(), torneo.getFechaInicio());
            }
        }

        resumen.append("Total de torneos: ").append(getClub().getTorneos().size());
        mostrarTabla("Torneos por estado", reporte, resumen.toString());
    }

    // Boceto: "Inscripciones por torneo y su estado"
    private void participacion() {
        TablaDatos<Torneo> reporte = new TablaDatos<Torneo>("Torneo", "Activas", "Retiradas", "Capacidad",
                "Ocupación");

        for (Torneo torneo : getClub().getTorneos()) {
            reporte.agregarFila(torneo, torneo.getNombre(), torneo.cantidadInscripcionesActivas(),
                    torneo.cantidadInscripcionesRetiradas(), torneo.getCapacidad(),
                    Formato.porcentaje(torneo.calcularPorcentajeOcupacion()));
        }

        mostrarTabla("Participación en torneos", reporte, null);
    }

    // Boceto: "Premios otorgados, quién los recibió y el estado de cada bono"
    private void premiosYBonos() {
        TablaDatos<PremioTorneo> reporte = new TablaDatos<PremioTorneo>("Torneo", "Premio");
        int premiosMonetarios = 0;
        int premiosEntregados = 0;
        int bonos = 0;
        int bonosDisponibles = 0;
        double valorPremios = 0;

        for (Torneo torneo : getClub().getTorneos()) {
            for (PremioTorneo premio : torneo.getPremiosOtorgados()) {
                reporte.agregarFila(premio, torneo.getNombre(), premio.getDescripcion());

                if (premio instanceof PremioMonetario) {
                    premiosMonetarios++;

                    if (premio.fueEntregado()) {
                        premiosEntregados++;
                        valorPremios += premio.getValor();
                    }
                } else if (premio instanceof BonoDescuento) {
                    bonos++;

                    if (((BonoDescuento) premio).estaDisponible()) {
                        bonosDisponibles++;
                    }
                }
            }
        }

        mostrarTabla("Premios y bonos", reporte, "Premios en dinero: " + premiosMonetarios + " (entregados: "
                + premiosEntregados + ", valor entregado: " + Formato.dinero(valorPremios) + ")\n"
                + "Bonos generados: " + bonos + " (disponibles: " + bonosDisponibles
                + ", usados o vencidos: " + (bonos - bonosDisponibles) + ")");
    }

    // Boceto: "Historial de reabastecimientos, traslados y ventas"
    private void movimientos() {
        TablaDatos<MovimientoInventario> reporte = new TablaDatos<MovimientoInventario>("Fecha", "Tipo",
                "Producto", "Cantidad", "Origen", "Destino");

        for (MovimientoInventario movimiento : getClub().getTienda().getMovimientosInventario()) {
            reporte.agregarFila(movimiento, movimiento.getFecha(), movimiento.getTipo(),
                    movimiento.getProducto().getNombre(), movimiento.getCantidad(),
                    movimiento.getOrigen() == null ? "" : movimiento.getOrigen().getNombre(),
                    movimiento.getDestino() == null ? "" : movimiento.getDestino().getNombre());
        }

        StringBuilder resumen = new StringBuilder();

        for (TipoMovimiento tipo : TipoMovimiento.values()) {
            resumen.append(tipo).append(": ").append(getClub().getTienda().contarUnidadesMovidas(tipo)).append(" unidades   ");
        }

        mostrarTabla("Movimientos de inventario", reporte, resumen.toString());
    }

    // El usuario escoge el rango; se informa entre qué fechas hay ventas registradas
    private void ventas() {
        if (getClub().getTienda().getVentas().isEmpty()) {
            throw new IllegalStateException("No hay ventas registradas");
        }

        Formulario formulario = new Formulario();
        formulario.nota("Hay " + getClub().getTienda().getVentas().size() + " ventas registradas entre el "
                + getClub().getTienda().getFechaPrimeraVenta() + " y el " + getClub().getTienda().getFechaUltimaVenta() + ".");
        JSpinner desde = formulario.fecha("Fecha inicial:", getClub().getTienda().getFechaPrimeraVenta());
        JSpinner hasta = formulario.fecha("Fecha final:", getClub().getTienda().getFechaUltimaVenta());
        final ReporteVentas[] reporte = new ReporteVentas[1];

        if (!ejecutarFormulario("Reporte de ventas", formulario, () -> reporte[0] = getClub().getTienda().generarReporteVentas(
                Campos.leerFecha(desde), Campos.leerFecha(hasta)))) {
            return;
        }

        TablaDatos<ResumenRubro> tabla = new TablaDatos<ResumenRubro>("Rubro", "Ventas", "Subtotal",
                "Descuentos", "Impuestos", "Propinas", "Dinero recibido");

        for (ResumenRubro rubro : reporte[0].getRubros()) {
            tabla.agregarFila(rubro, rubro.getRubro(), rubro.getCantidadVentas(), Formato.dinero(rubro.getSubtotal()),
                    Formato.dinero(rubro.getDescuentos()), Formato.dinero(rubro.getImpuestos()),
                    Formato.dinero(rubro.getCargosAdicionales()), Formato.dinero(rubro.getTotal()));
        }

        StringBuilder resumen = new StringBuilder("Ventas del " + reporte[0].getDesde() + " al "
                + reporte[0].getHasta() + ": " + reporte[0].getCantidadVentas()
                + " | Total recibido: " + Formato.dinero(reporte[0].getTotalVendido()));
        Map<String, Integer> unidades = reporte[0].getUnidadesPorTipoProducto();

        if (!unidades.isEmpty()) {
            resumen.append("\nPor tipo de producto (antes de descuentos e impuestos): ");

            for (Map.Entry<String, Integer> entrada : unidades.entrySet()) {
                resumen.append(entrada.getKey()).append(" ").append(entrada.getValue()).append(" unidades = ")
                        .append(Formato.dinero(reporte[0].getVentasPorTipoProducto().get(entrada.getKey())))
                        .append("   ");
            }
        }

        mostrarTabla("Ventas por rango de fechas (dinero por rubro)", tabla, resumen.toString());
    }

    private void ranking() {
        TablaDatos<Object> reporte = new TablaDatos<Object>("Ranking", "Deporte", "Posición", "Nombre",
                "Categoría o nivel", "Puntaje");

        for (DeporteConjunto deporte : getClub().getDeportesConjunto()) {
            int posicion = 1;

            for (Equipo equipo : getClub().consultarRankingEquipos(deporte)) {
                reporte.agregarFila(equipo, "Equipos", deporte.getNombre(), posicion++, equipo.getNombre(),
                        equipo.getCategoria(), equipo.getPuntajeHistorico());
            }
        }

        for (DeporteIndividual deporte : getClub().getDeportesIndividuales()) {
            int posicion = 1;

            for (InscripcionAcademia inscripcion : getClub().consultarRankingAcademia(deporte)) {
                reporte.agregarFila(inscripcion, "Academias", deporte.getNombre(), posicion++,
                        inscripcion.getSocio().getNombre(), inscripcion.getNivel(),
                        Formato.puntos(inscripcion.getPuntajeRanking()));
            }
        }

        mostrarTabla("Ranking de equipos y academias", reporte, null);
    }

    private void suspendidos() {
        TablaDatos<InscripcionEquipo> reporte = new TablaDatos<InscripcionEquipo>("Jugador", "Equipo",
                "Partidos oficiales por cumplir");

        for (InscripcionEquipo inscripcion : getClub().consultarJugadoresSuspendidos()) {
            reporte.agregarFila(inscripcion, inscripcion.getSocio().getNombre(), inscripcion.getEquipo().getNombre(),
                    inscripcion.getPartidosSuspension());
        }

        mostrarTabla("Jugadores suspendidos", reporte,
                reporte.getCantidad() == 0 ? "No hay jugadores suspendidos." : null);
    }
}
