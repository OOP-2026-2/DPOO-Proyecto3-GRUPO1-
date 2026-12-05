package interfaz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import clubdeportivo.ClubDeportivo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import usuarios.Usuario;
import usuarios.tipos.ParticipanteExterno;
import usuarios.tipos.Socio;
import usuarios.tipos.empleados.Administrador;
import usuarios.tipos.empleados.Entrenador;
import usuarios.tipos.empleados.Fisioterapeuta;
import utilidades.persistencia.PersistenciaClub;

class ControladorAplicacionTest {
    @TempDir
    Path carpetaTemporal;

    private ControladorAplicacion controlador;

    @BeforeEach
    void prepararDatos() throws IOException {
        PersistenciaClub persistencia = new PersistenciaClub(carpetaTemporal);
        ClubDeportivo club = new ClubDeportivo();
        LocalDate nacimiento = LocalDate.of(1990, 1, 1);
        club.registrarUsuario(new Administrador("A01", "Ana", nacimiento, "ana", "prueba123"));
        club.registrarUsuario(new Entrenador("E01", "Luis", nacimiento, "luis", "prueba123", "ENT01"));
        club.registrarUsuario(new Fisioterapeuta("F01", "Diana", nacimiento, "diana", "prueba123", "FIS01"));
        club.registrarUsuario(new Socio("S01", "Sara", nacimiento, "sara", "prueba123"));
        club.registrarUsuario(new ParticipanteExterno("P01", "Pablo", nacimiento, "pablo", "prueba123",
                "pablo@example.com"));
        persistencia.guardar(club);
        controlador = new ControladorAplicacion(persistencia);
    }

    @ParameterizedTest
    @CsvSource({"ana,Ana,Administrador", "luis,Luis,Entrenador", "diana,Diana,Empleado", "sara,Sara,Socio", "pablo,Pablo,Participante"})
    void autenticaDesdeLosDatosGuardados(String login, String nombre, String rol) throws IOException {
        controlador.cargarDatos();
        Usuario usuario = controlador.iniciarSesion(login, "prueba123");
        assertEquals(nombre, usuario.getNombre());
        assertEquals(rol, controlador.nombreRol(usuario));
    }

    @Test
    void rechazaCredencialesIncorrectas() throws IOException {
        controlador.cargarDatos();
        assertNull(controlador.iniciarSesion("ana", "incorrecta"));
        assertNull(controlador.iniciarSesion("inexistente", "prueba123"));
    }

    @Test
    void noPermiteIngresoSiLaCargaFalla() throws IOException {
        Path archivoInvalido = Files.write(carpetaTemporal.resolve("archivo"), new byte[] {1});
        ControladorAplicacion sinDatos =
                new ControladorAplicacion(new PersistenciaClub(archivoInvalido));
        assertThrows(IOException.class, sinDatos::cargarDatos);
        assertThrows(IllegalStateException.class, () -> sinDatos.iniciarSesion("ana", "prueba123"));
    }
}
