package interfaz.reportes;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.util.List;
import javax.swing.JPanel;

public class PanelGrafica extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color[] COLORES = {
        new Color(25, 105, 160), new Color(190, 79, 52), new Color(56, 136, 100)
    };
    private DatosGrafica datos;
    private TipoGrafica tipo;

    public PanelGrafica() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(620, 320));
    }

    public void mostrar(DatosGrafica datos, TipoGrafica tipo) {
        this.datos = datos;
        this.tipo = tipo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        super.paintComponent(graficos);
        Graphics2D g = (Graphics2D) graficos.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.DARK_GRAY);
            if (datos == null || datos.getValores().isEmpty()) {
                g.drawString(datos == null ? "Aplica los filtros para ver la gráfica." : "Sin datos para estos filtros.",
                        18, 46);
            } else {
                g.drawString(datos.getTitulo(), 18, 21);
                if (tipo == TipoGrafica.PASTEL) {
                    pintarPastel(g);
                } else {
                    pintarEjes(g);
                }
            }
        } finally {
            g.dispose();
        }
    }

    private void pintarPastel(Graphics2D g) {
        int diametro = Math.min(getHeight() - 65, getWidth() / 2 - 28);
        if (diametro <= 0) {
            return;
        }
        List<Double> valores = datos.getValores();
        double total = 0;
        for (Double valor : valores) {
            total += valor;
        }
        if (total <= 0) {
            return;
        }
        double acumulado = 0;
        int angulo = 0;
        for (int i = 0; i < valores.size(); i++) {
            double valor = valores.get(i);
            acumulado += valor;
            int siguiente = (int) Math.round(360 * acumulado / total);
            g.setColor(COLORES[i % COLORES.length]);
            g.fillArc(20, 40, diametro, diametro, angulo, siguiente - angulo);
            int y = 60 + i * 28;
            g.fillRect(diametro + 48, y - 11, 14, 14);
            g.setColor(Color.DARK_GRAY);
            g.drawString(datos.getCategorias().get(i) + ": " + formato(valor)
                    + " (" + formato(100 * valor / total) + " %)", diametro + 68, y);
            angulo = siguiente;
        }
    }

    private void pintarEjes(Graphics2D g) {
        List<Double> valores = datos.getValores();
        int izquierda = 72;
        int ancho = getWidth() - izquierda - 26;
        int alto = getHeight() - 108;
        int arriba = 42;
        if (ancho <= 0 || alto <= 0) {
            return;
        }
        double maximo = 0;
        double minimo = 0;
        for (Double valor : valores) {
            if (valor != null) {
                maximo = Math.max(maximo, valor);
                minimo = Math.min(minimo, valor);
            }
        }
        if (maximo == minimo) {
            maximo = 1;
        }
        int origen = arriba + (int) Math.round(alto * maximo / (maximo - minimo));
        for (int nivel = 0; nivel <= 4; nivel++) {
            int y = arriba + nivel * alto / 4;
            g.setColor(new Color(220, 228, 238));
            g.drawLine(izquierda, y, izquierda + ancho, y);
            g.setColor(Color.DARK_GRAY);
            String texto = formato(maximo - nivel * (maximo - minimo) / 4);
            g.drawString(texto, izquierda - 8 - g.getFontMetrics().stringWidth(texto), y + 4);
        }
        g.drawLine(izquierda, origen, izquierda + ancho, origen);
        int anteriorX = 0;
        int anteriorY = 0;
        boolean anterior = false;
        for (int i = 0; i < valores.size(); i++) {
            int x = izquierda + (int) ((i + 0.5) * ancho / valores.size());
            int saltoEtiquetas = Math.max(1, (int) Math.ceil(76.0 * valores.size() / ancho));
            if (i % saltoEtiquetas == 0) {
                g.setColor(Color.DARK_GRAY);
                String categoria = datos.getCategorias().get(i);
                g.drawString(categoria, x - g.getFontMetrics().stringWidth(categoria) / 2, arriba + alto + 22);
            }
            Double valor = valores.get(i);
            if (valor == null) {
                anterior = false;
                continue;
            }
            int y = arriba + (int) Math.round(alto * (maximo - valor) / (maximo - minimo));
            g.setColor(COLORES[0]);
            if (tipo == TipoGrafica.LINEAS) {
                if (anterior) {
                    g.drawLine(anteriorX, anteriorY, x, y);
                }
                g.fillOval(x - 4, y - 4, 8, 8);
                anterior = true;
                anteriorX = x;
                anteriorY = y;
            } else {
                int anchoBarra = Math.max(2, Math.min(80, ancho / valores.size() * 2 / 3));
                g.setColor(colorBarra(i, valor, maximo));
                g.fillRect(x - anchoBarra / 2, Math.min(y, origen), anchoBarra, Math.abs(origen - y));

                // El valor encima de cada barra (si cabe)
                if (valor != 0 && anchoBarra >= 24) {
                    String texto = formato(valor);
                    g.setColor(Color.DARK_GRAY);
                    g.drawString(texto, x - g.getFontMetrics().stringWidth(texto) / 2, Math.min(y, origen) - 4);
                }
            }
        }
    }

    /*
     * Barras: un color por categoría (tienda, cafetería, mensualidades).
     * Ocupación: un solo tono cuya intensidad crece con el valor, como un mapa de calor;
     * la hora pico queda con el azul más oscuro.
     */
    private Color colorBarra(int indice, double valor, double maximo) {
        if (tipo == TipoGrafica.BARRAS) {
            return COLORES[indice % COLORES.length];
        }

        double intensidad = maximo <= 0 ? 0 : Math.max(0, Math.min(1, valor / maximo));
        Color claro = new Color(200, 222, 240);
        Color oscuro = COLORES[0];
        return new Color(
                (int) Math.round(claro.getRed() + (oscuro.getRed() - claro.getRed()) * intensidad),
                (int) Math.round(claro.getGreen() + (oscuro.getGreen() - claro.getGreen()) * intensidad),
                (int) Math.round(claro.getBlue() + (oscuro.getBlue() - claro.getBlue()) * intensidad));
    }

    private String formato(double valor) {
        NumberFormat formato = NumberFormat.getNumberInstance();
        formato.setMaximumFractionDigits(1);
        return formato.format(valor);
    }
}
