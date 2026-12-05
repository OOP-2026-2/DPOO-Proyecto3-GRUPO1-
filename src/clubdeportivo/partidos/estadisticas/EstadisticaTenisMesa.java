package clubdeportivo.partidos.estadisticas;

import clubdeportivo.partidos.Partido;
import usuarios.tipos.Socio;

public class EstadisticaTenisMesa extends EstadisticaJugador {
    static final String[] METRICAS = { "Sets ganados", "Puntos" };
    private int setsGanados;
    private int puntosTotales;

    public EstadisticaTenisMesa(Socio socio, Partido partido) {
        super(socio, partido);
    }

    @Override
    public boolean esDeDeporteIndividual() {
        return true;
    }

    public void registrarSetGanado() {
        setsGanados++;
    }

    public void agregarPuntos(int cantidad) {
        if (cantidad > 0) {
            puntosTotales += cantidad;
        }
    }

    public int getSetsGanados() {
        return setsGanados;
    }

    public int getPuntosTotales() {
        return puntosTotales;
    }

    @Override
    public String[] getMetricas() {
        return METRICAS.clone();
    }

    @Override
    public int obtenerValor(String metrica) {
        return validarMetrica(metrica) == 0 ? setsGanados : puntosTotales;
    }

    @Override
    public void registrarValor(String metrica, int cantidad) {
        if (validarMetrica(metrica) == 0) {
            for (int i = 0; i < validarCantidad(cantidad); i++) {
                registrarSetGanado();
            }
        } else {
            agregarPuntos(validarCantidad(cantidad));
        }
    }
}
