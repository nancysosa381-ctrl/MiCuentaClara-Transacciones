package co.sena.micuentaclara.conexion;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Se encarga de la conexión a la base de datos usando JDBC.
 * La base es un archivo SQLite; por defecto "data/micuentaclara.db".
 * La ruta se puede cambiar con la propiedad del sistema -Dmicuentaclara.db=ruta
 */
public final class ConexionBD {

    /** Nombre de la propiedad del sistema que permite cambiar la ruta de la BD. */
    public static final String PROPIEDAD_RUTA = "micuentaclara.db";

    private static final String RUTA_POR_DEFECTO = "data/micuentaclara.db";

    private static final String SQL_CREAR_TABLA =
            "CREATE TABLE IF NOT EXISTS transacciones ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
            + "tipo TEXT NOT NULL CHECK (tipo IN ('INGRESO', 'GASTO')), "
            + "categoria TEXT NOT NULL, "
            + "descripcion TEXT, "
            + "monto INTEGER NOT NULL CHECK (monto > 0), "
            + "fecha TEXT NOT NULL)";

    // Clase de utilidad: no se debe instanciar.
    private ConexionBD() {
    }

    /**
     * Abre una conexión JDBC nueva y se asegura de que la tabla exista.
     * Quien llama debe cerrarla (se recomienda try-with-resources).
     */
    public static Connection obtenerConexion() throws SQLException {
        String ruta = System.getProperty(PROPIEDAD_RUTA, RUTA_POR_DEFECTO);
        crearCarpetaSiNoExiste(ruta);

        Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + ruta);
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute(SQL_CREAR_TABLA);
        }
        return conexion;
    }

    /** Crea la carpeta que contiene el archivo de la BD si todavía no existe. */
    private static void crearCarpetaSiNoExiste(String ruta) {
        File carpeta = new File(ruta).getAbsoluteFile().getParentFile();
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }
    }
}
