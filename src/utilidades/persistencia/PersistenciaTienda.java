package utilidades.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import clubdeportivo.ClubDeportivo;
import clubdeportivo.torneos.BonoDescuento;
import clubdeportivo.turnos.EstadoSolicitud;
import tiendaclub.inventario.ArticuloTienda;
import tiendaclub.inventario.Bebida;
import tiendaclub.inventario.ExistenciaInventario;
import tiendaclub.inventario.MovimientoInventario;
import tiendaclub.inventario.Producto;
import tiendaclub.inventario.Snack;
import tiendaclub.inventario.SugerenciaProducto;
import tiendaclub.inventario.TipoMovimiento;
import tiendaclub.inventario.UbicacionInventario;
import tiendaclub.ventas.Venta;
import tiendaclub.ventas.descuentos.DescuentoCodigoCompartido;
import tiendaclub.ventas.descuentos.DescuentoBonoTorneo;
import tiendaclub.ventas.descuentos.DescuentoPuntos;
import tiendaclub.ventas.descuentos.DescuentoEmpleado;
import tiendaclub.ventas.descuentos.PoliticaDescuento;
import tiendaclub.ventas.descuentos.SinDescuento;
import tiendaclub.ventas.detalles.DetalleVenta;
import tiendaclub.ventas.tipos.VentaCafeteria;
import tiendaclub.ventas.tipos.VentaTienda;
import usuarios.Comprador;
import usuarios.Usuario;
import usuarios.tipos.Empleado;
import usuarios.tipos.Socio;
import usuarios.tipos.empleados.Administrador;

// Lee y escribe en archivos de texto la tienda y la cafetería: productos, inventario, movimientos, sugerencias y ventas.
// PersistenciaClub decide en qué orden se cargan las sub-persistencias,
// porque algunos datos necesitan que otros ya estén cargados.
class PersistenciaTienda {
    private final LineasOmitidas omitidas;
    private final Path archivoProductos;
    private final Path archivoInventario;
    private final Path archivoMovimientos;
    private final Path archivoVentas;
    private final Path archivoSugerencias;

    PersistenciaTienda(Path carpeta, LineasOmitidas omitidas) {
        this.omitidas = omitidas;
        archivoProductos = carpeta.resolve("productos.txt");
        archivoInventario = carpeta.resolve("inventario.txt");
        archivoMovimientos = carpeta.resolve("movimientos.txt");
        archivoVentas = carpeta.resolve("ventas.txt");
        archivoSugerencias = carpeta.resolve("sugerencias.txt");
    }

    void guardar(ClubDeportivo club) throws IOException {
        guardarProductos(club);
        guardarInventario(club);
        guardarMovimientos(club);
        guardarSugerencias(club);
        guardarVentas(club);
    }

    void cargar(ClubDeportivo club) throws IOException {
        cargarProductos(club);
        cargarInventario(club);
        cargarMovimientos(club);
        cargarSugerencias(club);
        cargarVentas(club);
    }

    // Productos

    private void guardarProductos(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoProductos)) {
            for (Producto producto : club.getTienda().getProductos()) {
                if (producto instanceof ArticuloTienda) {
                    ArticuloTienda articulo = (ArticuloTienda) producto;

                    escritor.write("ARTICULO;"
                            + articulo.getNombre() + ";"
                            + articulo.getPrecio() + ";"
                            + articulo.getCategoria());
                } else if (producto instanceof Bebida) {
                    Bebida bebida = (Bebida) producto;

                    escritor.write("BEBIDA;"
                            + bebida.getNombre() + ";"
                            + bebida.getPrecio() + ";"
                            + bebida.isCaliente());
                } else if (producto instanceof Snack) {
                    Snack snack = (Snack) producto;
                    StringBuilder alergenos = new StringBuilder();

                    for (String alergeno : snack.getAlergenos()) {
                        if (alergenos.length() > 0) {
                            alergenos.append(",");
                        }
                        alergenos.append(alergeno);
                    }

                    escritor.write("SNACK;"
                            + snack.getNombre() + ";"
                            + snack.getPrecio() + ";"
                            + alergenos);
                } else {
                    continue;
                }

                escritor.newLine();
            }
        }
    }

    private void cargarProductos(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoProductos)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoProductos)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 3) {
                    omitidas.registrar(archivoProductos, linea, "faltan datos");
                    continue;
                }

                Producto producto;

                if (datos.length >= 4 && datos[0].equals("ARTICULO")) {
                    producto = new ArticuloTienda(
                            datos[1], Double.parseDouble(datos[2]), datos[3]);
                } else if (datos.length >= 4 && datos[0].equals("BEBIDA")) {
                    producto = new Bebida(
                            datos[1], Double.parseDouble(datos[2]),
                            Boolean.parseBoolean(datos[3]));
                } else if (datos.length >= 4 && datos[0].equals("SNACK")) {
                    List<String> alergenos = new ArrayList<String>();

                    if (!datos[3].trim().isEmpty()) {
                        String[] listaAlergenos = datos[3].split(",");

                        for (String alergeno : listaAlergenos) {
                            alergenos.add(alergeno);
                        }
                    }

                    producto = new Snack(
                            datos[1], Double.parseDouble(datos[2]), alergenos);
                } else {
                    producto = new ArticuloTienda(
                            datos[0], Double.parseDouble(datos[1]), datos[2]);
                }

                club.getTienda().registrarProducto(producto);
            }
        }
    }

    // Inventario

    private void guardarInventario(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoInventario)) {
            for (UbicacionInventario ubicacion : club.getTienda().getUbicacionesInventario()) {
                if (ubicacion.getExistencias().isEmpty()) {
                    escritor.write(";" + ubicacion.getNombre() + ";0");
                    escritor.newLine();
                }

                for (ExistenciaInventario existencia : ubicacion.getExistencias()) {

                    escritor.write(
                            existencia.getProducto().getNombre() + ";"
                                    + ubicacion.getNombre() + ";"
                                    + existencia.getCantidad());

                    escritor.newLine();
                }
            }
        }
    }

    private void cargarInventario(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoInventario)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoInventario)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 3) {
                    omitidas.registrar(archivoInventario, linea, "faltan datos");
                    continue;
                }

                // Una ubicación vacía no tiene un producto que pueda identificarse en la primera columna.
                if (datos[0].isEmpty() && !datos[1].trim().isEmpty() && "0".equals(datos[2])) {
                    if (club.getTienda().buscarUbicacionInventario(datos[1]) == null) {
                        club.getTienda().registrarUbicacionInventario(new UbicacionInventario(datos[1]));
                    }
                    continue;
                }

                Producto producto = club.getTienda().buscarProducto(datos[0]);

                if (producto == null) {
                    omitidas.registrar(archivoInventario, linea, "el producto no existe");
                    continue;
                }

                UbicacionInventario ubicacion = club.getTienda().buscarUbicacionInventario(datos[1]);

                if (ubicacion == null) {
                    ubicacion = new UbicacionInventario(datos[1]);

                    club.getTienda().registrarUbicacionInventario(ubicacion);
                }

                ExistenciaInventario existencia = new ExistenciaInventario(
                        producto,
                        ubicacion,
                        Integer.parseInt(datos[2]));

                ubicacion.agregarExistencia(existencia);
            }
        }
    }

    // Movimientos

    private void guardarMovimientos(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoMovimientos)) {
            for (MovimientoInventario movimiento : club.getTienda().getMovimientosInventario()) {

                String origen = "";
                String destino = "";

                if (movimiento.getOrigen() != null) {
                    origen = movimiento.getOrigen().getNombre();
                }

                if (movimiento.getDestino() != null) {
                    destino = movimiento.getDestino().getNombre();
                }

                escritor.write(movimiento.getFecha() + ";"
                        + movimiento.getCantidad() + ";"
                        + movimiento.getTipo() + ";"
                        + movimiento.getProducto().getNombre() + ";"
                        + origen + ";"
                        + destino);

                escritor.newLine();
            }
        }
    }

    private void cargarMovimientos(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoMovimientos)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoMovimientos)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 6) {
                    omitidas.registrar(archivoMovimientos, linea, "faltan datos");
                    continue;
                }

                Producto producto = club.getTienda().buscarProducto(datos[3]);

                if (producto == null) {
                    omitidas.registrar(archivoMovimientos, linea, "el producto no existe");
                    continue;
                }

                UbicacionInventario origen = null;
                UbicacionInventario destino = null;

                if (!datos[4].isEmpty()) {
                    origen = club.getTienda().buscarUbicacionInventario(datos[4]);
                }

                if (!datos[5].isEmpty()) {
                    destino = club.getTienda().buscarUbicacionInventario(datos[5]);
                }

                MovimientoInventario movimiento = new MovimientoInventario(
                        LocalDate.parse(datos[0]),
                        Integer.parseInt(datos[1]),
                        TipoMovimiento.valueOf(datos[2]),
                        producto,
                        origen,
                        destino);

                club.getTienda().registrarMovimiento(movimiento);
            }
        }
    }

    // Ventas

    private void guardarVentas(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoVentas)) {
            for (Venta venta : club.getTienda().getVentas()) {
                if (!(venta.getComprador() instanceof Usuario)) {
                    continue;
                }

                String tipoVenta;

                if (venta instanceof VentaCafeteria) {
                    tipoVenta = "CAFETERIA";
                } else {
                    tipoVenta = "TIENDA";
                }

                String tipoDescuento;
                String datoDescuento = "";

                if (venta.getPoliticaDescuento() instanceof DescuentoBonoTorneo) {
                    tipoDescuento = "BONO_TORNEO";
                    BonoDescuento bono = ((DescuentoBonoTorneo) venta.getPoliticaDescuento()).getBono();
                    datoDescuento = String.valueOf(bono.getSocio().getBonos().indexOf(bono));
                } else if (venta.getPoliticaDescuento() instanceof DescuentoPuntos) {
                    tipoDescuento = "PUNTOS";
                    datoDescuento = String.valueOf(
                            ((DescuentoPuntos) venta.getPoliticaDescuento())
                                    .getPuntosRedimidos());
                } else if (venta.getPoliticaDescuento() instanceof DescuentoCodigoCompartido) {
                    tipoDescuento = "CODIGO_COMPARTIDO";
                    String codigo = ((DescuentoCodigoCompartido) venta.getPoliticaDescuento())
                            .getCodigo();
                    datoDescuento = codigo == null ? "" : codigo;
                } else if (venta.getPoliticaDescuento() instanceof DescuentoEmpleado) {
                    tipoDescuento = "EMPLEADO";
                } else {
                    tipoDescuento = "SIN_DESCUENTO";
                }

                boolean incluyePropina = venta instanceof VentaCafeteria
                        && ((VentaCafeteria) venta)
                                .getPropina() > 0;

                StringBuilder detalles = new StringBuilder();

                for (DetalleVenta detalle : venta.getDetalles()) {

                    if (detalles.length() > 0) {
                        detalles.append("|");
                    }

                    detalles.append(
                            detalle.getProducto().getNombre())
                            .append(",")
                            .append(detalle.getCantidad())
                            .append(",")
                            .append(detalle.getPrecioUnitario());
                }

                Usuario comprador = (Usuario) venta.getComprador();

                escritor.write(venta.getFecha() + ";"
                        + comprador.getId() + ";"
                        + tipoVenta + ";"
                        + tipoDescuento + ";"
                        + datoDescuento + ";"
                        + incluyePropina + ";"
                        + detalles);

                escritor.newLine();
            }
        }
    }

    private void cargarVentas(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoVentas)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoVentas)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 6) {
                    omitidas.registrar(archivoVentas, linea, "faltan datos");
                    continue;
                }

                boolean formatoNuevo = datos.length >= 7;

                Usuario usuario = club.buscarUsuario(datos[1]);

                if (!(usuario instanceof Comprador)) {
                    omitidas.registrar(archivoVentas, linea, "el comprador no existe");
                    continue;
                }

                LocalDate fecha = LocalDate.parse(datos[0]);

                Comprador comprador = (Comprador) usuario;

                boolean usaCodigoCompartido = !formatoNuevo
                        && Boolean.parseBoolean(datos[3]);

                boolean incluyePropina = Boolean.parseBoolean(
                        formatoNuevo ? datos[5] : datos[4]);

                PoliticaDescuento politica = formatoNuevo
                        ? cargarPoliticaDescuento(datos[3], datos[4], usuario)
                        : politicaFormatoAnterior(usaCodigoCompartido, comprador);

                Venta venta;

                if (datos[2].equals("CAFETERIA")) {
                    venta = new VentaCafeteria(fecha, comprador, politica);
                } else {
                    venta = new VentaTienda(fecha, comprador, politica);
                }

                String[] detallesGuardados = datos[formatoNuevo ? 6 : 5].split("\\|");

                for (String detalleGuardado : detallesGuardados) {

                    if (detalleGuardado.trim().isEmpty()) {
                        continue;
                    }

                    String[] datosDetalle = detalleGuardado.split(",", -1);

                    if (datosDetalle.length < 2) {
                        omitidas.registrar(archivoVentas, detalleGuardado, "faltan datos del producto vendido");
                        continue;
                    }

                    Producto producto = club.getTienda().buscarProducto(
                            datosDetalle[0]);

                    if (producto == null) {
                        omitidas.registrar(archivoVentas, detalleGuardado, "el producto vendido no existe");
                        continue;
                    }

                    DetalleVenta detalle = datosDetalle.length >= 3
                            ? new DetalleVenta(
                                    producto,
                                    Integer.parseInt(datosDetalle[1]),
                                    Double.parseDouble(datosDetalle[2]))
                            : new DetalleVenta(
                                    producto,
                                    Integer.parseInt(datosDetalle[1]));

                    venta.agregarDetalle(detalle);
                }

                if (venta.getDetalles().isEmpty()) {
                    omitidas.registrar(archivoVentas, linea, "la venta no tiene productos válidos");
                    continue;
                }

                if (venta instanceof VentaCafeteria) {
                    ((VentaCafeteria) venta).finalizarVenta(incluyePropina);
                } else {
                    ((VentaTienda) venta).finalizarVenta();
                }

                club.getTienda().registrarVenta(venta);
            }
        }
    }

    // Ventas guardadas con el formato del Proyecto 1: solo se sabía si se usó un código
    // compartido (sin el código) o si el comprador tenía descuento de empleado
    private PoliticaDescuento politicaFormatoAnterior(boolean usaCodigoCompartido,
            Comprador comprador) {

        if (usaCodigoCompartido) {
            return new DescuentoCodigoCompartido();
        }

        if (comprador instanceof Empleado && comprador.getPorcentajeDescuento() > 0) {
            return new DescuentoEmpleado((Empleado) comprador);
        }

        return new SinDescuento();
    }

    private PoliticaDescuento cargarPoliticaDescuento(
            String tipo, String dato, Usuario comprador) throws IOException {

        if (tipo.equals("CODIGO_COMPARTIDO")) {
            return dato.trim().isEmpty()
                    ? new DescuentoCodigoCompartido()
                    : new DescuentoCodigoCompartido(dato);
        }

        if (tipo.equals("EMPLEADO")) {
            if (!(comprador instanceof Empleado)) {
                throw new IOException("La venta con descuento de empleado no pertenece a un empleado");
            }

            return new DescuentoEmpleado((Empleado) comprador);
        }

        if (tipo.equals("BONO_TORNEO")) {
            if (!(comprador instanceof Socio)) {
                throw new IOException("La venta con bono no pertenece a un socio");
            }

            List<BonoDescuento> bonos = ((Socio) comprador).getBonos();
            int indice = Integer.parseInt(dato);

            if (indice < 0 || indice >= bonos.size()) {
                throw new IOException("No existe el bono utilizado por la venta");
            }

            return new DescuentoBonoTorneo(bonos.get(indice), true);
        }

        if (tipo.equals("PUNTOS")) {
            return new DescuentoPuntos(Double.parseDouble(dato));
        }

        return new SinDescuento();
    }

    // Sugerencias de productos

    private void guardarSugerencias(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoSugerencias)) {
            for (SugerenciaProducto sugerencia : club.getTienda().getSugerenciasProducto()) {
                String idAdministrador = sugerencia.getAdministrador() == null
                        ? ""
                        : sugerencia.getAdministrador().getId();
                String producto = sugerencia.getProductoCreado() == null
                        ? ""
                        : sugerencia.getProductoCreado().getNombre();

                escritor.write(sugerencia.getNombre() + ";"
                        + sugerencia.getDescripcion().replace(";", ",") + ";"
                        + sugerencia.getProponente().getId() + ";"
                        + sugerencia.getEstado() + ";"
                        + idAdministrador + ";"
                        + producto);
                escritor.newLine();
            }
        }
    }

    private void cargarSugerencias(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoSugerencias)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoSugerencias)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 6) {
                    omitidas.registrar(archivoSugerencias, linea, "faltan datos");
                    continue;
                }

                Usuario usuario = club.buscarUsuario(datos[2]);

                if (!(usuario instanceof Empleado)) {
                    omitidas.registrar(archivoSugerencias, linea, "el empleado no existe");
                    continue;
                }

                SugerenciaProducto sugerencia = new SugerenciaProducto(
                        datos[0], datos[1], (Empleado) usuario);
                club.getTienda().registrarSugerencia(sugerencia);
                EstadoSolicitud estado = EstadoSolicitud.valueOf(datos[3]);

                if (estado != EstadoSolicitud.PENDIENTE) {
                    Usuario usuarioAdministrador = club.buscarUsuario(datos[4]);

                    if (!(usuarioAdministrador instanceof Administrador)) {
                        omitidas.registrar(archivoSugerencias, linea, "el administrador no existe");
                        continue;
                    }

                    Administrador administrador = (Administrador) usuarioAdministrador;

                    if (estado == EstadoSolicitud.APROBADA) {
                        Producto producto = club.getTienda().buscarProducto(datos[5]);

                        if (producto != null) {
                            sugerencia.aprobar(administrador, producto);
                        }
                    } else {
                        sugerencia.rechazar(administrador);
                    }
                }
            }
        }
    }
}
