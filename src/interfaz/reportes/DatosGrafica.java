package interfaz.reportes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DatosGrafica {
    private final String titulo;
    private final List<String> categorias;
    private final List<Double> valores;

    public DatosGrafica(String titulo, List<String> categorias, List<Double> valores) {
        if (categorias.size() != valores.size()) {
            throw new IllegalArgumentException("Las categorías deben corresponder a los valores.");
        }
        this.titulo = titulo;
        this.categorias = Collections.unmodifiableList(new ArrayList<String>(categorias));
        this.valores = Collections.unmodifiableList(new ArrayList<Double>(valores));
    }

    public String getTitulo() {
        return titulo;
    }

    public List<String> getCategorias() {
        return categorias;
    }

    public List<Double> getValores() {
        return valores;
    }
}
