package interfaz.comun;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/*
 * Elemento de una lista desplegable (JComboBox): guarda el objeto del dominio y el texto que se ve.
 * Así la vista muestra "S-003 | Camila Ríos" pero el controlador recibe el Socio completo.
 */
public class Opcion<T> {
    private final T valor;
    private final String texto;

    public Opcion(T valor, String texto) {
        this.valor = valor;
        this.texto = texto;
    }

    public static <T> List<Opcion<T>> crear(List<? extends T> elementos, Function<T, String> descripcion) {
        List<Opcion<T>> opciones = new ArrayList<Opcion<T>>();

        for (T elemento : elementos) {
            opciones.add(new Opcion<T>(elemento, descripcion.apply(elemento)));
        }

        return opciones;
    }

    // Igual que crear, pero la primera opción representa "todos" (valor nulo), útil en filtros
    public static <T> List<Opcion<T>> conTodos(String textoTodos, List<? extends T> elementos,
            Function<T, String> descripcion) {

        List<Opcion<T>> opciones = new ArrayList<Opcion<T>>();
        opciones.add(new Opcion<T>(null, textoTodos));
        opciones.addAll(crear(elementos, descripcion));
        return opciones;
    }

    // El valor de la opción escogida en una lista desplegable (null si no hay ninguna)
    @SuppressWarnings("unchecked")
    public static <T> T valorDe(Object seleccionado) {
        return seleccionado == null ? null : ((Opcion<T>) seleccionado).getValor();
    }

    public T getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return texto;
    }
}
