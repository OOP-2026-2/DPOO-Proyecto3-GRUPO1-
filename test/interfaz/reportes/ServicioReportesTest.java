package interfaz.reportes;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import clubdeportivo.ClubDeportivo;
import clubdeportivo.deportes.Equipo;
import clubdeportivo.deportes.Modalidad;
import clubdeportivo.entrenamientos.EstadoAsistencia;
import clubdeportivo.entrenamientos.SesionEntrenamiento;
import clubdeportivo.instalaciones.Instalacion;
import clubdeportivo.instalaciones.Reserva;
import usuarios.tipos.Socio;
import utilidades.persistencia.PersistenciaClub;

class ServicioReportesTest {
    private ClubDeportivo club;
    private ServicioReportes reportes;

    @BeforeEach
    void preparar() throws Exception {
        club = new ClubDeportivo();
        new PersistenciaClub(Paths.get("test", "datos_prueba")).cargar(club);
        reportes = new ServicioReportes(club);
    }

    @Test
    void elPastelSoloCuentaPartidosFinalizadosDentroDelRango() {
        Equipo equipo = club.getEquipos().stream().filter(e -> e.getNombre().equals("Séneca FC")).findFirst().get();
        LocalDate fecha = LocalDate.of(2026, 11, 9);
        assertEquals(Arrays.asList(1.0, 0.0, 0.0),
                reportes.resumirResultados(equipo, null, fecha, fecha.plusWeeks(3)).getValores());
        assertTrue(reportes.resumirResultados(equipo, null, fecha.plusDays(1), fecha.plusWeeks(3))
                .getValores().isEmpty());
    }

    @Test
    void losIngresosSeparanRubrosYExcluyenImpuestosYPropinas() {
        LocalDate fecha = LocalDate.of(2026, 11, 5);
        assertEquals(Arrays.asList(45000.0, 10000.0, 0.0), reportes.resumirIngresos(fecha).getValores());
        assertTrue(reportes.resumirIngresos(LocalDate.of(2080, 1, 1)).getValores().isEmpty());
        assertTrue(reportes.resumirIngresos(LocalDate.of(2026, 10, 13)).getValores().get(2) > 0.0);
    }

    @Test
    void laSemanaSinAsistenciaRegistradaNoSeConfundeConCeroAsistentes() {
        SesionEntrenamiento sesion = club.getSesionesEntrenamiento().get(0);
        assertTrue(reportes.resumirAsistencia(sesion.getEquipo(), sesion.getFecha(), 2).getValores().isEmpty());
        Socio socio = sesion.getSociosHabilitados().get(0);
        club.registrarAsistenciaSesion(sesion.getEntrenador(), sesion, socio, EstadoAsistencia.AUSENTE, null, null);
        assertEquals(Arrays.asList(0.0, null),
                reportes.resumirAsistencia(sesion.getEquipo(), sesion.getFecha(), 2).getValores());
    }

    @Test
    void laOcupacionDivideLosMinutosEntreHorasSinDuplicarlos() {
        Instalacion instalacion = club.getInstalaciones().get(0);
        Socio socio = (Socio) club.autenticar("ana", "ana123");
        LocalDate fecha = LocalDate.of(2080, 1, 1);
        Reserva reserva = new Reserva(socio, instalacion, fecha, LocalTime.of(10, 45), 45, 2, Modalidad.SENCILLOS);
        club.cargarReserva(reserva);
        DatosGrafica datos = reportes.resumirReservas(instalacion, fecha, fecha);
        assertEquals(15.0, datos.getValores().get(10));
        assertEquals(30.0, datos.getValores().get(11));
        assertEquals(45.0, datos.getValores().stream().mapToDouble(Double::doubleValue).sum());
        assertTrue(reportes.resumirReservas(instalacion, fecha.plusDays(1), fecha.plusDays(1)).getValores().isEmpty());
    }

    @Test
    void lasCuatroGraficasSeDibujanConSusDatosSinAbrirUnaVentana() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            PanelGrafica grafica = new PanelGrafica();
            grafica.setSize(640, 350);
            DatosGrafica datos = new DatosGrafica("Prueba", Arrays.asList("A", "B"), Arrays.asList(1.0, 3.0));
            for (TipoGrafica tipo : TipoGrafica.values()) {
                java.awt.image.BufferedImage imagen = new java.awt.image.BufferedImage(640, 350,
                        java.awt.image.BufferedImage.TYPE_INT_RGB);
                java.awt.Graphics2D graficos = imagen.createGraphics();
                try {
                    grafica.mostrar(datos, tipo);
                    grafica.paint(graficos);
                } finally {
                    graficos.dispose();
                }
                assertTrue(contieneColorDeDatos(imagen), tipo.toString());
            }
        });
    }

    private boolean contieneColorDeDatos(java.awt.image.BufferedImage imagen) {
        int azul = new java.awt.Color(25, 105, 160).getRGB();
        for (int y = 40; y < 245; y++) {
            for (int x = 12; x < 615; x++) {
                if (imagen.getRGB(x, y) == azul) {
                    return true;
                }
            }
        }
        return false;
    }
}
