package interfaz.comun;

// Formatos de presentación que comparten todas las pantallas
public final class Formato {
    private Formato() {
    }

    public static String dinero(double valor) {
        return String.format("$%,.2f", valor);
    }

    public static String puntos(double valor) {
        return String.format("%.2f", valor);
    }

    public static String porcentaje(double valor) {
        return String.format("%.1f%%", valor);
    }

    public static String siNo(boolean valor) {
        return valor ? "Sí" : "No";
    }
}
