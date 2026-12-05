package interfaz.comun;

import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

import interfaz.PanelDashboard;

/*
 * Menú de módulos del boceto: una grilla de botones grandes (GridLayout).
 * "Cada botón abre las opciones de su módulo"; abajo queda Volver o Cerrar sesión.
 */
@SuppressWarnings("serial")
public abstract class PanelMenu extends PanelBase {
    private final JPanel panelOpciones;

    protected PanelMenu(PanelDashboard tablero, String titulo) {
        super(tablero, titulo);
        panelOpciones = new JPanel(new GridLayout(0, 2, 20, 20));
        panelOpciones.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));
        add(panelOpciones);
    }

    protected JButton agregarOpcion(String texto, String comando) {
        JButton boton = crearBoton("<html><center>" + texto + "</center></html>", comando);
        boton.setFont(boton.getFont().deriveFont(Font.BOLD, 16f));
        panelOpciones.add(boton);
        return boton;
    }
}
