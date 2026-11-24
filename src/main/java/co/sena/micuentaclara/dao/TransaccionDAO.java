package co.sena.micuentaclara.dao;

import co.sena.micuentaclara.conexion.ConexionBD;
import co.sena.micuentaclara.modelo.Transaccion;
import co.sena.micuentaclara.util.Validador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO (Data Access Object) de transacciones.
 * Aquí está el CRUD completo contra la base de datos usando JDBC:
 *   C - insertar       R - consultar       U - actualizar       D - eliminar
 * Todas las consultas usan PreparedStatement para evitar inyección SQL.
 */
public class TransaccionDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO transacciones (tipo, categoria, descripcion, monto, fecha) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_CONSULTAR_TODAS =
            "SELECT id, tipo, categoria, descripcion, monto, fecha FROM transacciones "
            + "ORDER BY fecha DESC, id DESC";

    private static final String SQL_CONSULTAR_POR_ID =
            "SELECT id, tipo, categoria, descripcion, monto, fecha FROM transacciones "
            + "WHERE id = ?";

    private static final String SQL_ACTUALIZAR =
            "UPDATE transacciones SET tipo = ?, categoria = ?, descripcion = ?, "
            + "monto = ?, fecha = ? WHERE id = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM transacciones WHERE id = ?";

    private static final String SQL_SUMAR_POR_TIPO =
            "SELECT COALESCE(SUM(monto), 0) FROM transacciones WHERE tipo = ?";

    /**
     * INSERCIÓN: guarda una transacción nueva.
     *
     * @return el id que la base de datos le asignó
     */
    public int insertar(Transaccion transaccion) throws SQLException {
        Validador.validarTransaccion(transaccion);

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)) {

            asignarCampos(sentencia, transaccion);
            sentencia.executeUpdate();

            // SQLite entrega el id recién creado con last_insert_rowid()
            // (debe ejecutarse en la misma conexión del INSERT).
            try (Statement consultaId = conexion.createStatement();
                 ResultSet fila = consultaId.executeQuery("SELECT last_insert_rowid()")) {
                if (fila.next()) {
                    int idGenerado = fila.getInt(1);
                    transaccion.setId(idGenerado);
                    return idGenerado;
                }
            }
            throw new SQLException("No se pudo obtener el id de la transacción creada.");
        }
    }

    /** CONSULTA: devuelve todas las transacciones, de la más reciente a la más antigua. */
    public List<Transaccion> consultarTodas() throws SQLException {
        List<Transaccion> resultado = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_CONSULTAR_TODAS);
             ResultSet filas = sentencia.executeQuery()) {

            while (filas.next()) {
                resultado.add(convertirFila(filas));
            }
        }
        return resultado;
    }

    /** CONSULTA: busca una transacción por su id; vacío si no existe. */
    public Optional<Transaccion> consultarPorId(int id) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_CONSULTAR_POR_ID)) {

            sentencia.setInt(1, id);
            try (ResultSet fila = sentencia.executeQuery()) {
                if (fila.next()) {
                    return Optional.of(convertirFila(fila));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * ACTUALIZACIÓN: modifica una transacción existente (se identifica por su id).
     *
     * @return true si se actualizó, false si no existe ese id
     */
    public boolean actualizar(Transaccion transaccion) throws SQLException {
        Validador.validarTransaccion(transaccion);

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {

            asignarCampos(sentencia, transaccion);
            sentencia.setInt(6, transaccion.getId());
            return sentencia.executeUpdate() > 0;
        }
    }

    /**
     * ELIMINACIÓN: borra una transacción por su id.
     *
     * @return true si se eliminó, false si no existe ese id
     */
    public boolean eliminar(int id) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setInt(1, id);
            return sentencia.executeUpdate() > 0;
        }
    }

    /** Balance = total de ingresos menos total de gastos. */
    public long calcularBalance() throws SQLException {
        return sumarPorTipo(Transaccion.TIPO_INGRESO) - sumarPorTipo(Transaccion.TIPO_GASTO);
    }

    private long sumarPorTipo(String tipo) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_SUMAR_POR_TIPO)) {

            sentencia.setString(1, tipo);
            try (ResultSet fila = sentencia.executeQuery()) {
                return fila.next() ? fila.getLong(1) : 0L;
            }
        }
    }

    /** Pone en la sentencia los 5 campos comunes de insertar y actualizar (posiciones 1 a 5). */
    private void asignarCampos(PreparedStatement sentencia, Transaccion transaccion)
            throws SQLException {
        sentencia.setString(1, transaccion.getTipo());
        sentencia.setString(2, transaccion.getCategoria().trim());
        sentencia.setString(3, transaccion.getDescripcion());
        sentencia.setLong(4, transaccion.getMonto());
        sentencia.setString(5, transaccion.getFecha().toString());
    }

    /** Convierte la fila actual del ResultSet en un objeto Transaccion. */
    private Transaccion convertirFila(ResultSet fila) throws SQLException {
        return new Transaccion(
                fila.getInt("id"),
                fila.getString("tipo"),
                fila.getString("categoria"),
                fila.getString("descripcion"),
                fila.getLong("monto"),
                LocalDate.parse(fila.getString("fecha")));
    }
}
