package clubdeportivo.partidos.estadisticas;

import clubdeportivo.partidos.Partido;
import usuarios.tipos.Socio;

public class EstadisticaVoleibol extends EstadisticaJugador {
    static final String[] METRICAS = { "Aces", "Bloqueos" };
    private int aces;
    private int bloqueos;

    public EstadisticaVoleibol(Socio socio, Partido partido) {
        super(socio, partido);
    }

    public void registrarAce() {
        aces++;
    }

    public void registrarBloqueo() {
        bloqueos++;
    }

    public int getAces() {
        return aces;
    }

    public int getBloqueos() {
        return bloqueos;
    }

    @Override
    public String[] getMetricas() {
        return METRICAS.clone();
    }

    @Override
    public int obtenerValor(String metrica) {
        return validarMetrica(metrica) == 0 ? aces : bloqueos;
    }

    @Override
    public void registrarValor(String metrica, int cantidad) {
        int indice = validarMetrica(metrica);

        for (int i = 0; i < validarCantidad(cantidad); i++) {
            if (indice == 0) {
                registrarAce();
            } else {
                registrarBloqueo();
            }
        }
    }
}
