package interfaz.administrador;

import java.time.LocalTime;
import java.time.LocalDate;
import javax.swing.JSpinner;
import java.awt.FlowLayout;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import clubdeportivo.deportes.Categoria;
import clubdeportivo.deportes.DeporteConjunto;
import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.deportes.Modalidad;
import clubdeportivo.deportes.Nivel;
import clubdeportivo.torneos.EncuentroTorneo;
import clubdeportivo.torneos.EstadoEncuentro;
import clubdeportivo.torneos.EstadoTorneo;
import clubdeportivo.torneos.FormatoTorneo;
import clubdeportivo.torneos.PoliticaPremio;
import clubdeportivo.torneos.PremioCompetitivo;
import clubdeportivo.torneos.PremioRecreativo;
import clubdeportivo.torneos.TipoTorneo;
import clubdeportivo.torneos.Torneo;
import clubdeportivo.torneos.TorneoConjunto;
import clubdeportivo.torneos.TorneoIndividual;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formato;
import interfaz.comun.Formulario;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import interfaz.comun.TextosTorneo;

// Boceto: "Crear y consultar torneos, liberar cupos, iniciarlos, registrar resultados y finalizarlos"
@SuppressWarnings("serial")
public class PanelTorneos extends PanelTabla<Torneo> {
    private static final String FILTRAR = "FILTRAR";
    private static final String CONJUNTO = "CONJUNTO";
    private static final String INDIVIDUAL = "INDIVIDUAL";
    private static final String LIBERAR = "LIBERAR";
    private static final String INICIAR = "INICIAR";
    private static final String RESULTADO = "RESULTADO";
    private static final String FINALIZAR = "FINALIZAR";
    private static final String DETALLE = "DETALLE";

    private final JComboBox<Opcion<TipoTorneo>> filtroTipo;
    private final JComboBox<Opcion<EstadoTorneo>> filtroEstado;

    public PanelTorneos(PanelDashboard tablero) {
        super(tablero, "Torneos internos", "ID", "Torneo", "Tipo", "Formato", "Disciplina", "Fecha y horario",
                "Estado", "Inscritos", "Recaudo");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtroTipo = Formulario.crearLista(
                Opcion.conTodos("Todos los tipos", Arrays.asList(TipoTorneo.values()), TipoTorneo::name));
        filtroEstado = Formulario.crearLista(
                Opcion.conTodos("Todos los estados", Arrays.asList(EstadoTorneo.values()), EstadoTorneo::name));
        filtros.add(new JLabel("Tipo:"));
        filtros.add(filtroTipo);
        filtros.add(new JLabel("Estado:"));
        filtros.add(filtroEstado);
        filtroTipo.setActionCommand(FILTRAR);
        filtroEstado.setActionCommand(FILTRAR);
        filtroTipo.addActionListener(this);
        filtroEstado.addActionListener(this);
        ponerEncimaDeLaTabla(filtros);

        agregarBoton("Registrar torneo de conjunto", CONJUNTO);
        agregarBoton("Registrar torneo individual", INDIVIDUAL);
        agregarBoton("Liberar cupos", LIBERAR);
        agregarBoton("Iniciar", INICIAR);
        agregarBoton("Registrar resultado", RESULTADO);
        agregarBoton("Finalizar", FINALIZAR);
        agregarBoton("Ver detalle", DETALLE);
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Torneo torneo : getClub().consultarTorneos(
                Opcion.<TipoTorneo>valorDe(filtroTipo.getSelectedItem()),
                Opcion.<EstadoTorneo>valorDe(filtroEstado.getSelectedItem()))) {
            tabla.agregarFila(torneo, torneo.getId(), torneo.getNombre(), torneo.getTipo(), torneo.getFormato(),
                    TextosTorneo.disciplina(torneo), TextosTorneo.horario(torneo), torneo.getEstado(),
                    TextosTorneo.cupos(torneo), Formato.dinero(torneo.calcularRecaudo()));
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case FILTRAR:
                refrescar();
                break;
            case CONJUNTO:
                registrarTorneo(true);
                break;
            case INDIVIDUAL:
                registrarTorneo(false);
                break;
            case LIBERAR:
                getClub().liberarCuposPreferenciales(conEstado(EstadoTorneo.ABIERTO));
                exito("Cupos preferenciales liberados correctamente.");
                break;
            case INICIAR:
                iniciar(conEstado(EstadoTorneo.ABIERTO));
                break;
            case RESULTADO:
                registrarResultado(conEstado(EstadoTorneo.EN_CURSO));
                break;
            case FINALIZAR:
                finalizar(conEstado(EstadoTorneo.EN_CURSO));
                break;
            case DETALLE:
                mostrarTexto("Detalle del torneo", TextosTorneo.detalle(tabla.exigirSeleccion("un torneo")));
                break;
            default:
                break;
        }
    }

    private Torneo conEstado(EstadoTorneo estado) {
        Torneo torneo = tabla.exigirSeleccion("un torneo");

        if (torneo.getEstado() != estado) {
            throw new IllegalStateException("Esta acción es para torneos " + estado
                    + "; el torneo seleccionado está " + torneo.getEstado());
        }

        return torneo;
    }

    // ===================== Registrar =====================

    private void registrarTorneo(boolean deConjunto) {
        if (deConjunto && getClub().getDeportesConjunto().isEmpty()) {
            throw new IllegalStateException("Primero debe registrar un deporte de conjunto");
        }

        if (!deConjunto && getClub().getDeportesIndividuales().isEmpty()) {
            throw new IllegalStateException("Primero debe registrar un deporte individual");
        }

        Formulario formulario = new Formulario();
        JComboBox<Opcion<DeporteConjunto>> deporteConjunto = null;
        JComboBox<Categoria> categoria = null;
        JComboBox<Opcion<DeporteIndividual>> deporteIndividual = null;
        JComboBox<Nivel> nivel = null;
        JComboBox<Modalidad> modalidad = null;

        if (deConjunto) {
            deporteConjunto = formulario.lista("Deporte:",
                    Opcion.crear(getClub().getDeportesConjunto(), DeporteConjunto::getNombre));
            categoria = formulario.lista("Categoría:", Categoria.values());
        } else {
            deporteIndividual = formulario.lista("Deporte:",
                    Opcion.crear(getClub().getDeportesIndividuales(), DeporteIndividual::getNombre));
            nivel = formulario.lista("Nivel:", Nivel.values());
            modalidad = formulario.lista("Modalidad:", Modalidad.values());
        }

        JTextField id = formulario.texto("ID del torneo:");
        JTextField nombre = formulario.texto("Nombre del torneo:");
        JSpinner fecha = formulario.fecha("Fecha de inicio:", LocalDate.now());
        formulario.nota("Horario del club: " + getClub().getHoraApertura() + " - " + getClub().getHoraCierre());
        JSpinner horaInicio = formulario.hora("Hora de inicio:", LocalTime.of(8, 0));
        JSpinner horaFin = formulario.hora("Hora de finalización:", LocalTime.of(8, 0));
        JComboBox<FormatoTorneo> formato = formulario.lista("Formato:", FormatoTorneo.values());
        JTextField capacidad = formulario.texto("Capacidad de inscripciones:");
        JComboBox<TipoTorneo> tipo = formulario.lista("Tipo de torneo:", TipoTorneo.values());
        JSpinner fechaLiberacion = formulario.fecha("Liberación de cupos preferenciales:", LocalDate.now());
        JSpinner horaLiberacion = formulario.hora("Hora de liberación:", LocalTime.of(8, 0));
        formulario.nota("<b>Solo recreativo</b> (gratis, premio en bono para socios):");
        JTextField porcentajeBono = formulario.texto("Porcentaje del bono (ej. 0,10):", "0,10");
        JTextField diasVigencia = formulario.texto("Días de vigencia del bono:", "30");
        formulario.nota("<b>Solo competitivo</b> (con tarifa, premio en dinero):");
        JTextField porcentajeRecaudo = formulario.texto("Porcentaje del recaudo para el premio (ej. 0,50):", "0,50");
        JTextField tarifa = formulario.texto("Tarifa de inscripción:", "0");

        final JComboBox<Opcion<DeporteConjunto>> campoConjunto = deporteConjunto;
        final JComboBox<Categoria> campoCategoria = categoria;
        final JComboBox<Opcion<DeporteIndividual>> campoIndividual = deporteIndividual;
        final JComboBox<Nivel> campoNivel = nivel;
        final JComboBox<Modalidad> campoModalidad = modalidad;

        if (ejecutarFormulario(deConjunto ? "Registrar torneo de conjunto" : "Registrar torneo individual",
                formulario, () -> {
                    TipoTorneo tipoElegido = (TipoTorneo) tipo.getSelectedItem();
                    PoliticaPremio politica;
                    double valorTarifa;

                    if (tipoElegido == TipoTorneo.RECREATIVO) {
                        politica = new PremioRecreativo(Campos.decimal(porcentajeBono.getText(), "Porcentaje del bono"),
                                Campos.entero(diasVigencia.getText(), "Días de vigencia"));
                        valorTarifa = 0;
                    } else {
                        politica = new PremioCompetitivo(Campos.decimal(porcentajeRecaudo.getText(),
                                "Porcentaje del recaudo"));
                        valorTarifa = Campos.decimal(tarifa.getText(), "Tarifa de inscripción");
                    }

                    LocalDateTime liberacion = LocalDateTime.of(
                            Campos.leerFecha(fechaLiberacion),
                            Campos.leerHora(horaLiberacion));
                    Torneo torneo;

                    if (deConjunto) {
                        torneo = new TorneoConjunto(Campos.texto(id.getText(), "ID"),
                                Campos.texto(nombre.getText(), "Nombre"),
                                Campos.leerFecha(fecha),
                                Campos.leerHora(horaInicio),
                                Campos.leerHora(horaFin),
                                (FormatoTorneo) formato.getSelectedItem(),
                                Campos.entero(capacidad.getText(), "Capacidad"), tipoElegido, liberacion,
                                politica, valorTarifa,
                                Campos.seleccion(Opcion.<DeporteConjunto>valorDe(campoConjunto.getSelectedItem()),
                                        "un deporte"),
                                (Categoria) campoCategoria.getSelectedItem());
                    } else {
                        torneo = new TorneoIndividual(Campos.texto(id.getText(), "ID"),
                                Campos.texto(nombre.getText(), "Nombre"),
                                Campos.leerFecha(fecha),
                                Campos.leerHora(horaInicio),
                                Campos.leerHora(horaFin),
                                (FormatoTorneo) formato.getSelectedItem(),
                                Campos.entero(capacidad.getText(), "Capacidad"), tipoElegido, liberacion,
                                politica, valorTarifa,
                                Campos.seleccion(Opcion.<DeporteIndividual>valorDe(campoIndividual.getSelectedItem()),
                                        "un deporte"),
                                (Nivel) campoNivel.getSelectedItem(), (Modalidad) campoModalidad.getSelectedItem());
                    }

                    getClub().registrarTorneo(torneo);
                })) {
            exito("Torneo registrado correctamente.");
        }
    }

    // ===================== Jugar el torneo =====================

    private void iniciar(Torneo torneo) {
        getClub().iniciarTorneo(torneo);
        StringBuilder texto = new StringBuilder("Torneo iniciado correctamente. Encuentros generados:");

        for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
            texto.append("\n- ").append(TextosTorneo.encuentro(encuentro));
        }

        exito(texto.toString());
    }

    private void registrarResultado(Torneo torneo) {
        List<EncuentroTorneo> pendientes = new ArrayList<EncuentroTorneo>();

        for (EncuentroTorneo encuentro : torneo.getEncuentros()) {
            if (encuentro.getEstado() == EstadoEncuentro.PROGRAMADO) {
                pendientes.add(encuentro);
            }
        }

        if (pendientes.isEmpty()) {
            throw new IllegalStateException("El torneo no tiene encuentros pendientes; ya puede finalizarse");
        }

        Formulario formulario = new Formulario();
        JComboBox<Opcion<EncuentroTorneo>> encuentro = formulario.lista("Encuentro:",
                Opcion.crear(pendientes, TextosTorneo::encuentro));
        JTextField marcador = formulario.texto("Marcador local-visitante (ej. 2-1):");
        List<EncuentroTorneo> anteriores = new ArrayList<EncuentroTorneo>(torneo.getEncuentros());

        if (ejecutarFormulario("Resultado de un encuentro de " + torneo.getNombre(), formulario, () ->
                getClub().registrarResultadoEncuentro(
                        Campos.seleccion(Opcion.<EncuentroTorneo>valorDe(encuentro.getSelectedItem()), "un encuentro"),
                        Campos.texto(marcador.getText(), "Marcador")))) {
            StringBuilder texto = new StringBuilder("Resultado registrado correctamente.");

            // En eliminación directa, al cerrar una ronda se generan los encuentros de la siguiente
            for (EncuentroTorneo nuevo : torneo.getEncuentros()) {
                if (!anteriores.contains(nuevo)) {
                    texto.append("\nNuevo encuentro: ").append(TextosTorneo.encuentro(nuevo));
                }
            }

            exito(texto.toString());
        }
    }

    private void finalizar(Torneo torneo) {
        getClub().finalizarTorneo(torneo);
        exito("Torneo finalizado correctamente.\n" + TextosTorneo.premios(torneo)
                + (torneo instanceof TorneoConjunto
                        ? "\nEl puntaje histórico de cada equipo sumó los puntos que obtuvo en el torneo."
                        : "\nEl puntaje de ranking de cada socio en su academia sumó los puntos que obtuvo."));
    }
}
