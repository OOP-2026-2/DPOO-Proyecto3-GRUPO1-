package tiendaclub;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import clubdeportivo.ClubDeportivo;
import clubdeportivo.instalaciones.Instalacion;
import clubdeportivo.instalaciones.TipoInstalacion;
import clubdeportivo.torneos.BonoDescuento;
import tiendaclub.inventario.Bebida;
import tiendaclub.inventario.ExistenciaInventario;
import tiendaclub.inventario.MovimientoInventario;
import tiendaclub.inventario.Producto;
import tiendaclub.inventario.SugerenciaProducto;
import tiendaclub.inventario.TipoMovimiento;
import tiendaclub.inventario.UbicacionInventario;
import tiendaclub.ventas.ReporteVentas;
import tiendaclub.ventas.Venta;
import tiendaclub.ventas.descuentos.DescuentoBonoTorneo;
import tiendaclub.ventas.descuentos.DescuentoCodigoCompartido;
import tiendaclub.ventas.descuentos.DescuentoEmpleado;
import tiendaclub.ventas.descuentos.DescuentoPuntos;
import tiendaclub.ventas.detalles.DetalleVenta;
import tiendaclub.ventas.tipos.VentaCafeteria;
import tiendaclub.ventas.tipos.VentaTienda;
import usuarios.tipos.Socio;
import usuarios.tipos.empleados.Administrador;
import utilidades.excepciones.InventarioInsuficienteException;

/*
 * Tienda y cafetería del club: productos, ubicaciones, existencias, movimientos,
 * sugerencias de productos y ventas.
 * Se separó de ClubDeportivo para que esa clase no concentre todas las responsabilidades
 * (principio de responsabilidad única, guía 3.3). Necesita al club solo para validar
 * los códigos de descuento compartidos de los empleados.
 */
public class TiendaClub {
    private final ClubDeportivo club;
    private final List<Producto> productos;
    private final List<UbicacionInventario> ubicacionesInventario;
    private final List<MovimientoInventario> movimientosInventario;
    private final List<SugerenciaProducto> sugerenciasProducto;
    private final List<Venta> ventas;

    public TiendaClub(ClubDeportivo club) {
        if (club == null) {
            throw new IllegalArgumentException("La tienda pertenece a un club");
        }

        this.club = club;
        productos = new ArrayList<Producto>();
        ubicacionesInventario = new ArrayList<UbicacionInventario>();
        movimientosInventario = new ArrayList<MovimientoInventario>();
        sugerenciasProducto = new ArrayList<SugerenciaProducto>();
        ventas = new ArrayList<Venta>();
    }

    // Productos y ubicaciones

    public void registrarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }

        if (buscarProducto(producto.getNombre()) != null) {
            throw new IllegalArgumentException("Ya existe un producto con ese nombre");
        }

        productos.add(producto);
    }

    public Producto buscarProducto(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return null;
        }

        for (Producto producto : productos) {
            if (producto.getNombre().equalsIgnoreCase(nombre)) {
                return producto;
            }
        }

        return null;
    }

    public void registrarUbicacionInventario(UbicacionInventario ubicacion) {
        if (ubicacion == null) {
            throw new IllegalArgumentException("La ubicación no puede ser nula");
        }

        if (buscarUbicacionInventario(ubicacion.getNombre()) != null) {
            throw new IllegalArgumentException("Ya existe una ubicación con ese nombre");
        }

        ubicacionesInventario.add(ubicacion);
    }

    public UbicacionInventario buscarUbicacionInventario(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return null;
        }

        for (UbicacionInventario ubicacion : ubicacionesInventario) {
            if (ubicacion.getNombre().equalsIgnoreCase(nombre)) {
                return ubicacion;
            }
        }

        return null;
    }

    public ExistenciaInventario buscarExistencia(Producto producto, UbicacionInventario ubicacion) {
        if (producto == null || ubicacion == null) {
            return null;
        }

        return ubicacion.buscarExistencia(producto);
    }

    // Movimientos de inventario

    public void registrarMovimiento(MovimientoInventario movimiento) {
        if (movimiento == null || !movimiento.esValido()) {
            throw new IllegalArgumentException("El movimiento no es válido");
        }

        movimientosInventario.add(movimiento);
    }

    public void reabastecerProducto(Producto producto, UbicacionInventario ubicacion, int cantidad) {
        validarProductoYUbicacion(producto, ubicacion);

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        ExistenciaInventario existencia = buscarExistencia(producto, ubicacion);

        if (existencia == null) {
            existencia = new ExistenciaInventario(producto, ubicacion, cantidad);
            ubicacion.agregarExistencia(existencia);
        } else {
            existencia.aumentarCantidad(cantidad);
        }

        MovimientoInventario movimiento = new MovimientoInventario(
                LocalDate.now(), cantidad, TipoMovimiento.REABASTECIMIENTO,
                producto, null, ubicacion);

        registrarMovimiento(movimiento);
    }

    public void trasladarProducto(Producto producto, UbicacionInventario origen,
            UbicacionInventario destino, int cantidad) throws InventarioInsuficienteException {

        validarProductoYUbicacion(producto, origen);
        validarProductoYUbicacion(producto, destino);

        if (origen == destino) {
            throw new IllegalArgumentException("El origen y destino deben ser diferentes");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        ExistenciaInventario existenciaOrigen = buscarExistencia(producto, origen);

        if (existenciaOrigen == null || !existenciaOrigen.tieneCantidad(cantidad)) {
            throw new InventarioInsuficienteException(
                    "Inventario insuficiente para: " + producto.getNombre());
        }

        ExistenciaInventario existenciaDestino = buscarExistencia(producto, destino);

        existenciaOrigen.disminuirCantidad(cantidad);

        if (existenciaDestino == null) {
            existenciaDestino = new ExistenciaInventario(producto, destino, cantidad);
            destino.agregarExistencia(existenciaDestino);
        } else {
            existenciaDestino.aumentarCantidad(cantidad);
        }

        MovimientoInventario movimiento = new MovimientoInventario(
                LocalDate.now(), cantidad, TipoMovimiento.TRASLADO,
                producto, origen, destino);

        registrarMovimiento(movimiento);
    }

    private void validarProductoYUbicacion(Producto producto, UbicacionInventario ubicacion) {
        if (producto == null || ubicacion == null) {
            throw new IllegalArgumentException("El producto y la ubicación son obligatorios");
        }

        if (!productos.contains(producto)) {
            throw new IllegalArgumentException("El producto no está registrado");
        }

        if (!ubicacionesInventario.contains(ubicacion)) {
            throw new IllegalArgumentException("La ubicación no está registrada");
        }
    }

    // Ventas

    public void registrarVenta(Venta venta) {
        if (venta == null) {
            throw new IllegalArgumentException("La venta no puede ser nula");
        }

        ventas.add(venta);
    }

    public void procesarVenta(Venta venta, UbicacionInventario ubicacion)
            throws InventarioInsuficienteException {
        if (venta == null || ubicacion == null) {
            throw new IllegalArgumentException("La venta y la ubicación son obligatorias");
        }

        if (!ubicacionesInventario.contains(ubicacion)) {
            throw new IllegalArgumentException("La ubicación no está registrada");
        }

        if (venta.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("La venta debe contener productos");
        }

        BonoDescuento bono = validarBonoVenta(venta);
        double puntosRedimidos = validarPuntosVenta(venta);
        validarCodigoCompartido(venta);
        validarDescuentoEmpleado(venta);

        Map<Producto, Integer> cantidades = new HashMap<Producto, Integer>();

        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto producto = detalle.getProducto();
            Integer acumulado = cantidades.get(producto);

            if (acumulado == null) {
                acumulado = 0;
            }

            cantidades.put(producto, acumulado + detalle.getCantidad());
        }

        for (Map.Entry<Producto, Integer> entrada : cantidades.entrySet()) {
            ExistenciaInventario existencia = buscarExistencia(entrada.getKey(), ubicacion);

            if (existencia == null || !existencia.tieneCantidad(entrada.getValue())) {
                throw new InventarioInsuficienteException(
                        "Inventario insuficiente para: " + entrada.getKey().getNombre());
            }
        }

        venta.calcularTotal();

        for (Map.Entry<Producto, Integer> entrada : cantidades.entrySet()) {
            Producto producto = entrada.getKey();
            int cantidad = entrada.getValue();
            ExistenciaInventario existencia = buscarExistencia(producto, ubicacion);

            existencia.disminuirCantidad(cantidad);

            MovimientoInventario movimiento = new MovimientoInventario(
                    venta.getFecha(), cantidad, TipoMovimiento.SALIDA,
                    producto, ubicacion, null);

            registrarMovimiento(movimiento);
        }

        if (bono != null) {
            bono.usar();
        }

        if (venta.getComprador() instanceof Socio) {
            Socio socio = (Socio) venta.getComprador();

            if (puntosRedimidos > 0
                    && !socio.redimirPuntos(puntosRedimidos)) {

                throw new IllegalStateException(
                        "No fue posible redimir los puntos");
            }

            socio.agregarPuntos(venta.getPuntosGenerados());
        }

        ventas.add(venta);
    }

    // El descuento de empleado es personal: solo lo usa el empleado al que pertenece
    private void validarDescuentoEmpleado(Venta venta) {
        if (venta.getPoliticaDescuento() instanceof DescuentoEmpleado
                && ((DescuentoEmpleado) venta.getPoliticaDescuento()).getEmpleado() != venta.getComprador()) {
            throw new IllegalArgumentException(
                    "El descuento de empleado solo lo puede usar el empleado al que pertenece");
        }
    }

    private BonoDescuento validarBonoVenta(Venta venta) {
        if (!(venta.getPoliticaDescuento() instanceof DescuentoBonoTorneo)) {
            return null;
        }

        if (!(venta.getComprador() instanceof Socio)) {
            throw new IllegalArgumentException(
                    "Solo un socio puede utilizar un bono de torneo");
        }

        DescuentoBonoTorneo descuento =
                (DescuentoBonoTorneo) venta.getPoliticaDescuento();

        BonoDescuento bono = descuento.getBono();
        Socio comprador = (Socio) venta.getComprador();

        if (bono.getSocio() != comprador) {
            throw new IllegalArgumentException(
                    "El bono no pertenece al comprador de la venta");
        }

        if (!comprador.getBonos().contains(bono)) {
            throw new IllegalArgumentException(
                    "El bono no está registrado para el socio");
        }

        if (!bono.estaDisponible()) {
            throw new IllegalArgumentException(
                    "El bono no está disponible");
        }

        return bono;
    }

    private double validarPuntosVenta(Venta venta) {
        if (!(venta.getPoliticaDescuento() instanceof DescuentoPuntos)) {
            return 0;
        }

        if (!(venta.getComprador() instanceof Socio)) {
            throw new IllegalArgumentException(
                    "Solo un socio puede redimir puntos");
        }

        DescuentoPuntos descuento = (DescuentoPuntos) venta.getPoliticaDescuento();
        double puntos = descuento.getPuntosRedimidos();
        Socio socio = (Socio) venta.getComprador();

        if (puntos > socio.getPuntosFidelidad()) {
            throw new IllegalArgumentException(
                    "El socio no tiene suficientes puntos");
        }

        if (puntos > venta.calcularSubtotal()) {
            throw new IllegalArgumentException(
                    "No se pueden redimir más puntos que el subtotal");
        }

        return puntos;
    }

    private void validarCodigoCompartido(Venta venta) {
        if (!(venta.getPoliticaDescuento()
                instanceof DescuentoCodigoCompartido)) {

            return;
        }

        DescuentoCodigoCompartido descuento =
                (DescuentoCodigoCompartido) venta.getPoliticaDescuento();

        if (club.buscarEmpleadoPorCodigoDescuento(
                descuento.getCodigo()) == null) {

            throw new IllegalArgumentException(
                    "El código de descuento compartido no es válido");
        }
    }

    // Reporte de ventas entre dos fechas (incluidas), con el dinero de cada rubro
    public ReporteVentas generarReporteVentas(LocalDate desde, LocalDate hasta) {
        ReporteVentas reporte = new ReporteVentas(desde, hasta);

        reporte.registrarRubro(VentaTienda.RUBRO);
        reporte.registrarRubro(VentaCafeteria.RUBRO);

        for (Venta venta : ventas) {
            if (reporte.incluye(venta.getFecha())) {
                reporte.agregarVenta(venta);
            }
        }

        return reporte;
    }

    // Devuelve null si no hay ventas registradas
    public LocalDate getFechaPrimeraVenta() {
        LocalDate primera = null;

        for (Venta venta : ventas) {
            if (primera == null || venta.getFecha().isBefore(primera)) {
                primera = venta.getFecha();
            }
        }

        return primera;
    }

    public LocalDate getFechaUltimaVenta() {
        LocalDate ultima = null;

        for (Venta venta : ventas) {
            if (ultima == null || venta.getFecha().isAfter(ultima)) {
                ultima = venta.getFecha();
            }
        }

        return ultima;
    }

    public int contarUnidadesMovidas(TipoMovimiento tipo) {
        int unidades = 0;

        for (MovimientoInventario movimiento : movimientosInventario) {
            if (movimiento.getTipo() == tipo) {
                unidades += movimiento.getCantidad();
            }
        }

        return unidades;
    }

    // Sugerencias de productos

    public void registrarSugerencia(SugerenciaProducto sugerencia) {
        if (sugerencia == null) {
            throw new IllegalArgumentException("La sugerencia no puede ser nula");
        }

        sugerenciasProducto.add(sugerencia);
    }

    public void aprobarSugerencia(SugerenciaProducto sugerencia,
            Administrador administrador, Producto producto) {

        if (sugerencia == null || administrador == null || producto == null) {
            throw new IllegalArgumentException("Los datos de aprobación son obligatorios");
        }

        if (!sugerenciasProducto.contains(sugerencia)) {
            throw new IllegalArgumentException("La sugerencia no está registrada");
        }

        if (!sugerencia.getNombre().equalsIgnoreCase(
                producto.getNombre())) {

            throw new IllegalArgumentException(
                    "El producto debe corresponder a la sugerencia");
        }

        if (buscarProducto(producto.getNombre()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe un producto con ese nombre");
        }

        sugerencia.aprobar(administrador, producto);
        registrarProducto(producto);
    }

    public void rechazarSugerencia(SugerenciaProducto sugerencia, Administrador administrador) {
        if (sugerencia == null || administrador == null) {
            throw new IllegalArgumentException("Los datos del rechazo son obligatorios");
        }

        if (!sugerenciasProducto.contains(sugerencia)) {
            throw new IllegalArgumentException("La sugerencia no está registrada");
        }

        sugerencia.rechazar(administrador);
    }

    // Reglas de productos en instalaciones

    public void validarIngresoProducto(Producto producto, Instalacion instalacion) {
        if (producto == null || instalacion == null) {
            throw new IllegalArgumentException("El producto y la instalación son obligatorios");
        }

        if (!(producto instanceof Bebida)) {
            return;
        }

        Bebida bebida = (Bebida) producto;

        if (!bebida.isCaliente()) {
            return;
        }

        boolean esPadel = instalacion.getTipo() == TipoInstalacion.CANCHA_PADEL;
        boolean esMesaTechada = instalacion.getTipo() == TipoInstalacion.MESA_TENIS_MESA
                && instalacion.isTechada();

        if (esPadel || esMesaTechada) {
            throw new IllegalArgumentException(
                    "No se permiten bebidas calientes en esta instalación");
        }
    }

    public List<Producto> getProductos() {
        return new ArrayList<Producto>(productos);
    }

    public List<UbicacionInventario> getUbicacionesInventario() {
        return new ArrayList<UbicacionInventario>(ubicacionesInventario);
    }

    public List<MovimientoInventario> getMovimientosInventario() {
        return new ArrayList<MovimientoInventario>(movimientosInventario);
    }

    public List<SugerenciaProducto> getSugerenciasProducto() {
        return new ArrayList<SugerenciaProducto>(sugerenciasProducto);
    }

    public List<Venta> getVentas() {
        return new ArrayList<Venta>(ventas);
    }
}
