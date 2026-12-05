package interfaz.comun;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.UIManager.LookAndFeelInfo;

/*
 * Colores y tipografía de la aplicación, solo con Swing estándar (sin librerías externas).
 * Swing soporta temas: se usa Nimbus, que viene incluido en Java, con el azul del club.
 */
public final class Estilo {
    public static final Color ACENTO = new Color(29, 99, 201);
    public static final Color FONDO_TARJETA = Color.WHITE;
    public static final Color TEXTO_SUAVE = new Color(90, 98, 110);
    public static final Color ERROR = new Color(190, 50, 50);

    private Estilo() {
    }

    // Si Nimbus no está disponible se conserva el tema por defecto de Swing
    public static void aplicarTema() {
        try {
            for (LookAndFeelInfo tema : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(tema.getName())) {
                    UIManager.put("nimbusBase", new Color(20, 70, 150));
                    UIManager.put("nimbusFocus", ACENTO);
                    UIManager.put("nimbusSelectionBackground", ACENTO);
                    UIManager.setLookAndFeel(tema.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
            // Se deja el tema por defecto
        }
    }

    public static JLabel titulo(String texto, float tamano) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD, tamano));
        return etiqueta;
    }

    public static JLabel ayuda(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(TEXTO_SUAVE);
        return etiqueta;
    }

    public static void negrita(JComponent componente) {
        componente.setFont(componente.getFont().deriveFont(Font.BOLD));
    }

    // Botón principal de una pantalla (Ingresar, Guardar): resalta con el color del club
    public static void botonPrincipal(JButton boton) {
        boton.setFont(boton.getFont().deriveFont(Font.BOLD, 14f));
        boton.setForeground(ACENTO);
    }

    public static void tarjeta(JComponent componente) {
        componente.setBackground(FONDO_TARJETA);
        componente.setOpaque(true);
        componente.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 230)),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)));
    }
}
