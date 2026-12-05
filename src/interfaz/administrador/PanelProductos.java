package interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formato;
import interfaz.comun.Formulario;
import interfaz.comun.PanelTabla;
import interfaz.comun.TablaDatos;
import tiendaclub.inventario.ArticuloTienda;
import tiendaclub.inventario.Bebida;
import tiendaclub.inventario.Producto;
import tiendaclub.inventario.Snack;
import tiendaclub.inventario.SugerenciaProducto;
import usuarios.tipos.empleados.Administrador;

// Boceto: "Registrar productos y aprobar o rechazar sugerencias de los empleados"
@SuppressWarnings("serial")
public class PanelProductos extends PanelTabla<Producto> {
    private static final String REGISTRAR = "REGISTRAR";
    private static final String APROBAR = "APROBAR";
    private static final String RECHAZAR = "RECHAZAR";
    private static final String[] TIPOS = { "Artículo de tienda", "Bebida", "Snack" };

    private final Administrador administrador;
    private final TablaDatos<SugerenciaProducto> sugerencias;

    public PanelProductos(PanelDashboard tablero, Administrador administrador) {
        super(tablero, "Productos y sugerencias", "Producto", "Tipo", "Precio", "Detalle");
        this.administrador = administrador;

        sugerencias = new TablaDatos<SugerenciaProducto>("Sugerencia pendiente", "Descripción", "Propuesta por");
        sugerencias.setPreferredSize(new Dimension(400, 170));
        JPanel abajo = new JPanel(new BorderLayout(5, 5));
        abajo.add(new JLabel("Sugerencias de productos pendientes:"), BorderLayout.NORTH);
        abajo.add(sugerencias, BorderLayout.CENTER);
        ponerDebajoDeLaTabla(abajo);

        agregarBoton("Registrar producto", REGISTRAR);
        agregarBoton("Aprobar sugerencia", APROBAR);
        agregarBoton("Rechazar sugerencia", RECHAZAR);
        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (Producto producto : getClub().getTienda().getProductos()) {
            tabla.agregarFila(producto, producto.getNombre(), producto.getTipoProducto(),
                    Formato.dinero(producto.getPrecio()), detalle(producto));
        }

        sugerencias.limpiar();

        for (SugerenciaProducto sugerencia : getClub().getTienda().getSugerenciasProducto()) {
            if (sugerencia.estaPendiente()) {
                sugerencias.agregarFila(sugerencia, sugerencia.getNombre(), sugerencia.getDescripcion(),
                        sugerencia.getProponente().getNombre());
            }
        }
    }

    private String detalle(Producto producto) {
        if (producto instanceof ArticuloTienda) {
            return "Categoría: " + ((ArticuloTienda) producto).getCategoria();
        }

        if (producto instanceof Bebida) {
            return ((Bebida) producto).isCaliente() ? "Bebida caliente" : "Bebida fría";
        }

        List<String> alergenos = ((Snack) producto).getAlergenos();
        return alergenos.isEmpty() ? "Sin alérgenos" : "Alérgenos: " + String.join(", ", alergenos);
    }

    @Override
    protected void ejecutarAccion(String comando) {
        switch (comando) {
            case REGISTRAR:
                pedirProducto(null);
                break;
            case APROBAR:
                pedirProducto(sugerencias.exigirSeleccion("una sugerencia"));
                break;
            case RECHAZAR:
                SugerenciaProducto sugerencia = sugerencias.exigirSeleccion("una sugerencia");
                getClub().getTienda().rechazarSugerencia(sugerencia, administrador);
                exito("Sugerencia rechazada correctamente.");
                break;
            default:
                break;
        }
    }

    // Registrar un producto nuevo o aprobar una sugerencia creando su producto
    private void pedirProducto(SugerenciaProducto sugerencia) {
        Formulario formulario = new Formulario();

        if (sugerencia != null) {
            formulario.nota("Sugerencia de " + sugerencia.getProponente().getNombre() + ": "
                    + sugerencia.getDescripcion());
        }

        JTextField nombre = formulario.texto("Nombre:", sugerencia == null ? "" : sugerencia.getNombre());
        nombre.setEditable(sugerencia == null);
        JComboBox<String> tipo = formulario.lista("Tipo de producto:", TIPOS);
        JTextField precio = formulario.texto("Precio:");
        JTextField categoria = formulario.texto("Categoría (artículo de tienda):");
        JCheckBox caliente = formulario.casilla("La bebida es caliente");
        JTextArea alergenos = formulario.area("Alérgenos del snack (uno por línea):");

        if (ejecutarFormulario(sugerencia == null ? "Registrar producto" : "Aprobar sugerencia", formulario, () -> {
            String textoNombre = Campos.texto(nombre.getText(), "Nombre");
            double valor = Campos.decimal(precio.getText(), "Precio");
            Producto producto;

            if (tipo.getSelectedIndex() == 0) {
                producto = new ArticuloTienda(textoNombre, valor, Campos.texto(categoria.getText(), "Categoría"));
            } else if (tipo.getSelectedIndex() == 1) {
                producto = new Bebida(textoNombre, valor, caliente.isSelected());
            } else {
                List<String> lista = new ArrayList<String>();

                for (String linea : alergenos.getText().split("\\n")) {
                    if (!linea.trim().isEmpty()) {
                        lista.add(Campos.texto(linea, "Alérgeno"));
                    }
                }

                producto = new Snack(textoNombre, valor, lista);
            }

            if (sugerencia == null) {
                getClub().getTienda().registrarProducto(producto);
            } else {
                getClub().getTienda().aprobarSugerencia(sugerencia, administrador, producto);
            }
        })) {
            exito(sugerencia == null ? "Producto registrado correctamente." : "Sugerencia aprobada y producto creado.");
        }
    }
}
