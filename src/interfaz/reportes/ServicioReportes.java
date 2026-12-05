package interfaz.reportes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import clubdeportivo.ClubDeportivo;
import clubdeportivo.competencias.TipoCompetencia;
import clubdeportivo.deportes.Equipo;
import clubdeportivo.entrenamientos.EstadoAsistencia;
import clubdeportivo.entrenamientos.RegistroAsistencia;
import clubdeportivo.entrenamientos.SesionEntrenamiento;
import clubdeportivo.instalaciones.Instalacion;
import clubdeportivo.instalaciones.Reserva;
import clubdeportivo.membresias.PagoMensualidad;
import clubdeportivo.partidos.Partido;
import clubdeportivo.partidos.PartidoOficial;
import tiendaclub.ventas.ReporteVentas;
import tiendaclub.ventas.ResumenRubro;
import tiendaclub.ventas.tipos.VentaCafeteria;
import tiendaclub.ventas.tipos.VentaTienda;

public class ServicioReportes {
    private final ClubDeportivo club;

    public ServicioReportes(ClubDeportivo club) {
        this.club = club;
    }

    public DatosGrafica resumirResultados(Equipo equipo, TipoCompetencia tipo, LocalDate desde, LocalDate hasta) {
        validarFechas(desde, hasta);
        if (equipo == null) {
            return sinDatos("Resultados del equipo");
        }
        double victorias = 0;
        double derrotas = 0;
        double empates = 0;
        for (Partido partido : club.getPartidos()) {
            if (!(partido instanceof PartidoOficial) || !partido.estaFinalizado()
                    || !enRango(partido.getFecha(), desde, hasta)) {
                continue;
            }
            PartidoOficial oficial = (PartidoOficial) partido;
            if (oficial.getEquipo() != equipo || (tipo != null && oficial.getCompetencia().getTipo() != tipo)) {
                continue;
            }
            String[] tantos = oficial.getMarcadorFinal().trim().split("\\s*-\\s*");
            if (tantos.length != 2) {
                continue;
            }
            try {
                int propios = Integer.parseInt(tantos[0]);
                int rival = Integer.parseInt(tantos[1]);
                if (propios > rival) {
                    victorias++;
                } else if (propios < rival) {
                    derrotas++;
                } else {
                    empates++;
                }
            } catch (NumberFormatException error) {
                // El marcador histórico no tiene el formato numérico del reporte.
            }
        }
        String titulo = "Resultados · " + equipo.getNombre();
        return victorias + derrotas + empates == 0 ? sinDatos(titulo)
                : new DatosGrafica(titulo, Arrays.asList("Victorias", "Derrotas", "Empates"),
                        Arrays.asList(victorias, derrotas, empates));
    }

    public DatosGrafica resumirIngresos(LocalDate fechaInicial) {
        LocalDate hasta = fechaInicial.plusDays(4);
        ReporteVentas reporte = club.getTienda().generarReporteVentas(fechaInicial, hasta);
        double mensualidades = 0;
        boolean hayDatos = reporte.getCantidadVentas() > 0;
        for (PagoMensualidad pago : club.getPagosMensualidad()) {
            if (enRango(pago.getFecha(), fechaInicial, hasta)) {
                mensualidades += pago.getValor();
                hayDatos = true;
            }
        }
        String titulo = "Ingresos netos · " + fechaInicial + " a " + hasta;
        return hayDatos ? new DatosGrafica(titulo, Arrays.asList("Tienda", "Cafetería", "Mensualidades"),
                Arrays.asList(ingresoNeto(reporte.buscarRubro(VentaTienda.RUBRO)),
                        ingresoNeto(reporte.buscarRubro(VentaCafeteria.RUBRO)), mensualidades))
                : sinDatos(titulo);
    }

    private double ingresoNeto(ResumenRubro rubro) {
        return rubro.getTotal() - rubro.getImpuestos() - rubro.getCargosAdicionales();
    }

    public DatosGrafica resumirAsistencia(Equipo equipo, LocalDate semanaInicial, int semanas) {
        if (semanas < 1 || semanas > 52) {
            throw new IllegalArgumentException("Indica entre 1 y 52 semanas.");
        }
        if (equipo == null) {
            return sinDatos("Asistencia semanal");
        }
        List<String> categorias = new ArrayList<String>();
        List<Double> valores = new ArrayList<Double>();
        boolean hayDatos = false;
        for (int indice = 0; indice < semanas; indice++) {
            LocalDate desde = semanaInicial.plusWeeks(indice);
            LocalDate hasta = desde.plusDays(6);
            categorias.add(desde.toString());
            boolean hayRegistros = false;
            double asistencia = 0;
            for (SesionEntrenamiento sesion : club.getSesionesEntrenamiento()) {
                if (sesion.getEquipo() != equipo || !enRango(sesion.getFecha(), desde, hasta)) {
                    continue;
                }
                for (RegistroAsistencia registro : sesion.getRegistros()) {
                    EstadoAsistencia estado = registro.getEstado();
                    if (estado != EstadoAsistencia.PENDIENTE) {
                        hayRegistros = true;
                        if (estado == EstadoAsistencia.ASISTIO || estado == EstadoAsistencia.TARDE) {
                            asistencia++;
                        }
                    }
                }
            }
            hayDatos |= hayRegistros;
            valores.add(hayRegistros ? asistencia : null);
        }
        String titulo = "Asistencia semanal · " + equipo.getNombre();
        return hayDatos ? new DatosGrafica(titulo, categorias, valores) : sinDatos(titulo);
    }

    public DatosGrafica resumirReservas(Instalacion instalacion, LocalDate desde, LocalDate hasta) {
        validarFechas(desde, hasta);
        double[] minutos = new double[24];
        boolean hayDatos = false;
        for (Reserva reserva : club.getReservas()) {
            if ((instalacion != null && reserva.getInstalacion() != instalacion)
                    || !enRango(reserva.getFecha(), desde, hasta)) {
                continue;
            }
            int inicio = reserva.getHoraInicio().getHour() * 60 + reserva.getHoraInicio().getMinute();
            int restantes = reserva.getDuracionMinutos();
            while (restantes > 0) {
                int hora = (inicio / 60) % 24;
                int tramo = Math.min(restantes, 60 - inicio % 60);
                minutos[hora] += tramo;
                inicio += tramo;
                restantes -= tramo;
            }
            hayDatos = true;
        }
        String titulo = "Minutos reservados por hora · " + (instalacion == null ? "Todas" : instalacion.getId());
        if (!hayDatos) {
            return sinDatos(titulo);
        }
        List<String> etiquetas = new ArrayList<String>();
        List<Double> valores = new ArrayList<Double>();
        for (int hora = 0; hora < minutos.length; hora++) {
            etiquetas.add(String.format("%02d:00", hora));
            valores.add(minutos[hora]);
        }
        return new DatosGrafica(titulo, etiquetas, valores);
    }

    private void validarFechas(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la final.");
        }
    }

    private boolean enRango(LocalDate fecha, LocalDate desde, LocalDate hasta) {
        return !fecha.isBefore(desde) && !fecha.isAfter(hasta);
    }

    private DatosGrafica sinDatos(String titulo) {
        return new DatosGrafica(titulo, Collections.<String>emptyList(), Collections.<Double>emptyList());
    }

    // Último día con ingresos (ventas o mensualidades); hoy si no hay ninguno.
    // Sirve para que las gráficas abran mostrando datos y no un rango vacío.
    public LocalDate fechaUltimosIngresos() {
        LocalDate ultima = club.getTienda().getFechaUltimaVenta();
        for (PagoMensualidad pago : club.getPagosMensualidad()) {
            if (ultima == null || pago.getFecha().isAfter(ultima)) {
                ultima = pago.getFecha();
            }
        }
        return ultima == null ? LocalDate.now() : ultima;
    }

    // Primer y último día con reservas; la última semana si no hay ninguna
    public LocalDate[] rangoReservas() {
        LocalDate desde = null;
        LocalDate hasta = null;
        for (Reserva reserva : club.getReservas()) {
            if (desde == null || reserva.getFecha().isBefore(desde)) {
                desde = reserva.getFecha();
            }
            if (hasta == null || reserva.getFecha().isAfter(hasta)) {
                hasta = reserva.getFecha();
            }
        }
        return desde == null ? new LocalDate[] { LocalDate.now().minusWeeks(1), LocalDate.now() }
                : new LocalDate[] { desde, hasta };
    }
}
