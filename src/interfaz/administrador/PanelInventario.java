package interfaz.administrador;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formato;
import interfaz.comun.Formulario;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import tiendaclub.inventario.ExistenciaInventario;
import tiendaclub.inventario.Producto;
import tiendaclub.inventario.UbicacionInventario;
import utilidades.excepciones.InventarioInsuficienteException;

/*
 * Boceto "Ubicaciones e inventario": registrar ubicaciones y ver cuántas unidades hay en cada una.
 * Boceto "Reabastecer y trasladar": agregar unidades a una ubicación o moverlas entre dos.
 * Las dos pantallas comparten la misma tabla; cambian los botones.
 */
@SuppressWarnings("serial")
public class PanelInventario extends PanelTabla<ExistenciaInventario> {
    private static final String UBICACION = "UBICACION";
    private static final String REABASTECER = "REABASTECER";
    private static final String TRASLADAR = "TRASLADAR";

    public PanelInventario(PanelDashboard tablero, boolean gestionarExistencias) {
        super(tablero, gestionarExistencias ? "Reabastecer y trasladar" : "Ubicaciones e inventario",
                "Ubicación", "Producto", "Tipo", "Precio", "Unidades");

        if (gestionarExistencias) {
            agregarBoton("Reabastecer producto", REABASTECER);
            agregarBoton("Trasladar entre ubicaciones", TRASLADAR);
        } else {
            agregarBoton("Registrar ubicación", UBICACION);
        }

        agregarBotonVolver("Volver");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (UbicacionInventario ubicacion : getClub().getTienda().getUbicacionesInventario()) {
            if (ubicacion.getExistencias().isEmpty()) {
                tabla.agregarFila(null, ubicacion.getNombre(), "Sin existencias", "", "", "");
            }

            for (ExistenciaInventario existencia : ubicacion.getExistencias()) {
                Producto producto = existencia.getProducto();
                tabla.agregarFila(existencia, ubicacion.getNombre(), producto.getNombre(),
                        producto.getTipoProducto(), Formato.dinero(producto.getPrecio()), existencia.getCantidad());
            }
        }
    }

    @Override
    protected void ejecutarAccion(String comando) throws InventarioInsuficienteException {
        switch (comando) {
            case UBICACION:
                registrarUbicacion();
                break;
            case REABASTECER:
                reabastecer();
                break;
            case TRASLADAR:
                trasladar();
                break;
            default:
                break;
        }
    }

    private void registrarUbicacion() {
        Formulario formulario = new Formulario();
        JTextField nombre = formulario.texto("Nombre de la ubicación:");

        if (ejecutarFormulario("Registrar ubicación", formulario, () -> getClub().getTienda().registrarUbicacionInventario(
                new UbicacionInventario(Campos.texto(nombre.getText(), "Nombre"))))) {
            exito("Ubicación registrada correctamente.");
        }
    }

    private void reabastecer() {
        Formulario formulario = new Formulario();
        JComboBox<Opcion<Producto>> producto = listaProductos(formulario);
        JComboBox<Opcion<UbicacionInventario>> ubicacion = listaUbicaciones(formulario, "Ubicación:");
        JTextField cantidad = formulario.texto("Cantidad que desea agregar:");

        if (ejecutarFormulario("Reabastecer producto", formulario, () -> getClub().getTienda().reabastecerProducto(
                Campos.seleccion(Opcion.<Producto>valorDe(producto.getSelectedItem()), "un producto"),
                Campos.seleccion(Opcion.<UbicacionInventario>valorDe(ubicacion.getSelectedItem()), "una ubicación"),
                Campos.entero(cantidad.getText(), "Cantidad")))) {
            exito("Producto reabastecido correctamente.");
        }
    }

    private void trasladar() {
        Formulario formulario = new Formulario();
        JComboBox<Opcion<Producto>> producto = listaProductos(formulario);
        JComboBox<Opcion<UbicacionInventario>> origen = listaUbicaciones(formulario, "Ubicación de origen:");
        JComboBox<Opcion<UbicacionInventario>> destino = listaUbicaciones(formulario, "Ubicación de destino:");
        JTextField cantidad = formulario.texto("Cantidad que desea trasladar:");

        if (ejecutarFormulario("Trasladar producto", formulario, () -> getClub().getTienda().trasladarProducto(
                Campos.seleccion(Opcion.<Producto>valorDe(producto.getSelectedItem()), "un producto"),
                Campos.seleccion(Opcion.<UbicacionInventario>valorDe(origen.getSelectedItem()), "el origen"),
                Campos.seleccion(Opcion.<UbicacionInventario>valorDe(destino.getSelectedItem()), "el destino"),
                Campos.entero(cantidad.getText(), "Cantidad")))) {
            exito("Traslado registrado correctamente. La tabla muestra las nuevas cantidades.");
        }
    }

    private JComboBox<Opcion<Producto>> listaProductos(Formulario formulario) {
        JComboBox<Opcion<Producto>> lista = formulario.lista("Producto:",
                Opcion.crear(getClub().getTienda().getProductos(), p -> p.getNombre() + " (" + p.getTipoProducto() + ")"));
        ExistenciaInventario seleccionada = tabla.getSeleccionado();

        if (seleccionada != null) {
            for (int i = 0; i < lista.getItemCount(); i++) {
                if (lista.getItemAt(i).getValor() == seleccionada.getProducto()) {
                    lista.setSelectedIndex(i);
                }
            }
        }

        return lista;
    }

    private JComboBox<Opcion<UbicacionInventario>> listaUbicaciones(Formulario formulario, String etiqueta) {
        return formulario.lista(etiqueta, Opcion.crear(getClub().getTienda().getUbicacionesInventario(),
                UbicacionInventario::getNombre));
    }
}
