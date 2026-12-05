package clubdeportivo.partidos.estadisticas;

import clubdeportivo.partidos.Partido;
import usuarios.tipos.Socio;

public class EstadisticaBaloncesto extends EstadisticaJugador {
    static final String[] METRICAS = { "Puntos", "Rebotes" };
    private int puntos;
    private int rebotes;

    public EstadisticaBaloncesto(Socio socio, Partido partido) {
        super(socio, partido);
    }

    public void agregarPuntos(int cantidad) {
        if (cantidad > 0) {
            puntos += cantidad;
        }
    }

    public void registrarRebote() {
        rebotes++;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getRebotes() {
        return rebotes;
    }

    @Override
    public String[] getMetricas() {
        return METRICAS.clone();
    }

    @Override
    public int obtenerValor(String metrica) {
        return validarMetrica(metrica) == 0 ? puntos : rebotes;
    }

    @Override
    public void registrarValor(String metrica, int cantidad) {
        if (validarMetrica(metrica) == 0) {
            agregarPuntos(validarCantidad(cantidad));
        } else {
            for (int i = 0; i < validarCantidad(cantidad); i++) {
                registrarRebote();
            }
        }
    }
}
