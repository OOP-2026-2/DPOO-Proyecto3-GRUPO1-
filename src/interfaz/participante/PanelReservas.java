package interfaz.participante;

import java.awt.BorderLayout;
import java.awt.Color;
import java.time.LocalDate;
import java.time.LocalTime;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;

import clubdeportivo.deportes.DeporteConjunto;
import clubdeportivo.deportes.Modalidad;
import clubdeportivo.instalaciones.Instalacion;
import clubdeportivo.instalaciones.Reserva;
import clubdeportivo.instalaciones.TipoInstalacion;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import usuarios.tipos.Socio;
import utilidades.excepciones.ReservaNoDisponibleException;

/*
 * Boceto "Reservas" (solo socios): instalación, fecha, hora, duración, modalidad o deporte y
 * número de jugadores. "Consultar disponibilidad" muestra si la instalación está libre todo el
 * horario; "Confirmar reserva" vuelve a comprobar el horario y la cantidad de jugadores.
 */
@SuppressWarnings("serial")
public class PanelReservas extends PanelTabla<Reserva> {
    private static final String CONSULTAR = "CONSULTAR";
    private static final String CONFIRMAR = "CONFIRMAR";

    private final Socio socio;
    private final JComboBox<Opcion<Instalacion>> instalacion;
    private final JSpinner fecha;
    private final JSpinner hora;
    private final JSpinner duracion;
    private final JComboBox<Modalidad> modalidad;
    private final JComboBox<Opcion<DeporteConjunto>> deporte;
    private final JSpinner jugadores;
    private final JLabel disponibilidad;

    public PanelReservas(PanelDashboard tablero, Socio socio) {
        super(tablero, "Reservas", "Mis reservas: instalación", "Fecha", "Horario", "Jugadores", "Uso");
        this.socio = socio;

        Formulario formulario = new Formulario();
        instalacion = formulario.lista("Instalación:", Opcion.crear(getClub().getInstalaciones(),
                Instalacion::toString));
        fecha = formulario.fecha("Fecha:", LocalDate.now().plusDays(1));
        hora = formulario.hora("Hora de inicio:", LocalTime.of(10, 0));
        duracion = formulario.numero("Duración (minutos):", 60, 15, 960);
        modalidad = formulario.lista("Modalidad (canchas individuales):", Modalidad.values());
        deporte = formulario.lista("Deporte (cancha de conjunto):", Opcion.crear(getClub().getDeportesConjunto(),
                d -> d.getNombre() + " (mínimo " + d.getMinimoJugadores() + ")"));
        jugadores = formulario.numero("Número de jugadores:", 2, 1, 100);
        disponibilidad = new JLabel(" ");
        formulario.agregar("", crearBoton("Consultar disponibilidad", CONSULTAR));
        formulario.agregar("", disponibilidad);
        formulario.nota("Horario del club: " + getClub().getHoraApertura() + " - " + getClub().getHoraCierre());

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.add(formulario, BorderLayout.WEST);
        ponerEncimaDeLaTabla(arriba);

        agregarBoton("Confirmar reserva", CONFIRMAR);
        agregarBotonVolver("Volver al menú");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Reserva reserva : getClub().getReservas()) {
            if (reserva.getSocio() == socio) {
                tabla.agregarFila(reserva, reserva.getInstalacion().getId(), reserva.getFecha(),
                        reserva.getHoraInicio() + " - " + reserva.calcularHoraFin(), reserva.getNumeroJugadores(),
                        reserva.getDeporteConjunto() != null ? reserva.getDeporteConjunto().getNombre() : reserva.getModalidad());
            }
        }
    }

    @Override
    protected void ejecutarAccion(String comando) throws ReservaNoDisponibleException {
        Instalacion elegida = Campos.seleccion(Opcion.<Instalacion>valorDe(instalacion.getSelectedItem()),
                "una instalación");

        if (CONSULTAR.equals(comando)) {
            boolean libre = getClub().consultarDisponibilidad(elegida, Campos.leerFecha(fecha), Campos.leerHora(hora),
                    Campos.leerNumero(duracion));
            disponibilidad.setForeground(libre ? new Color(30, 130, 60) : new Color(190, 50, 50));
            disponibilidad.setText(libre ? "Disponible" : "No disponible");
        } else if (CONFIRMAR.equals(comando)) {
            Reserva reserva;

            // En una cancha de conjunto el deporte define el mínimo de jugadores
            if (elegida.getTipo() == TipoInstalacion.CANCHA_CONJUNTO) {
                reserva = new Reserva(socio, elegida, Campos.leerFecha(fecha), Campos.leerHora(hora),
                        Campos.leerNumero(duracion), Campos.leerNumero(jugadores),
                        Campos.seleccion(Opcion.<DeporteConjunto>valorDe(deporte.getSelectedItem()), "un deporte"));
            } else {
                reserva = new Reserva(socio, elegida, Campos.leerFecha(fecha), Campos.leerHora(hora),
                        Campos.leerNumero(duracion), Campos.leerNumero(jugadores),
                        (Modalidad) modalidad.getSelectedItem());
            }

            getClub().registrarReserva(reserva);
            disponibilidad.setText(" ");
            exito("Reserva registrada correctamente. Horario: " + reserva.getHoraInicio() + " - "
                    + reserva.calcularHoraFin());
        }
    }
}
