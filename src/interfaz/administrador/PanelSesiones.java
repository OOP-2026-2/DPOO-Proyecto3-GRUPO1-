package interfaz.administrador;

import java.time.LocalTime;
import javax.swing.JSpinner;
import java.awt.FlowLayout;
import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.deportes.Equipo;
import clubdeportivo.entrenamientos.RegistroAsistencia;
import clubdeportivo.entrenamientos.SesionEntrenamiento;
import clubdeportivo.entrenamientos.TipoSesion;
import clubdeportivo.instalaciones.Instalacion;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.Listas;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import usuarios.tipos.Socio;
import usuarios.tipos.empleados.Entrenador;

// Boceto: "Lista de sesiones que se puede filtrar por fecha" y formulario para programar entrenamientos
@SuppressWarnings("serial")
public class PanelSesiones extends PanelTabla<SesionEntrenamiento> {
    private static final String FILTRAR = "FILTRAR";
    private static final String TODAS = "TODAS";
    private static final String PROGRAMAR = "PROGRAMAR";
    private static final String ASISTENCIA = "ASISTENCIA";
    private static final String[] TIPOS = { "Entrenamiento de un equipo",
            "Entrenamiento de una academia (deporte individual)" };

    private final JSpinner campoFecha;
    private LocalDate fechaFiltro;

    public PanelSesiones(PanelDashboard tablero) {
        super(tablero, "Sesiones de entrenamiento", "Fecha", "Hora", "Duración", "Grupo", "Tipo",
                "Entrenador", "Instalación", "Registros de asistencia");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        campoFecha = Campos.fecha(LocalDate.now());
        filtros.add(new JLabel("Fecha:"));
        filtros.add(campoFecha);
        filtros.add(crearBoton("Filtrar", FILTRAR));
        filtros.add(crearBoton("Ver todas", TODAS));
        ponerEncimaDeLaTabla(filtros);

        agregarBoton("Programar entrenamiento", PROGRAMAR);
        agregarBoton("Ver asistencia", ASISTENCIA);
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (SesionEntrenamiento sesion : fechaFiltro == null
                ? Listas.ordenarPorFecha(getClub().getSesionesEntrenamiento())
                : Listas.ordenarPorFecha(getClub().consultarSesiones(fechaFiltro))) {
            tabla.agregarFila(sesion, sesion.getFecha(), sesion.getHoraInicio() + " - " + sesion.calcularHoraFin(),
                    sesion.getDuracionMinutos() + " min", grupo(sesion), sesion.getTipo(),
                    sesion.getEntrenador().getNombre(), sesion.getInstalacion().getId(),
                    sesion.getRegistros().size());
        }
    }

    static String grupo(SesionEntrenamiento sesion) {
        return sesion.getEquipo() != null
                ? "Equipo " + sesion.getEquipo().getNombre()
                : "Academia de " + sesion.getDeporteIndividual().getNombre();
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case FILTRAR:
                fechaFiltro = Campos.leerFecha(campoFecha);
                refrescar();
                break;
            case TODAS:
                fechaFiltro = null;
                refrescar();
                break;
            case PROGRAMAR:
                programarSesion();
                break;
            case ASISTENCIA:
                verAsistencia(tabla.exigirSeleccion("una sesión"));
                break;
            default:
                break;
        }
    }

    // Boceto: "formulario para elegir entrenador, grupo, instalación, fecha y hora"
    public void programarSesion() {
        Object tipo = JOptionPane.showInputDialog(this, "Tipo de entrenamiento:", "Programar entrenamiento",
                JOptionPane.PLAIN_MESSAGE, null, TIPOS, TIPOS[0]);

        if (tipo == null) {
            return;
        }

        boolean deEquipo = TIPOS[0].equals(tipo);
        Formulario formulario = new Formulario();
        JComboBox<Opcion<Entrenador>> entrenador = formulario.lista("Entrenador:",
                Opcion.crear(Listas.entrenadores(getClub()), Listas::describir));
        JComboBox<Opcion<Instalacion>> instalacion = formulario.lista("Instalación:",
                Opcion.crear(getClub().getInstalaciones(), Instalacion::toString));
        JSpinner fecha = formulario.fecha("Fecha:", LocalDate.now());
        JSpinner hora = formulario.hora("Hora de inicio:", LocalTime.of(8, 0));
        JTextField duracion = formulario.texto("Duración en minutos:");
        JComboBox<Opcion<Equipo>> equipo = null;
        JComboBox<Opcion<DeporteIndividual>> deporte = null;
        JComboBox<TipoSesion> tipoSesion = null;
        JComboBox<Opcion<Socio>> socio = null;

        if (deEquipo) {
            equipo = formulario.lista("Equipo:", Opcion.crear(Listas.equiposActivos(getClub()), Listas::describir));
        } else {
            deporte = formulario.lista("Academia de:",
                    Opcion.crear(getClub().getDeportesIndividuales(), DeporteIndividual::getNombre));
            tipoSesion = formulario.lista("Tipo de sesión:",
                    new TipoSesion[] { TipoSesion.INDIVIDUAL, TipoSesion.GRUPO_PEQUENO });
            socio = formulario.lista("Socio (solo sesión individual):",
                    Opcion.crear(Listas.socios(getClub()), Listas::describir));
        }

        final JComboBox<Opcion<Equipo>> campoEquipo = equipo;
        final JComboBox<Opcion<DeporteIndividual>> campoDeporte = deporte;
        final JComboBox<TipoSesion> campoTipo = tipoSesion;
        final JComboBox<Opcion<Socio>> campoSocio = socio;
        final SesionEntrenamiento[] programada = new SesionEntrenamiento[1];

        if (ejecutarFormulario("Programar entrenamiento", formulario, () -> {
            Entrenador elegido = Campos.seleccion(Opcion.<Entrenador>valorDe(entrenador.getSelectedItem()),
                    "un entrenador");
            Instalacion lugar = Campos.seleccion(Opcion.<Instalacion>valorDe(instalacion.getSelectedItem()),
                    "una instalación");
            LocalDate dia = Campos.leerFecha(fecha);
            SesionEntrenamiento sesion;
            Socio socioIndividual = null;

            if (deEquipo) {
                sesion = new SesionEntrenamiento(dia, Campos.leerHora(hora),
                        Campos.entero(duracion.getText(), "Duración"), elegido, lugar, TipoSesion.GRUPAL);
                sesion.asignarEquipo(Campos.seleccion(Opcion.<Equipo>valorDe(campoEquipo.getSelectedItem()),
                        "un equipo"));
            } else {
                TipoSesion tipoElegido = (TipoSesion) campoTipo.getSelectedItem();
                sesion = new SesionEntrenamiento(dia, Campos.leerHora(hora),
                        Campos.entero(duracion.getText(), "Duración"), elegido, lugar, tipoElegido);
                sesion.asignarDeporteIndividual(Campos.seleccion(
                        Opcion.<DeporteIndividual>valorDe(campoDeporte.getSelectedItem()), "una academia"));

                if (tipoElegido == TipoSesion.INDIVIDUAL) {
                    socioIndividual = Campos.seleccion(Opcion.<Socio>valorDe(campoSocio.getSelectedItem()),
                            "el socio de la sesión individual");
                }
            }

            getClub().programarSesion(sesion);

            // La sesión individual queda asignada a su socio desde el principio
            if (socioIndividual != null) {
                getClub().registrarAsistencia(sesion, socioIndividual);
            }

            programada[0] = sesion;
        })) {
            exito("Sesión programada: " + programada[0]);
        }
    }

    private void verAsistencia(SesionEntrenamiento sesion) {
        StringBuilder texto = new StringBuilder(sesion.toString()).append("\n").append(grupo(sesion))
                .append(" | Entrenador: ").append(sesion.getEntrenador().getNombre()).append("\n\n");

        if (sesion.getRegistros().isEmpty()) {
            texto.append("Aún no hay registros de asistencia.");
        }

        for (RegistroAsistencia registro : sesion.getRegistros()) {
            texto.append("- ").append(registro)
                    .append(registro.getComentario() == null ? "" : " (" + registro.getComentario() + ")")
                    .append("\n");
        }

        mostrarTexto("Asistencia de la sesión", texto.toString());
    }
}
