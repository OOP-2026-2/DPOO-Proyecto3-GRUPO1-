package interfaz.compartido;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;

import clubdeportivo.torneos.BonoDescuento;
import interfaz.PanelDashboard;
import interfaz.comun.Campos;
import interfaz.comun.Formato;
import interfaz.comun.Formulario;
import interfaz.comun.Opcion;
import interfaz.comun.PanelTabla;
import interfaz.comun.TablaDatos;
import tiendaclub.inventario.ExistenciaInventario;
import tiendaclub.inventario.Producto;
import tiendaclub.inventario.UbicacionInventario;
import tiendaclub.ventas.Venta;
import tiendaclub.ventas.descuentos.DescuentoBonoTorneo;
import tiendaclub.ventas.descuentos.DescuentoCodigoCompartido;
import tiendaclub.ventas.descuentos.DescuentoEmpleado;
import tiendaclub.ventas.descuentos.DescuentoPuntos;
import tiendaclub.ventas.descuentos.PoliticaDescuento;
import tiendaclub.ventas.descuentos.SinDescuento;
import tiendaclub.ventas.detalles.DetalleVenta;
import tiendaclub.ventas.tipos.VentaCafeteria;
import tiendaclub.ventas.tipos.VentaTienda;
import usuarios.Comprador;
import usuarios.tipos.Empleado;
import usuarios.tipos.Socio;
import utilidades.excepciones.InventarioInsuficienteException;

/*
 * Boceto "Compras": se escoge dónde comprar (tienda o cafetería), el descuento (bono opcional),
 * los productos disponibles y su cantidad. Al confirmar se verifica que haya unidades suficientes,
 * se registra la venta, se actualiza el inventario y se muestra la confirmación.
 * El descuento se elige como una PoliticaDescuento (patrón Strategy del Proyecto 2).
 */
@SuppressWarnings("serial")
public class PanelCompras extends PanelTabla<ExistenciaInventario> {
    private static final String CAMBIAR = "CAMBIAR";
    private static final String AGREGAR = "AGREGAR";
    private static final String QUITAR = "QUITAR";
    private static final String CONFIRMAR = "CONFIRMAR";
    private static final String TIENDA = "Tienda";
    private static final String CAFETERIA = "Cafetería";
    private static final String SIN_DESCUENTO = "Sin descuento";
    private static final String PUNTOS = "Redimir puntos de fidelidad";
    private static final String CODIGO = "Código compartido de un empleado";

    private final Comprador comprador;
    private final JComboBox<String> rubro;
    private final JComboBox<Opcion<UbicacionInventario>> ubicacion;
    private final JComboBox<Opcion<Object>> descuento;
    private final JTextField valorDescuento;
    private final JCheckBox propina;
    private final JSpinner cantidad;
    private final TablaDatos<Producto> carrito;
    private final Map<Producto, Integer> cantidades;
    private final JLabel resumen;
    private String rubroAnterior;
    private String ultimoRubro = TIENDA;

    public PanelCompras(PanelDashboard tablero, Comprador comprador) {
        super(tablero, "Compras", "Producto", "Tipo", "Precio unitario", "Disponible");
        this.comprador = comprador;
        this.cantidades = new LinkedHashMap<Producto, Integer>();

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rubro = new JComboBox<String>(new String[] { TIENDA, CAFETERIA });
        ubicacion = Formulario.crearLista(Opcion.crear(getClub().getTienda().getUbicacionesInventario(),
                UbicacionInventario::getNombre));
        descuento = Formulario.crearLista(opcionesDescuento());
        valorDescuento = new JTextField(10);
        valorDescuento.setToolTipText("Puntos que desea redimir o código compartido");
        propina = new JCheckBox("Incluir propina sugerida (10 %)");
        filtros.add(new JLabel("Compra en:"));
        filtros.add(rubro);
        filtros.add(new JLabel("Ubicación:"));
        filtros.add(ubicacion);
        filtros.add(new JLabel("Descuento (opcional):"));
        filtros.add(descuento);
        filtros.add(new JLabel("Puntos o código:"));
        filtros.add(valorDescuento);
        filtros.add(propina);
        seleccionarUbicacion(TIENDA);
        rubroAnterior = rubro.getSelectedItem() + "|" + ubicacion.getSelectedItem();
        ponerEncimaDeLaTabla(filtros);

        cantidad = Campos.numero(1, 1, 999);
        carrito = new TablaDatos<Producto>("En la compra", "Cantidad", "Subtotal");
        carrito.setPreferredSize(new Dimension(400, 140));
        resumen = new JLabel();
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(new JLabel("Cantidad:"));
        acciones.add(cantidad);
        acciones.add(crearBoton("Agregar a la compra", AGREGAR));
        acciones.add(crearBoton("Quitar de la compra", QUITAR));
        JPanel abajo = new JPanel(new BorderLayout(5, 5));
        abajo.add(acciones, BorderLayout.NORTH);
        abajo.add(carrito, BorderLayout.CENTER);
        abajo.add(resumen, BorderLayout.SOUTH);
        ponerDebajoDeLaTabla(abajo);

        agregarBoton("Confirmar compra", CONFIRMAR);
        agregarBotonVolver("Volver al menú");

        // La pantalla observa sus filtros: al cambiar uno se vuelve a calcular (patrón Observador)
        escuchar(rubro);
        escuchar(ubicacion);
        escuchar(descuento);
        propina.setActionCommand(CAMBIAR);
        propina.addActionListener(this);
        valorDescuento.setActionCommand(CAMBIAR);
        valorDescuento.addActionListener(this);
        refrescar();
    }

    private void escuchar(JComboBox<?> lista) {
        lista.setActionCommand(CAMBIAR);
        lista.addActionListener(this);
    }

    // Por defecto se compra en la ubicación que se llama como el rubro (Tienda o Cafetería)
    private void seleccionarUbicacion(String nombre) {
        for (int i = 0; i < ubicacion.getItemCount(); i++) {
            if (ubicacion.getItemAt(i).toString().equalsIgnoreCase(nombre)) {
                ubicacion.setSelectedIndex(i);
            }
        }
    }

    // Los empleados tienen su descuento fijo; un socio puede usar bonos, puntos o un código
    private List<Opcion<Object>> opcionesDescuento() {
        List<Opcion<Object>> opciones = new ArrayList<Opcion<Object>>();

        if (comprador instanceof Empleado) {
            Empleado empleado = (Empleado) comprador;
            opciones.add(new Opcion<Object>(empleado, "Descuento de empleado ("
                    + Formato.porcentaje(empleado.getPorcentajeDescuento() * 100) + ")"));
            return opciones;
        }

        opciones.add(new Opcion<Object>(SIN_DESCUENTO, SIN_DESCUENTO));

        if (comprador instanceof Socio) {
            Socio socio = (Socio) comprador;

            for (BonoDescuento bono : socio.getBonosDisponibles()) {
                opciones.add(new Opcion<Object>(bono, "Bono: " + bono.getDescripcion()));
            }

            opciones.add(new Opcion<Object>(PUNTOS, PUNTOS + " (" + Formato.puntos(socio.getPuntosFidelidad())
                    + " disponibles, 1 punto = $1)"));
        }

        opciones.add(new Opcion<Object>(CODIGO, CODIGO));
        return opciones;
    }

    private boolean esCafeteria() {
        return CAFETERIA.equals(rubro.getSelectedItem());
    }

    // Una venta nueva con la política escogida: sirve para filtrar productos y estimar el total
    private Venta crearVenta(boolean validarDescuento) {
        PoliticaDescuento politica = crearPolitica(validarDescuento);
        return esCafeteria()
                ? new VentaCafeteria(LocalDate.now(), comprador, politica)
                : new VentaTienda(LocalDate.now(), comprador, politica);
    }

    private PoliticaDescuento crearPolitica(boolean validar) {
        Object elegido = Opcion.valorDe(descuento.getSelectedItem());

        if (elegido instanceof Empleado) {
            return new DescuentoEmpleado((Empleado) elegido);
        }

        if (elegido instanceof BonoDescuento) {
            return new DescuentoBonoTorneo((BonoDescuento) elegido);
        }

        if (PUNTOS.equals(elegido)) {
            if (!validar && valorDescuento.getText().trim().isEmpty()) {
                return new SinDescuento();
            }

            double puntos = Campos.decimal(valorDescuento.getText(), "Los puntos que desea redimir");
            double disponibles = ((Socio) comprador).getPuntosFidelidad();

            if (puntos <= 0 || puntos > disponibles) {
                throw new IllegalArgumentException("Los puntos deben estar entre 1 y " + Formato.puntos(disponibles));
            }

            return new DescuentoPuntos(puntos);
        }

        if (CODIGO.equals(elegido)) {
            if (!validar && valorDescuento.getText().trim().isEmpty()) {
                return new SinDescuento();
            }

            String codigo = Campos.texto(valorDescuento.getText(), "El código compartido");

            if (getClub().buscarEmpleadoPorCodigoDescuento(codigo) == null) {
                throw new IllegalArgumentException("El código compartido no es válido");
            }

            return new DescuentoCodigoCompartido(codigo);
        }

        return new SinDescuento();
    }

    @Override
    protected void llenar() {
        UbicacionInventario lugar = Opcion.valorDe(ubicacion.getSelectedItem());
        propina.setEnabled(esCafeteria());

        if (lugar == null) {
            return;
        }

        Venta venta = crearVenta(false);

        for (ExistenciaInventario existencia : lugar.getExistencias()) {
            Producto producto = existencia.getProducto();

            if (existencia.getCantidad() > 0 && venta.admiteProducto(producto)) {
                tabla.agregarFila(existencia, producto.getNombre(), producto.getTipoProducto(),
                        Formato.dinero(producto.getPrecio()), existencia.getCantidad());
            }
        }

        actualizarCarrito();
    }

    // Total estimado con el descuento, el impuesto y la propina que calcula el modelo
    private void actualizarCarrito() {
        carrito.limpiar();
        Venta venta;

        try {
            venta = estimar(false);
        } catch (IllegalArgumentException e) {
            venta = null;
        }

        for (Map.Entry<Producto, Integer> entrada : cantidades.entrySet()) {
            carrito.agregarFila(entrada.getKey(), entrada.getKey().getNombre(), entrada.getValue(),
                    Formato.dinero(entrada.getKey().getPrecio() * entrada.getValue()));
        }

        if (venta == null || cantidades.isEmpty()) {
            resumen.setText("Agregue productos para ver el total.");
            return;
        }

        resumen.setText("<html>Subtotal: " + Formato.dinero(venta.getSubtotal())
                + " &nbsp; Descuento: " + Formato.dinero(venta.getDescuento())
                + " &nbsp; Impuesto: " + Formato.dinero(venta.getImpuesto())
                + (venta.getCargosAdicionales() > 0 ? " &nbsp; Propina: " + Formato.dinero(venta.getCargosAdicionales()) : "")
                + " &nbsp; <b>Total: " + Formato.dinero(venta.getTotal()) + "</b></html>");
    }

    private Venta estimar(boolean validarDescuento) {
        Venta venta = crearVenta(validarDescuento);

        for (Map.Entry<Producto, Integer> entrada : cantidades.entrySet()) {
            venta.agregarDetalle(entrada.getKey(), entrada.getValue());
        }

        if (venta instanceof VentaCafeteria) {
            ((VentaCafeteria) venta).finalizarVenta(propina.isSelected());
        } else {
            ((VentaTienda) venta).finalizarVenta();
        }

        return venta;
    }

    @Override
    protected void ejecutarAccion(String comando) throws InventarioInsuficienteException {
        switch (comando) {
            case CAMBIAR:
                // Al pasar de tienda a cafetería se propone la ubicación con ese nombre
                if (!rubro.getSelectedItem().equals(ultimoRubro)) {
                    ultimoRubro = (String) rubro.getSelectedItem();
                    seleccionarUbicacion(ultimoRubro);
                }

                if (cambioElTipoDeCompra()) {
                    cantidades.clear();
                }

                refrescar();
                break;
            case AGREGAR:
                agregar();
                break;
            case QUITAR:
                cantidades.remove(carrito.exigirSeleccion("un producto de la compra"));
                actualizarCarrito();
                break;
            case CONFIRMAR:
                confirmar();
                break;
            default:
                break;
        }
    }

    // Si cambia tienda/cafetería o la ubicación, los productos escogidos ya no aplican
    private boolean cambioElTipoDeCompra() {
        String actual = rubro.getSelectedItem() + "|" + ubicacion.getSelectedItem();
        boolean cambio = !actual.equals(rubroAnterior);
        rubroAnterior = actual;
        return cambio;
    }

    private void agregar() {
        ExistenciaInventario existencia = tabla.exigirSeleccion("un producto");
        int pedida = Campos.leerNumero(cantidad);
        Integer actual = cantidades.get(existencia.getProducto());
        int total = pedida + (actual == null ? 0 : actual);

        if (total > existencia.getCantidad()) {
            throw new IllegalArgumentException("Solo hay " + existencia.getCantidad() + " unidades de "
                    + existencia.getProducto().getNombre() + " en esta ubicación");
        }

        cantidades.put(existencia.getProducto(), total);
        actualizarCarrito();
    }

    private void confirmar() throws InventarioInsuficienteException {
        if (cantidades.isEmpty()) {
            throw new IllegalArgumentException("Agregue al menos un producto a la compra");
        }

        UbicacionInventario lugar = Campos.seleccion(Opcion.<UbicacionInventario>valorDe(ubicacion.getSelectedItem()),
                "una ubicación");
        Venta venta = estimar(true);
        getClub().getTienda().procesarVenta(venta, lugar);
        cantidades.clear();

        StringBuilder recibo = new StringBuilder("Compra registrada en " + venta.getRubro() + ":\n");

        for (DetalleVenta detalle : venta.getDetalles()) {
            recibo.append("- ").append(detalle.getProducto().getNombre()).append(" x").append(detalle.getCantidad())
                    .append(" = ").append(Formato.dinero(detalle.getSubtotal())).append("\n");
        }

        recibo.append("Subtotal: ").append(Formato.dinero(venta.getSubtotal()))
                .append("\nDescuento: ").append(Formato.dinero(venta.getDescuento()))
                .append("\nImpuesto: ").append(Formato.dinero(venta.getImpuesto()));

        if (venta.getCargosAdicionales() > 0) {
            recibo.append("\nPropina: ").append(Formato.dinero(venta.getCargosAdicionales()));
        }

        recibo.append("\nTotal: ").append(Formato.dinero(venta.getTotal()));

        if (comprador instanceof Socio) {
            recibo.append("\nPuntos ganados: ").append(Formato.puntos(venta.getPuntosGenerados()))
                    .append(" | Puntos acumulados: ").append(Formato.puntos(((Socio) comprador).getPuntosFidelidad()));
        }

        // Un bono usado o los puntos redimidos cambian las opciones de descuento
        descuento.removeAllItems();

        for (Opcion<Object> opcion : opcionesDescuento()) {
            descuento.addItem(opcion);
        }

        exito(recibo.toString());
    }
}
