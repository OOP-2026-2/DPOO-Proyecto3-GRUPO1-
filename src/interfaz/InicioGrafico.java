package interfaz;

import java.awt.BorderLayout;
import java.io.IOException;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import interfaz.comun.Estilo;
import utilidades.persistencia.PersistenciaClub;

// Punto de entrada de la interfaz gráfica: aplica el tema de Swing, carga los datos y abre la ventana
public class InicioGrafico {
    public static void main(String[] argumentos) {
        aplicarEstilo();
        ControladorAplicacion controlador = new ControladorAplicacion(new PersistenciaClub());
        try {
            controlador.cargarDatos();
        } catch (IOException excepcion) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "No se pudieron cargar los datos del club.\n" + excepcion.getMessage(),
                    "Club Deportivo Séneca", JOptionPane.ERROR_MESSAGE));
            return;
        }
        SwingUtilities.invokeLater(() -> {
            mostrarLineasOmitidas(controlador.getLineasOmitidas());
            new VentanaPrincipal(controlador).setVisible(true);
        });
    }

    // Tema estándar de Swing (Nimbus) con el color del club; no se usan librerías externas
    public static void aplicarEstilo() {
        Estilo.aplicarTema();
    }

    // Las líneas que no se pudieron leer desaparecen del archivo al guardar: se avisa antes
    private static void mostrarLineasOmitidas(List<String> omitidas) {
        if (omitidas.isEmpty()) {
            return;
        }

        JTextArea texto = new JTextArea(String.join("\n", omitidas), Math.min(12, omitidas.size()), 60);
        texto.setEditable(false);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(new JLabel(omitidas.size()
                + " línea(s) de los archivos no se pudieron cargar y se perderán al guardar:"),
                BorderLayout.NORTH);
        panel.add(new JScrollPane(texto), BorderLayout.CENTER);
        JOptionPane.showMessageDialog(null, panel, "Club Deportivo Séneca", JOptionPane.WARNING_MESSAGE);
    }
}
