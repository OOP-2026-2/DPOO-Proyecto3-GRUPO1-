package interfaz.comun;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

import clubdeportivo.ClubDeportivo;
import interfaz.PanelDashboard;
import utilidades.excepciones.InventarioInsuficienteException;
import utilidades.excepciones.ReservaNoDisponibleException;

/*
 * Base de todas las pantallas (herencia, como ConsolaBase en el Proyecto 2).
 * - Vista: título arriba, contenido en el centro y botones abajo (BorderLayout).
 * - Controlador: es el ActionListener de sus botones (patrón Observador de Swing).
 * - Manejo de errores en un solo lugar: lo que lance el modelo se muestra en un cuadro de diálogo.
 */
@SuppressWarnings("serial")
public abstract class PanelBase extends JPanel implements ActionListener {
    public static final String VOLVER = "VOLVER";

    protected final PanelDashboard tablero;
    private final JPanel panelBotones;

    protected PanelBase(PanelDashboard tablero, String titulo) {
        if (tablero == null) {
            throw new IllegalArgumentException("La tablero es obligatoria");
        }

        this.tablero = tablero;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel etiquetaTitulo = new JLabel(titulo, SwingConstants.CENTER);
        etiquetaTitulo.setFont(etiquetaTitulo.getFont().deriveFont(Font.BOLD, 22f));
        add(etiquetaTitulo, BorderLayout.NORTH);

        panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        add(panelBotones, BorderLayout.SOUTH);
    }

    protected ClubDeportivo getClub() {
        return tablero.getClub();
    }

    // Botón de la barra inferior; el panel lo observa y recibe su comando en ejecutarAccion
    protected JButton agregarBoton(String texto, String comando) {
        JButton boton = crearBoton(texto, comando);
        panelBotones.add(boton);

        // Con muchos botones, la barra pasa a dos filas para que ninguno quede oculto
        int cantidad = panelBotones.getComponentCount();

        if (cantidad > 6) {
            panelBotones.setLayout(new GridLayout(2, (cantidad + 1) / 2, 10, 6));
        }

        return boton;
    }

    protected JButton crearBoton(String texto, String comando) {
        JButton boton = new JButton(texto);
        boton.setActionCommand(comando);
        boton.addActionListener(this);
        boton.setPreferredSize(new Dimension(Math.max(140, boton.getPreferredSize().width + 20), 34));
        return boton;
    }

    protected void agregarBotonVolver(String texto) {
        agregarBoton(texto, VOLVER);
    }

    @Override
    public final void actionPerformed(ActionEvent evento) {
        String comando = evento.getActionCommand();

        if (VOLVER.equals(comando)) {
            tablero.volver();
            return;
        }

        try {
            ejecutarAccion(comando);
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarError(e.getMessage());
        } catch (InventarioInsuficienteException | ReservaNoDisponibleException e) {
            mostrarError(e.getMessage());
        }
    }

    // Cada pantalla decide qué hacer con el comando del botón que se presionó
    protected abstract void ejecutarAccion(String comando)
            throws InventarioInsuficienteException, ReservaNoDisponibleException;

    // Se llama cuando la pantalla vuelve a mostrarse: la vista se actualiza con el estado del modelo
    public void refrescar() {
    }

    /*
     * Muestra el formulario en un cuadro de diálogo y ejecuta la acción al aceptar.
     * Si el modelo rechaza los datos, se muestra el motivo y se vuelve a abrir el formulario
     * con lo que el usuario ya había escrito. Devuelve false si el usuario canceló.
     */
    protected boolean ejecutarFormulario(String titulo, Component formulario, AccionFormulario accion) {
        while (JOptionPane.showConfirmDialog(this, formulario, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                accion.ejecutar();
                return true;
            } catch (IllegalArgumentException | IllegalStateException e) {
                mostrarError(e.getMessage());
            } catch (InventarioInsuficienteException | ReservaNoDisponibleException e) {
                mostrarError(e.getMessage());
            }
        }

        return false;
    }

    // Lista (JList) de selección múltiple en un cuadro de diálogo; null si el usuario cancela
    protected <T> List<T> elegirVarios(String titulo, String mensaje, List<Opcion<T>> opciones) {
        DefaultListModel<Opcion<T>> modelo = new DefaultListModel<Opcion<T>>();

        for (Opcion<T> opcion : opciones) {
            modelo.addElement(opcion);
        }

        JList<Opcion<T>> lista = new JList<Opcion<T>>(modelo);
        lista.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        lista.setVisibleRowCount(Math.min(12, Math.max(4, opciones.size())));
        JPanel contenido = new JPanel(new BorderLayout(5, 5));
        contenido.add(new JLabel("<html>" + mensaje + "</html>"), BorderLayout.NORTH);
        contenido.add(new JScrollPane(lista), BorderLayout.CENTER);

        if (JOptionPane.showConfirmDialog(this, contenido, titulo, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return null;
        }

        List<T> elegidos = new ArrayList<T>();

        for (Opcion<T> opcion : lista.getSelectedValuesList()) {
            elegidos.add(opcion.getValor());
        }

        return elegidos;
    }

    // Guarda en los archivos, confirma al usuario y actualiza la vista
    protected void exito(String mensaje) {
        tablero.guardarCambios();
        JOptionPane.showMessageDialog(this, mensaje, "Operación realizada", JOptionPane.INFORMATION_MESSAGE);
        refrescar();
    }

    protected void informar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, "No fue posible realizar la operación:\n" + mensaje,
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected boolean confirmar(String pregunta) {
        return JOptionPane.showConfirmDialog(this, pregunta, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // Reportes en forma de tabla dentro de un cuadro de diálogo
    protected void mostrarTabla(String titulo, TablaDatos<?> tablaReporte, String resumen) {
        JPanel contenido = new JPanel(new BorderLayout(5, 5));
        tablaReporte.setPreferredSize(new Dimension(820, 360));
        contenido.add(tablaReporte, BorderLayout.CENTER);

        if (resumen != null) {
            contenido.add(new JLabel("<html>" + resumen.replace("\n", "<br>") + "</html>"), BorderLayout.SOUTH);
        }

        JOptionPane.showMessageDialog(this, contenido, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    // Textos largos (reportes, detalles) en un área de solo lectura con barra de desplazamiento
    protected void mostrarTexto(String titulo, String texto) {
        JTextArea area = new JTextArea(texto, 22, 70);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), titulo, JOptionPane.PLAIN_MESSAGE);
    }
}
