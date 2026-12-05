package clubdeportivo.partidos.estadisticas;

import clubdeportivo.partidos.Partido;
import usuarios.tipos.Socio;

public class EstadisticaTenisPadel extends EstadisticaJugador {
    static final String[] METRICAS = { "Sets ganados", "Games ganados", "Aces", "Errores no forzados" };
    private int setsGanados;
    private int gamesGanados;
    private int aces;
    private int erroresNoForzados;

    public EstadisticaTenisPadel(Socio socio, Partido partido) {
        super(socio, partido);
    }

    @Override
    public boolean esDeDeporteIndividual() {
        return true;
    }

    public void registrarSetGanado() {
        setsGanados++;
    }

    public void registrarGameGanado() {
        gamesGanados++;
    }

    public void registrarAce() {
        aces++;
    }

    public void registrarErrorNoForzado() {
        erroresNoForzados++;
    }

    public int getSetsGanados() {
        return setsGanados;
    }

    public int getGamesGanados() {
        return gamesGanados;
    }

    public int getAces() {
        return aces;
    }

    public int getErroresNoForzados() {
        return erroresNoForzados;
    }

    @Override
    public String[] getMetricas() {
        return METRICAS.clone();
    }

    @Override
    public int obtenerValor(String metrica) {
        switch (validarMetrica(metrica)) {
            case 0: return setsGanados;
            case 1: return gamesGanados;
            case 2: return aces;
            default: return erroresNoForzados;
        }
    }

    @Override
    public void registrarValor(String metrica, int cantidad) {
        int indice = validarMetrica(metrica);

        for (int i = 0; i < validarCantidad(cantidad); i++) {
            if (indice == 0) {
                registrarSetGanado();
            } else if (indice == 1) {
                registrarGameGanado();
            } else if (indice == 2) {
                registrarAce();
            } else {
                registrarErrorNoForzado();
            }
        }
    }
}
