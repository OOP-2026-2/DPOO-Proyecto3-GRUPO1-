package interfaz.comun;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Date;

import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;

/*
 * Lectura y validación de lo que el usuario escribe en los formularios.
 * Cumple el papel que tenía InputHandler en la consola: si un dato es inválido lanza
 * IllegalArgumentException con un mensaje claro y la pantalla lo muestra en un cuadro de diálogo.
 * Los métodos que reciben texto no dependen de Swing, así que se prueban con JUnit.
 */
public final class Campos {
    // Los archivos de persistencia separan campos con ';' y listas con '|' o ','
    public static final String SEPARADORES = ";|";
    public static final String SEPARADORES_EN_NOMBRES = ";|,";

    private Campos() {
    }

    // ===================== Campos de Swing =====================

    public static JSpinner fecha(LocalDate inicial) {
        JSpinner campo = new JSpinner(new SpinnerDateModel(aDate(inicial, LocalTime.MIDNIGHT), null, null,
                Calendar.DAY_OF_MONTH));
        campo.setEditor(new JSpinner.DateEditor(campo, "yyyy-MM-dd"));
        return campo;
    }

    public static JSpinner hora(LocalTime inicial) {
        JSpinner campo = new JSpinner(new SpinnerDateModel(aDate(LocalDate.of(2000, 1, 1), inicial), null, null,
                Calendar.MINUTE));
        campo.setEditor(new JSpinner.DateEditor(campo, "HH:mm"));
        return campo;
    }

    public static JSpinner numero(int inicial, int minimo, int maximo) {
        return new JSpinner(new SpinnerNumberModel(inicial, minimo, maximo, 1));
    }

    public static LocalDate leerFecha(JSpinner campo) {
        return aLocalDateTime((Date) campo.getValue()).toLocalDate();
    }

    public static LocalTime leerHora(JSpinner campo) {
        return aLocalDateTime((Date) campo.getValue()).toLocalTime().withSecond(0).withNano(0);
    }

    public static int leerNumero(JSpinner campo) {
        return ((Number) campo.getValue()).intValue();
    }

    // Nombres, IDs, logins y demás datos que se guardan como un campo de un archivo
    public static String leerNombre(JTextField campo, String descripcion) {
        return texto(campo.getText(), descripcion);
    }

    private static Date aDate(LocalDate fecha, LocalTime hora) {
        return Date.from(LocalDateTime.of(fecha, hora).atZone(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDateTime aLocalDateTime(Date fecha) {
        return LocalDateTime.ofInstant(fecha.toInstant(), ZoneId.systemDefault());
    }

    // ===================== Validación de textos =====================

    public static String texto(String valor, String descripcion) {
        return sinSeparadores(obligatorio(valor, descripcion), descripcion, SEPARADORES_EN_NOMBRES);
    }

    // Descripciones y comentarios: admiten comas
    public static String textoLibre(String valor, String descripcion) {
        return sinSeparadores(obligatorio(valor, descripcion), descripcion, SEPARADORES);
    }

    // Igual que textoLibre, pero si está vacío devuelve null (comentarios opcionales)
    public static String textoOpcional(String valor, String descripcion) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }

        return textoLibre(valor, descripcion);
    }

    public static int entero(String valor, String descripcion) {
        try {
            return Integer.parseInt(obligatorio(valor, descripcion));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(descripcion + " debe ser un número entero.");
        }
    }

    public static int enteroNoNegativo(String valor, String descripcion) {
        int numero = entero(valor, descripcion);

        if (numero < 0) {
            throw new IllegalArgumentException(descripcion + " no puede ser negativo.");
        }

        return numero;
    }

    // Acepta coma o punto decimal (0,10 o 0.10)
    public static double decimal(String valor, String descripcion) {
        try {
            return Double.parseDouble(obligatorio(valor, descripcion).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(descripcion + " debe ser un número.");
        }
    }

    // Periodo de una mensualidad, por ejemplo 2026-11
    public static String periodo(String valor, String descripcion) {
        try {
            return YearMonth.parse(obligatorio(valor, descripcion)).toString();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(descripcion + ": escribe el periodo como AAAA-MM.");
        }
    }

    // Una opción de una lista desplegable que el usuario no escogió
    public static <T> T seleccion(T valor, String queSeleccionar) {
        if (valor == null) {
            throw new IllegalArgumentException("Selecciona " + queSeleccionar + ".");
        }

        return valor;
    }

    private static String obligatorio(String valor, String descripcion) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("Escribe " + minuscula(descripcion) + ".");
        }

        return valor.trim();
    }

    private static String sinSeparadores(String valor, String descripcion, String prohibidos) {
        for (char caracter : prohibidos.toCharArray()) {
            if (valor.indexOf(caracter) >= 0) {
                throw new IllegalArgumentException(descripcion + " no puede contener los caracteres "
                        + String.join(" ", prohibidos.split("")) + ".");
            }
        }

        return valor;
    }

    private static String minuscula(String texto) {
        return texto.isEmpty() ? texto : Character.toLowerCase(texto.charAt(0)) + texto.substring(1);
    }
}
