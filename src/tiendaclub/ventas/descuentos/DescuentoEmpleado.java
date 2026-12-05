package tiendaclub.ventas.descuentos;

import usuarios.tipos.Empleado;

// Descuento que reciben los empleados en sus propias compras.
// El porcentaje lo define el empleado (getPorcentajeDescuento), así hay una sola fuente del dato.
public class DescuentoEmpleado
        implements PoliticaDescuento {

    private final Empleado empleado;

    public DescuentoEmpleado(Empleado empleado) {
        if (empleado == null) {
            throw new IllegalArgumentException(
                    "El descuento de empleado necesita al empleado que compra");
        }

        this.empleado = empleado;
    }

    @Override
    public double calcularDescuento(
            double subtotal) {

        return subtotal * empleado.getPorcentajeDescuento();
    }

    public Empleado getEmpleado() {
        return empleado;
    }
}
