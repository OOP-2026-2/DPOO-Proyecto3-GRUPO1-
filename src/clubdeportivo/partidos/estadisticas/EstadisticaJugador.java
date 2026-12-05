package clubdeportivo.partidos.estadisticas;

import java.text.Normalizer;
import clubdeportivo.partidos.Partido;
import usuarios.tipos.Socio;

public abstract class EstadisticaJugador {
    private static final int FUTBOL = 1;
    private static final int BALONCESTO = 2;
    private static final int VOLEIBOL = 3;
    private static final int TENIS_MESA = 4;
    private static final int TENIS_PADEL = 5;

    private Socio jugador;
    private Partido partido;

    /*
     * Crea la estadística que corresponde al deporte del partido según su nombre.
     * Por ejemplo, "Fútbol" usa EstadisticaFutbol y "Tenis de mesa" usa EstadisticaTenisMesa.
     */
    public static EstadisticaJugador crearPara(String nombreDeporte, Socio jugador, Partido partido) {
        switch (identificarDeporte(nombreDeporte)) {
            case FUTBOL:
                return new EstadisticaFutbol(jugador, partido);
            case BALONCESTO:
                return new EstadisticaBaloncesto(jugador, partido);
            case VOLEIBOL:
                return new EstadisticaVoleibol(jugador, partido);
            case TENIS_MESA:
                return new EstadisticaTenisMesa(jugador, partido);
            default:
                return new EstadisticaTenisPadel(jugador, partido);
        }
    }

    // Proyecto 3: las métricas de un deporte sin crear una estadística (para los filtros de las gráficas)
    public static String[] metricasPara(String nombreDeporte) {
        switch (identificarDeporte(nombreDeporte)) {
            case FUTBOL:
                return EstadisticaFutbol.METRICAS.clone();
            case BALONCESTO:
                return EstadisticaBaloncesto.METRICAS.clone();
            case VOLEIBOL:
                return EstadisticaVoleibol.METRICAS.clone();
            case TENIS_MESA:
                return EstadisticaTenisMesa.METRICAS.clone();
            default:
                return EstadisticaTenisPadel.METRICAS.clone();
        }
    }

    // Reconoce el deporte por su nombre sin tildes ni mayúsculas ("Fútbol", "Tenis de mesa"...)
    private static int identificarDeporte(String nombreDeporte) {
        if (nombreDeporte == null) {
            throw new IllegalArgumentException("El deporte es obligatorio");
        }

        String nombre = Normalizer.normalize(nombreDeporte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();

        if (nombre.contains("futbol") || nombre.contains("futsal")) {
            return FUTBOL;
        }

        if (nombre.contains("balon") || nombre.contains("basket") || nombre.contains("basquet")) {
            return BALONCESTO;
        }

        if (nombre.contains("volei") || nombre.contains("voley") || nombre.contains("volley")) {
            return VOLEIBOL;
        }

        if (nombre.contains("mesa") || nombre.contains("ping")) {
            return TENIS_MESA;
        }

        if (nombre.contains("tenis") || nombre.contains("padel")) {
            return TENIS_PADEL;
        }

        throw new IllegalArgumentException(
                "No hay estadísticas definidas para el deporte " + nombreDeporte);
    }

    public EstadisticaJugador(Socio jugador, Partido partido) {
        if (jugador == null) {
            throw new IllegalArgumentException(
                    "El jugador es obligatorio");
        }

        if (partido == null) {
            throw new IllegalArgumentException(
                    "El partido es obligatorio");
        }

        this.jugador = jugador;
        this.partido = partido;
    }

    // Solo las estadísticas con tarjetas pueden generar suspensiones
    public boolean ameritaSuspension() {
        return false;
    }

    public boolean correspondeA(Socio jugador) {
        return this.jugador == jugador;
    }

    // Por defecto la estadística es de un deporte de conjunto; las de tenis la sobrescriben
    public boolean esDeDeporteIndividual() {
        return false;
    }

    public Socio getJugador() {
        return jugador;
    }

    public Partido getPartido() {
        return partido;
    }

    /*
     * Proyecto 3: cada deporte declara sus métricas. Así la interfaz gráfica arma el formulario
     * de estadísticas y la gráfica de barras sin preguntar con instanceof de qué deporte se trata.
     */
    public abstract String[] getMetricas();

    public abstract int obtenerValor(String metrica);

    public abstract void registrarValor(String metrica, int cantidad);

    // Devuelve la posición de la métrica en getMetricas(); si no existe lanza una excepción
    protected int validarMetrica(String metrica) {
        String[] metricas = getMetricas();

        for (int i = 0; i < metricas.length; i++) {
            if (metricas[i].equalsIgnoreCase(metrica)) {
                return i;
            }
        }

        throw new IllegalArgumentException("La métrica " + metrica + " no existe para este deporte");
    }

    protected int validarCantidad(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }

        return cantidad;
    }
}
