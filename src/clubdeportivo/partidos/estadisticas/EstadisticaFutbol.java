package clubdeportivo.partidos.estadisticas;

import clubdeportivo.partidos.Partido;
import usuarios.tipos.Socio;

public class EstadisticaFutbol extends EstadisticaJugador {
    static final String[] METRICAS = { "Goles", "Asistencias", "Tarjetas amarillas", "Tarjetas rojas" };
    public static final int AMARILLAS_PARA_SUSPENSION = 2;

    private int goles;
    private int asistencias;
    private int tarjetasAmarillas;
    private int tarjetasRojas;

    public EstadisticaFutbol(Socio socio, Partido partido) {
        super(socio, partido);
    }

    public void registrarGol() {
        goles++;
    }

    public void registrarAsistencia() {
        asistencias++;
    }

    public void registrarTarjetaAmarilla() {
        tarjetasAmarillas++;
    }

    public void registrarTarjetaRoja() {
        tarjetasRojas++;
    }

    public int getGoles() {
        return goles;
    }

    public int getAsistencias() {
        return asistencias;
    }

    public int getTarjetasAmarillas() {
        return tarjetasAmarillas;
    }

    public int getTarjetasRojas() {
        return tarjetasRojas;
    }

    // Una roja o dos amarillas en el mismo partido suspenden al jugador
    @Override
    public boolean ameritaSuspension() {
        return tarjetasRojas >= 1
                || tarjetasAmarillas >= AMARILLAS_PARA_SUSPENSION;
    }

    // Proyecto 3: métricas que la interfaz pide y grafica sin conocer el deporte (polimorfismo)
    @Override
    public String[] getMetricas() {
        return METRICAS.clone();
    }

    @Override
    public int obtenerValor(String metrica) {
        switch (validarMetrica(metrica)) {
            case 0: return goles;
            case 1: return asistencias;
            case 2: return tarjetasAmarillas;
            default: return tarjetasRojas;
        }
    }

    @Override
    public void registrarValor(String metrica, int cantidad) {
        int indice = validarMetrica(metrica);

        for (int i = 0; i < validarCantidad(cantidad); i++) {
            if (indice == 0) {
                registrarGol();
            } else if (indice == 1) {
                registrarAsistencia();
            } else if (indice == 2) {
                registrarTarjetaAmarilla();
            } else {
                registrarTarjetaRoja();
            }
        }
    }
}
