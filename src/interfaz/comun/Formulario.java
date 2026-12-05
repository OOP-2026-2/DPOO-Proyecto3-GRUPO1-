package interfaz.comun;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Vector;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/*
 * Panel de formulario: una etiqueta y un campo por fila, organizados con GridBagLayout.
 * Las pantallas lo llenan y lo muestran en la pantalla o dentro de un JOptionPane.
 * agregar(...) devuelve el mismo formulario para encadenar filas; los demás métodos
 * crean el campo, lo agregan y lo devuelven para que la pantalla pueda leerlo después.
 */
public class Formulario extends JPanel {
    private static final long serialVersionUID = 1L;
    private int fila;

    public Formulario() {
        super(new GridBagLayout());
        fila = 0;
    }

    public Formulario agregar(String etiqueta, JComponent campo) {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 4, 4, 4);
        restricciones.gridy = fila;
        restricciones.gridx = 0;
        restricciones.anchor = GridBagConstraints.LINE_END;
        JLabel texto = new JLabel(etiqueta);
        texto.setLabelFor(campo);
        add(texto, restricciones);

        restricciones.gridx = 1;
        restricciones.anchor = GridBagConstraints.LINE_START;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.weightx = 1;
        add(campo, restricciones);

        fila++;
        return this;
    }

    // Texto que ocupa las dos columnas (ayudas, avisos, datos de solo lectura)
    public Formulario nota(String texto) {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 4, 8, 4);
        restricciones.gridy = fila;
        restricciones.gridx = 0;
        restricciones.gridwidth = 2;
        restricciones.anchor = GridBagConstraints.LINE_START;
        add(new JLabel("<html>" + texto + "</html>"), restricciones);
        fila++;
        return this;
    }

    public JTextField texto(String etiqueta) {
        return texto(etiqueta, "");
    }

    public JTextField texto(String etiqueta, String valorInicial) {
        JTextField campo = new JTextField(valorInicial, 18);
        agregar(etiqueta, campo);
        return campo;
    }

    public JPasswordField clave(String etiqueta) {
        JPasswordField campo = new JPasswordField(18);
        agregar(etiqueta, campo);
        return campo;
    }

    public JTextArea area(String etiqueta) {
        JTextArea area = new JTextArea(4, 18);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        agregar(etiqueta, new JScrollPane(area));
        return area;
    }

    // Fecha con un selector (JSpinner): el usuario no tiene que escribir el formato
    public JSpinner fecha(String etiqueta, LocalDate inicial) {
        JSpinner campo = Campos.fecha(inicial);
        agregar(etiqueta, campo);
        return campo;
    }

    public JSpinner hora(String etiqueta, LocalTime inicial) {
        JSpinner campo = Campos.hora(inicial);
        agregar(etiqueta, campo);
        return campo;
    }

    public JSpinner numero(String etiqueta, int inicial, int minimo, int maximo) {
        JSpinner campo = Campos.numero(inicial, minimo, maximo);
        agregar(etiqueta, campo);
        return campo;
    }

    public <T> JComboBox<T> lista(String etiqueta, T[] opciones) {
        JComboBox<T> lista = new JComboBox<T>(opciones);
        agregar(etiqueta, lista);
        return lista;
    }

    public <T> JComboBox<T> lista(String etiqueta, List<T> opciones) {
        JComboBox<T> lista = crearLista(opciones);
        agregar(etiqueta, lista);
        return lista;
    }

    // Lista desplegable suelta (por ejemplo, para la barra de filtros de una pantalla)
    public static <T> JComboBox<T> crearLista(List<T> opciones) {
        return new JComboBox<T>(new Vector<T>(opciones));
    }

    public JCheckBox casilla(String texto) {
        JCheckBox casilla = new JCheckBox(texto);
        agregar("", casilla);
        return casilla;
    }
}
