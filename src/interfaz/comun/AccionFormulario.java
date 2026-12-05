package interfaz.comun;

import utilidades.excepciones.InventarioInsuficienteException;
import utilidades.excepciones.ReservaNoDisponibleException;

// Lo que hace una pantalla con los datos de un formulario cuando el usuario presiona Aceptar
public interface AccionFormulario {
    void ejecutar() throws InventarioInsuficienteException, ReservaNoDisponibleException;
}
