package interfaz.comun;

import java.util.List;

import clubdeportivo.torneos.EncuentroTorneo;
import clubdeportivo.torneos.EstadoTorneo;
import clubdeportivo.torneos.InscripcionTorneo;
import clubdeportivo.torneos.PosicionTorneo;
import clubdeportivo.torneos.PremioTorneo;
import clubdeportivo.torneos.Torneo;
import clubdeportivo.torneos.TorneoConjunto;
import clubdeportivo.torneos.TorneoIndividual;

// Textos de un torneo que comparten las pantallas del administrador, el empleado y el participante
public final class TextosTorneo {
    private TextosTorneo() {
    }

    public static String disciplina(Torneo torneo) {
        if (torneo instanceof TorneoConjunto) {
            TorneoConjunto conjunto = (TorneoConjunto) torneo;
            return conjunto.getDeporte().getNombre() + " | " + conjunto.getCategoria();
        }

        TorneoIndividual individual = (TorneoIndividual) torneo;
        return individual.getDeporte().getNombre() + " | " + individual.getNivel()
                + " | " + individual.getModalidad();
    }

    public static String horario(Torneo torneo) {
        return torneo.getFechaInicio() + " " + torneo.getHoraInicio() + " - " + torneo.getHoraFin();
    }

    public static String cupos(Torneo torneo) {
        return torneo.cantidadInscripcionesActivas() + "/" + torneo.getCapacidad()
                + " (libres: " + torneo.cantidadCuposDisponibles() + ")";
    }

    public static String encuentro(EncuentroTorneo encuentro) {
        return encuentro.getId() + " | Ronda " + encuentro.getRonda()
                + " | " + encuentro.getFecha() + " " + encuentro.getHoraInicio()
                + " | " + encuentro.getInscripcionLocal().getDescripcion()
                + " vs " + encuentro.getInscripcionVisitante().getDescripcion()
                + " | " + encuentro.getEstado()
                + (encuentro.getMarcador() == null ? "" : " | Marcador " + encuentro.getMarcador());
    }

    // Ficha completa: datos, inscripciones, encuentros, tabla y premios
    public static String detalle(Torneo torneo) {
        StringBuilder texto = new StringBuilder();
        texto.append("ID: ").append(torneo.getId()).append(" | ").append(torneo.getNombre()).append("\n")
                .append("Tipo: ").append(torneo.getTipo()).append(" | Formato: ").append(torneo.getFormato())
                .append(" | Estado: ").append(torneo.getEstado()).append("\n")
                .append("Disciplina: ").append(disciplina(torneo)).append("\n")
                .append("Fecha y horario: ").append(horario(torneo)).append("\n")
                .append("Capacidad: ").append(torneo.getCapacidad())
                .append(" | Inscripciones activas: ").append(torneo.cantidadInscripcionesActivas())
                .append(" | Cupos disponibles: ").append(torneo.cantidadCuposDisponibles())
                .append(" (preferenciales: ").append(torneo.getCuposPreferenciales())
                .append(torneo.isCuposPreferencialesLiberados() ? ", ya liberados" : "").append(")\n")
                .append("Tarifa: ").append(Formato.dinero(torneo.getTarifaInscripcion()))
                .append(" | Recaudo: ").append(Formato.dinero(torneo.calcularRecaudo()))
                .append(" | Ocupación: ").append(Formato.porcentaje(torneo.calcularPorcentajeOcupacion()))
                .append("\n\nInscripciones:\n");

        if (torneo.getInscripciones().isEmpty()) {
            texto.append("- Sin inscripciones\n");
        }

        for (InscripcionTorneo inscripcion : torneo.getInscripciones()) {
            texto.append("- ").append(inscripcion.getDescripcion()).append(" | Cupo: ")
                    .append(inscripcion.getTipoCupo()).append(" | Estado: ").append(inscripcion.getEstado())
                    .append("\n");
        }

        if (!torneo.getEncuentros().isEmpty()) {
            texto.append("\nEncuentros:\n");

            for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
                texto.append("- ").append(encuentro(encuentro)).append("\n");
            }
        }

        if (!torneo.getPosiciones().isEmpty()) {
            texto.append("\nTabla de posiciones:\n");

            for (PosicionTorneo posicion : torneo.getPosiciones()) {
                texto.append(String.format("%2d. %-30s PJ %d  V %d  E %d  D %d  A favor %d  En contra %d  Puntos %d%n",
                        posicion.getPosicion(), posicion.getInscripcion().getDescripcion(),
                        posicion.getPartidosJugados(), posicion.getVictorias(), posicion.getEmpates(),
                        posicion.getDerrotas(), posicion.getPuntosAFavor(), posicion.getPuntosEnContra(),
                        posicion.getPuntos()));
            }
        }

        if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
            texto.append("\n").append(premios(torneo));
        }

        return texto.toString();
    }

    public static String premios(Torneo torneo) {
        StringBuilder texto = new StringBuilder("Ganador: ")
                .append(torneo.determinarGanador().getDescripcion()).append("\n");
        List<PremioTorneo> premios = torneo.getPremiosOtorgados();

        if (premios.isEmpty()) {
            texto.append("Premios: ninguno (los bonos son solo para socios y el premio en dinero sale del recaudo)");
        }

        for (PremioTorneo premio : premios) {
            texto.append("- ").append(premio.getDescripcion()).append("\n");
        }

        return texto.toString();
    }
}
