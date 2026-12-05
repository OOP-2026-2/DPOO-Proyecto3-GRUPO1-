package utilidades.persistencia;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.FileVisitResult;
import java.nio.file.LinkOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import clubdeportivo.ClubDeportivo;

// Guarda y carga todo el club en una carpeta de archivos de texto.
// Cada tema tiene su propia sub-persistencia (usuarios, deportes, tienda...);
// esta clase solo crea la carpeta y decide en qué orden se cargan.
public class PersistenciaClub {
    private final Path carpeta;

    // Carpeta de donde se copian los datos la primera vez; null si no se usa
    private final Path carpetaEjemplo;

    private final PersistenciaUsuarios usuarios;
    private final PersistenciaTurnos turnos;
    private final PersistenciaDeportes deportes;
    private final PersistenciaCompetencias competencias;
    private final PersistenciaInstalaciones instalaciones;
    private final PersistenciaMensualidades mensualidades;
    private final PersistenciaEntrenamientos entrenamientos;
    private final PersistenciaTorneos torneos;
    private final PersistenciaTienda tienda;

    // Líneas que no se pudieron cargar en la última llamada a cargar()
    private final LineasOmitidas omitidas;

    // La aplicación guarda en "datos" y, si esa carpeta aún no tiene archivos,
    // empieza con una copia de "datos_ejemplo"
    public PersistenciaClub() {
        this(Paths.get("datos"), Paths.get("datos_ejemplo"));
    }

    public PersistenciaClub(Path carpeta) {
        this(carpeta, null);
    }

    public PersistenciaClub(Path carpeta, Path carpetaEjemplo) {
        if (carpeta == null) {
            throw new IllegalArgumentException(
                    "La carpeta de persistencia es obligatoria");
        }

        this.carpeta = carpeta;
        this.carpetaEjemplo = carpetaEjemplo;
        omitidas = new LineasOmitidas();
        usuarios = new PersistenciaUsuarios(carpeta, omitidas);
        turnos = new PersistenciaTurnos(carpeta, omitidas);
        deportes = new PersistenciaDeportes(carpeta, omitidas);
        competencias = new PersistenciaCompetencias(carpeta, omitidas);
        instalaciones = new PersistenciaInstalaciones(carpeta, omitidas);
        mensualidades = new PersistenciaMensualidades(carpeta, omitidas);
        entrenamientos = new PersistenciaEntrenamientos(carpeta, omitidas);
        torneos = new PersistenciaTorneos(carpeta, omitidas);
        tienda = new PersistenciaTienda(carpeta, omitidas);
    }

    // Guardado "todo o nada": los archivos se escriben primero en una carpeta temporal
    // (datos.tmp) y solo si todos se escribieron bien se cambia por la carpeta real.
    // Si algo falla a mitad, la carpeta de datos queda exactamente como estaba.
    public void guardar(ClubDeportivo club) throws IOException {
        if (club == null) {
            throw new IllegalArgumentException("El club es obligatorio");
        }

        recuperarRespaldo();
        Path temporal = carpetaHermana(".tmp");
        borrarCarpeta(temporal);
        Files.createDirectories(temporal);

        try {
            // Se copian primero los archivos actuales para no perder los que esta clase no escribe
            copiarArchivos(carpeta, temporal);
            escribirArchivos(club, temporal);
            reemplazarCarpeta(temporal);
        } catch (IOException | RuntimeException error) {
            try {
                borrarCarpeta(temporal);
            } catch (IOException | RuntimeException errorLimpieza) {
                error.addSuppressed(errorLimpieza);
            }
            throw error;
        }
    }

    // Escribe todos los archivos del club en la carpeta indicada.
    // Es de paquete para que las pruebas puedan simular un fallo a mitad del guardado.
    void escribirArchivos(ClubDeportivo club, Path destino) throws IOException {
        new PersistenciaClub(destino).escribirTemas(club);
    }

    // Cada archivo se escribe por separado, así que aquí el orden no importa
    private void escribirTemas(ClubDeportivo club) throws IOException {
        Files.createDirectories(carpeta);
        usuarios.guardar(club);
        turnos.guardar(club);
        deportes.guardar(club);
        competencias.guardar(club);
        instalaciones.guardar(club);
        mensualidades.guardar(club);
        entrenamientos.guardar(club);
        torneos.guardar(club);
        tienda.guardar(club);
    }

    // Al cargar el orden sí importa: cada línea de un archivo busca en el club
    // objetos que otro archivo ya debió crear (por ejemplo, una reserva busca su socio)
    public void cargar(ClubDeportivo club) throws IOException {
        if (club == null) {
            throw new IllegalArgumentException("El club es obligatorio");
        }

        // Antes que los datos de ejemplo: si un guardado se interrumpió, se recuperan los datos reales
        recuperarRespaldo();
        copiarDatosEjemploSiNoHayDatos();
        Files.createDirectories(carpeta);
        omitidas.limpiar();

        // Un dato inválido no debe cerrar el programa: se informa como error de lectura
        // conservando la causa original (guía 4.4, capturar y re-lanzar)
        try {
            // Primero las personas: casi todo lo demás hace referencia a un usuario
            usuarios.cargar(club);
            turnos.cargar(club);

            // Deportes y equipos antes que competencias, instalaciones y sesiones
            deportes.cargar(club);
            competencias.cargar(club);
            instalaciones.cargar(club);
            mensualidades.cargar(club);
            entrenamientos.cargar(club);

            // Los torneos entregan los bonos que después usan las ventas de la tienda
            torneos.cargar(club);
            tienda.cargar(club);

            // Los partidos solo se pueden reconstruir con equipos e inscripciones activas;
            // por eso las bajas y retiros se aplican al final
            competencias.cargarEstadosInscripcionesCompetencia(club);
            deportes.cargarEstadosEquipos(club);
        } catch (RuntimeException e) {
            throw new IOException(
                    "Los archivos de datos tienen información inválida: "
                            + e.getMessage(), e);
        }
    }

    // Avisos de las líneas que la última carga no pudo leer (vacía si todo se cargó).
    // Esas líneas se pierden al volver a guardar, así que la aplicación debe mostrarlas.
    public List<String> getLineasOmitidas() {
        return omitidas.getAvisos();
    }

    // Cambia la carpeta de datos por la temporal ya escrita. La carpeta vieja se renombra a
    // datos.bak mientras tanto, así siempre existe una versión completa de los datos.
    private void reemplazarCarpeta(Path temporal) throws IOException {
        Path respaldo = carpetaHermana(".bak");
        borrarCarpeta(respaldo);

        if (Files.exists(carpeta)) {
            Files.move(carpeta, respaldo);
        }

        try {
            Files.move(temporal, carpeta);
        } catch (IOException | RuntimeException error) {
            // Si restaurar falla, se conserva el respaldo para el siguiente arranque.
            try {
                recuperarRespaldo();
            } catch (IOException | RuntimeException errorRestauracion) {
                error.addSuppressed(errorRestauracion);
            }
            throw error;
        }

        borrarCarpeta(respaldo);
    }

    // Si el programa se cerró justo entre los dos cambios de nombre, la carpeta de datos
    // no existe pero el respaldo sí: se restaura
    private void recuperarRespaldo() throws IOException {
        Path respaldo = carpetaHermana(".bak");

        if (!Files.exists(carpeta) && Files.isDirectory(respaldo)) {
            Files.move(respaldo, carpeta);
        }
    }

    // Carpeta al lado de la de datos, por ejemplo "datos.tmp"
    private Path carpetaHermana(String sufijo) {
        Path absoluta = carpeta.toAbsolutePath().normalize();
        return absoluta.resolveSibling(absoluta.getFileName() + sufijo);
    }

    private static void copiarArchivos(Path origen, Path destino) throws IOException {
        if (!Files.exists(origen, LinkOption.NOFOLLOW_LINKS)) {
            return;
        }

        if (!Files.isDirectory(origen, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("La ruta de datos debe ser una carpeta: " + origen);
        }

        Files.walkFileTree(origen, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path directorio, BasicFileAttributes atributos)
                    throws IOException {
                Files.createDirectories(destino.resolve(origen.relativize(directorio)));
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path archivo, BasicFileAttributes atributos)
                    throws IOException {
                if (atributos.isSymbolicLink()) {
                    throw new IOException("La carpeta de datos contiene un enlace simbólico: " + archivo);
                }
                Files.copy(archivo, destino.resolve(origen.relativize(archivo)), LinkOption.NOFOLLOW_LINKS);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static void borrarCarpeta(Path carpeta) throws IOException {
        if (!Files.exists(carpeta)) {
            return;
        }

        try (Stream<Path> rutas = Files.walk(carpeta)) {
            List<Path> ordenadas = rutas.sorted(Comparator.reverseOrder()).collect(Collectors.toList());

            for (Path ruta : ordenadas) {
                Files.deleteIfExists(ruta);
            }
        }
    }

    // La primera vez que se usa la aplicación la carpeta de datos no existe (o está vacía):
    // se copian los archivos de ejemplo para que el club empiece con información.
    // Si la carpeta ya tiene archivos no se toca nada, para no borrar lo que se haya guardado.
    private void copiarDatosEjemploSiNoHayDatos() throws IOException {
        if (carpetaEjemplo == null || !Files.isDirectory(carpetaEjemplo)) {
            return;
        }

        if (Files.isDirectory(carpeta)) {
            try (DirectoryStream<Path> archivos = Files.newDirectoryStream(carpeta)) {
                if (archivos.iterator().hasNext()) {
                    return;
                }
            }
        }

        Files.createDirectories(carpeta);

        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(carpetaEjemplo, "*.txt")) {
            for (Path archivo : archivos) {
                Files.copy(archivo, carpeta.resolve(archivo.getFileName()));
            }
        }
    }
}
