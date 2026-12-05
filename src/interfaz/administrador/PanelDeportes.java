package interfaz.administrador;

import javax.swing.JCheckBox;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import clubdeportivo.deportes.DeporteConjunto;
import clubdeportivo.deportes.DeporteIndividual;
import clubdeportivo.deportes.Posicion;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formulario;
import interfaz.comun.PanelTabla;

// Boceto: "Registrar y consultar deportes individuales y conjuntos"
@SuppressWarnings("serial")
public class PanelDeportes extends PanelTabla<Object> {
    private static final String CONJUNTO = "CONJUNTO";
    private static final String INDIVIDUAL = "INDIVIDUAL";

    public PanelDeportes(PanelDashboard tablero) {
        super(tablero, "Deportes", "Deporte", "Tipo", "Reglas", "Posiciones o instalaciones", "Equipos o socios");
        agregarBoton("Registrar deporte de conjunto", CONJUNTO);
        agregarBoton("Registrar deporte individual", INDIVIDUAL);
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (DeporteConjunto deporte : getClub().getDeportesConjunto()) {
            tabla.agregarFila(deporte, deporte.getNombre(), "Conjunto",
                    "Mínimo " + deporte.getMinimoJugadores() + " jugadores | Victoria "
                            + deporte.getPuntosVictoria() + " pts | "
                            + (deporte.isPermiteEmpate() ? "Empate " + deporte.getPuntosEmpate() + " pts"
                                    : "Sin empates"),
                    deporte.getPosiciones().toString(),
                    deporte.getEquipos().size() + " equipos");
        }

        for (DeporteIndividual deporte : getClub().getDeportesIndividuales()) {
            tabla.agregarFila(deporte, deporte.getNombre(), "Individual",
                    "Máximo " + deporte.getMaximoInstalaciones() + " instalaciones reservadas a la vez",
                    deporte.getInstalaciones().size() + " instalaciones asociadas",
                    deporte.getSociosActivos().size() + " socios en la academia");
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
        if (CONJUNTO.equals(comando)) {
            registrarDeporteConjunto();
        } else if (INDIVIDUAL.equals(comando)) {
            registrarDeporteIndividual();
        }
    }

    private void registrarDeporteConjunto() {
        Formulario formulario = new Formulario();
        JTextField nombre = formulario.texto("Nombre del deporte:");
        JTextField minimo = formulario.texto("Mínimo de jugadores:");
        JTextField victoria = formulario.texto("Puntos por victoria:");
        JCheckBox empate = formulario.casilla("El deporte permite empates");
        JTextField puntosEmpate = formulario.texto("Puntos por empate:", "0");
        JTextArea posiciones = formulario.area("Posiciones (una por línea):");
        formulario.nota("Cada integrante de un equipo juega en una posición: escriba al menos una.");

        if (ejecutarFormulario("Registrar deporte de conjunto", formulario, () -> {
            boolean permiteEmpate = empate.isSelected();
            DeporteConjunto deporte = new DeporteConjunto(
                    Campos.texto(nombre.getText(), "Nombre"),
                    Campos.entero(minimo.getText(), "Mínimo de jugadores"),
                    Campos.entero(victoria.getText(), "Puntos por victoria"),
                    permiteEmpate ? Campos.entero(puntosEmpate.getText(), "Puntos por empate") : 0,
                    permiteEmpate);
            int cantidad = 0;

            for (String linea : posiciones.getText().split("\\n")) {
                if (!linea.trim().isEmpty()) {
                    deporte.agregarPosicion(new Posicion(Campos.texto(linea, "Posición")));
                    cantidad++;
                }
            }

            if (cantidad == 0) {
                throw new IllegalArgumentException("Escriba al menos una posición");
            }

            getClub().registrarDeporteConjunto(deporte);
        })) {
            exito("Deporte de conjunto registrado correctamente.");
        }
    }

    private void registrarDeporteIndividual() {
        Formulario formulario = new Formulario();
        JTextField nombre = formulario.texto("Nombre del deporte:");
        JTextField maximo = formulario.texto("Máximo de instalaciones reservadas al mismo tiempo:");

        if (ejecutarFormulario("Registrar deporte individual", formulario, () ->
                getClub().registrarDeporteIndividual(new DeporteIndividual(
                        Campos.texto(nombre.getText(), "Nombre"),
                        Campos.entero(maximo.getText(), "Máximo de instalaciones"))))) {
            exito("Deporte individual registrado correctamente.");
        }
    }
}
