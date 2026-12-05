package utilidades.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import clubdeportivo.ClubDeportivo;
import usuarios.Usuario;
import usuarios.tipos.Empleado;
import usuarios.tipos.EstudianteUniversidad;
import usuarios.tipos.ParticipanteExterno;
import usuarios.tipos.Socio;
import usuarios.tipos.empleados.Administrador;
import usuarios.tipos.empleados.Entrenador;
import usuarios.tipos.empleados.Fisioterapeuta;

// Lee y escribe en archivos de texto los usuarios del club: socios, empleados, estudiantes y participantes externos.
// PersistenciaClub decide en qué orden se cargan las sub-persistencias,
// porque algunos datos necesitan que otros ya estén cargados.
class PersistenciaUsuarios {
    private final LineasOmitidas omitidas;
    private final Path archivoSocios;
    private final Path archivoEmpleados;
    private final Path archivoEstudiantes;
    private final Path archivoParticipantesExternos;

    PersistenciaUsuarios(Path carpeta, LineasOmitidas omitidas) {
        this.omitidas = omitidas;
        archivoSocios = carpeta.resolve("socios.txt");
        archivoEmpleados = carpeta.resolve("empleados.txt");
        archivoEstudiantes = carpeta.resolve("estudiantes.txt");
        archivoParticipantesExternos = carpeta.resolve("participantes_externos.txt");
    }

    void guardar(ClubDeportivo club) throws IOException {
        guardarSocios(club);
        guardarEmpleados(club);
        guardarEstudiantes(club);
        guardarParticipantesExternos(club);
    }

    void cargar(ClubDeportivo club) throws IOException {
        cargarSocios(club);
        cargarEmpleados(club);
        cargarEstudiantes(club);
        cargarParticipantesExternos(club);
    }

    // Socios

    private void guardarSocios(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoSocios)) {
            for (Usuario usuario : club.getUsuarios()) {
                if (usuario instanceof Socio) {
                    Socio socio = (Socio) usuario;

                    escritor.write(socio.getId() + ";"
                            + socio.getNombre() + ";"
                            + socio.getFechaNacimiento() + ";"
                            + socio.getLogin() + ";"
                            + socio.getContrasena() + ";"
                            + socio.getPuntosFidelidad());

                    escritor.newLine();
                }
            }
        }
    }

    private void cargarSocios(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoSocios)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoSocios)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 6) {
                    omitidas.registrar(archivoSocios, linea, "faltan datos");
                    continue;
                }

                Socio socio = new Socio(
                        datos[0],
                        datos[1],
                        LocalDate.parse(datos[2]),
                        datos[3],
                        datos[4]);

                socio.agregarPuntos(Double.parseDouble(datos[5]));
                club.registrarUsuario(socio);
            }
        }
    }

    // Empleados

    private void guardarEmpleados(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoEmpleados)) {
            for (Usuario usuario : club.getUsuarios()) {
                String tipo;
                String codigoDescuento = "";

                if (usuario instanceof Administrador) {
                    tipo = "ADMINISTRADOR";
                } else if (usuario instanceof Entrenador) {
                    tipo = "ENTRENADOR";
                    codigoDescuento = ((Empleado) usuario).getCodigoDescuento();
                } else if (usuario instanceof Fisioterapeuta) {
                    tipo = "FISIOTERAPEUTA";
                    codigoDescuento = ((Empleado) usuario).getCodigoDescuento();
                } else {
                    continue;
                }

                escritor.write(tipo + ";"
                        + usuario.getId() + ";"
                        + usuario.getNombre() + ";"
                        + usuario.getFechaNacimiento() + ";"
                        + usuario.getLogin() + ";"
                        + usuario.getContrasena() + ";"
                        + codigoDescuento);
                escritor.newLine();
            }
        }
    }

    private void cargarEmpleados(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoEmpleados)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoEmpleados)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(";", -1);

                if (datos.length < 7 || club.buscarUsuario(datos[1]) != null) {
                    omitidas.registrar(archivoEmpleados, linea, "faltan datos o el usuario está repetido");
                    continue;
                }

                LocalDate fechaNacimiento = LocalDate.parse(datos[3]);
                Usuario empleado;

                if (datos[0].equals("ADMINISTRADOR")) {
                    empleado = new Administrador(datos[1], datos[2], fechaNacimiento,
                            datos[4], datos[5]);
                } else if (datos[0].equals("ENTRENADOR")) {
                    empleado = new Entrenador(datos[1], datos[2], fechaNacimiento,
                            datos[4], datos[5], datos[6]);
                } else if (datos[0].equals("FISIOTERAPEUTA")) {
                    empleado = new Fisioterapeuta(datos[1], datos[2], fechaNacimiento,
                            datos[4], datos[5], datos[6]);
                } else {
                    omitidas.registrar(archivoEmpleados, linea, "tipo de empleado desconocido");
                    continue;
                }

                club.registrarUsuario(empleado);
            }
        }
    }

    private void guardarEstudiantes(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(archivoEstudiantes)) {
            for (Usuario usuario : club.getUsuarios()) {
                if (usuario instanceof EstudianteUniversidad) {
                    EstudianteUniversidad estudiante = (EstudianteUniversidad) usuario;

                    escritor.write(estudiante.getId() + ";"
                            + estudiante.getNombre() + ";"
                            + estudiante.getFechaNacimiento() + ";"
                            + estudiante.getLogin() + ";"
                            + estudiante.getContrasena() + ";"
                            + estudiante.getUniversidad() + ";"
                            + estudiante.getCorreoInstitucional());

                    escritor.newLine();
                }
            }
        }
    }

    private void cargarEstudiantes(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoEstudiantes)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(archivoEstudiantes)) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linea.split(";", -1);

                if (partes.length != 7) {
                    omitidas.registrar(archivoEstudiantes, linea, "faltan datos");
                    continue;
                }

                if (club.buscarUsuario(partes[0]) != null) {
                    omitidas.registrar(archivoEstudiantes, linea, "el usuario está repetido");
                    continue;
                }

                EstudianteUniversidad estudiante = new EstudianteUniversidad(
                        partes[0],
                        partes[1],
                        LocalDate.parse(partes[2]),
                        partes[3],
                        partes[4],
                        partes[5],
                        partes[6]);

                club.registrarUsuario(estudiante);
            }
        }
    }

    private void guardarParticipantesExternos(ClubDeportivo club) throws IOException {
        try (BufferedWriter escritor = Files.newBufferedWriter(
                archivoParticipantesExternos)) {

            for (Usuario usuario : club.getUsuarios()) {
                if (usuario instanceof ParticipanteExterno) {
                    ParticipanteExterno participante = (ParticipanteExterno) usuario;

                    escritor.write(participante.getId() + ";"
                            + participante.getNombre() + ";"
                            + participante.getFechaNacimiento() + ";"
                            + participante.getLogin() + ";"
                            + participante.getContrasena() + ";"
                            + participante.getContacto());

                    escritor.newLine();
                }
            }
        }
    }

    private void cargarParticipantesExternos(ClubDeportivo club) throws IOException {
        if (!Files.exists(archivoParticipantesExternos)) {
            return;
        }

        try (BufferedReader lector = Files.newBufferedReader(
                archivoParticipantesExternos)) {

            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linea.split(";", -1);

                if (partes.length != 6) {
                    omitidas.registrar(archivoParticipantesExternos, linea, "faltan datos");
                    continue;
                }

                if (club.buscarUsuario(partes[0]) != null) {
                    omitidas.registrar(archivoParticipantesExternos, linea, "el usuario está repetido");
                    continue;
                }

                ParticipanteExterno participante = new ParticipanteExterno(
                        partes[0],
                        partes[1],
                        LocalDate.parse(partes[2]),
                        partes[3],
                        partes[4],
                        partes[5]);

                club.registrarUsuario(participante);
            }
        }
    }
}
