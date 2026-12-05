package interfaz.administrador;

import java.awt.FlowLayout;
import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import clubdeportivo.membresias.PagoMensualidad;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formato;
import interfaz.comun.Formulario;
import interfaz.comun.Listas;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import usuarios.tipos.Socio;

// Boceto: "Registrar un pago y consultar el historial de pagos de un socio"
@SuppressWarnings("serial")
public class PanelPagos extends PanelTabla<PagoMensualidad> {
    private static final String FILTRAR = "FILTRAR";
    private static final String REGISTRAR = "REGISTRAR";

    private final JComboBox<Opcion<Socio>> filtroSocio;
    private final JLabel total;

    public PanelPagos(PanelDashboard tablero) {
        super(tablero, "Pagos de mensualidad", "Socio", "Periodo", "Pagado el", "Valor");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtroSocio = Formulario.crearLista(Opcion.conTodos("Todos los socios", Listas.socios(getClub()),
                Listas::describir));
        filtroSocio.setActionCommand(FILTRAR);
        filtroSocio.addActionListener(this);
        filtros.add(new JLabel("Historial de:"));
        filtros.add(filtroSocio);
        ponerEncimaDeLaTabla(filtros);

        total = new JLabel();
        ponerDebajoDeLaTabla(total);
        agregarBoton("Registrar pago", REGISTRAR);
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        Socio socio = Opcion.valorDe(filtroSocio.getSelectedItem());
        double suma = 0;

        for (PagoMensualidad pago : socio == null
                ? getClub().getPagosMensualidad()
                : getClub().consultarPagosDe(socio)) {
            tabla.agregarFila(pago, pago.getSocio().getNombre(), pago.getPeriodo(), pago.getFecha(),
                    Formato.dinero(pago.getValor()));
            suma += pago.getValor();
        }

        total.setText("Total recaudado: " + Formato.dinero(suma));
    }

    @Override
    protected void ejecutarAccion(String comando) {
        if (FILTRAR.equals(comando)) {
            refrescar();
        } else if (REGISTRAR.equals(comando)) {
            registrarPago();
        }
    }

    private void registrarPago() {
        Formulario formulario = new Formulario();
        JComboBox<Opcion<Socio>> socio = formulario.lista("Socio:",
                Opcion.crear(Listas.socios(getClub()), Listas::describir));
        Socio filtrado = Opcion.valorDe(filtroSocio.getSelectedItem());

        if (filtrado != null) {
            socio.setSelectedIndex(filtroSocio.getSelectedIndex() - 1);
        }

        JTextField periodo = formulario.texto("Periodo que paga (AAAA-MM):");
        JTextField valor = formulario.texto("Valor pagado:");
        formulario.nota("Fecha del pago: hoy (" + LocalDate.now() + ")");

        if (ejecutarFormulario("Registrar pago de mensualidad", formulario, () ->
                getClub().registrarPagoMensualidad(new PagoMensualidad(LocalDate.now(),
                        Campos.periodo(periodo.getText(), "Periodo"),
                        Campos.decimal(valor.getText(), "Valor"),
                        Campos.seleccion(Opcion.<Socio>valorDe(socio.getSelectedItem()), "un socio"))))) {
            exito("Pago registrado correctamente.");
        }
    }
}
