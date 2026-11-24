package co.sena.micuentaclara.app;

import co.sena.micuentaclara.conexion.ConexionBD;
import co.sena.micuentaclara.dao.TransaccionDAO;
import co.sena.micuentaclara.modelo.Transaccion;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Prueba automática del CRUD. Usa una base de datos temporal para no tocar la real.
 * Ejecución: mvn compile exec:java -Dexec.mainClass=co.sena.micuentaclara.app.PruebaCrud
 */
public class PruebaCrud {

    private static int fallos = 0;

    public static void main(String[] args) throws Exception {
        // Base de datos temporal, se borra al terminar.
        File temporal = Files.createTempFile("micuentaclara-prueba", ".db").toFile();
        temporal.deleteOnExit();
        System.setProperty(ConexionBD.PROPIEDAD_RUTA, temporal.getAbsolutePath());

        TransaccionDAO dao = new TransaccionDAO();

        // 1. INSERTAR
        int idSueldo = dao.insertar(new Transaccion("INGRESO", "Salario", "Pago mensual",
                1_500_000, LocalDate.of(2026, 11, 1)));
        int idMercado = dao.insertar(new Transaccion("GASTO", "Alimentación", "Mercado",
                250_000, LocalDate.of(2026, 11, 3)));
        verificar("Insertar asigna ids distintos", idSueldo > 0 && idMercado > idSueldo);

        // 2. CONSULTAR
        List<Transaccion> todas = dao.consultarTodas();
        verificar("Consultar todas devuelve 2 filas", todas.size() == 2);
        Optional<Transaccion> mercado = dao.consultarPorId(idMercado);
        verificar("Consultar por id encuentra la transacción",
                mercado.isPresent() && mercado.get().getMonto() == 250_000);
        verificar("Consultar un id inexistente devuelve vacío", dao.consultarPorId(999).isEmpty());

        // 3. ACTUALIZAR
        Transaccion cambio = mercado.get();
        cambio.setMonto(300_000);
        cambio.setDescripcion("Mercado y aseo");
        verificar("Actualizar devuelve true", dao.actualizar(cambio));
        verificar("El cambio quedó guardado",
                dao.consultarPorId(idMercado).get().getMonto() == 300_000);
        cambio.setId(999);
        verificar("Actualizar un id inexistente devuelve false", !dao.actualizar(cambio));

        // 4. BALANCE
        verificar("Balance = 1.500.000 - 300.000", dao.calcularBalance() == 1_200_000);

        // 5. VALIDACIONES
        verificarError("Monto negativo es rechazado", () -> dao.insertar(
                new Transaccion("GASTO", "Transporte", "", -5, LocalDate.now())));
        verificarError("Tipo inválido es rechazado", () -> dao.insertar(
                new Transaccion("OTRO", "Transporte", "", 5000, LocalDate.now())));
        verificarError("Categoría vacía es rechazada", () -> dao.insertar(
                new Transaccion("GASTO", "  ", "", 5000, LocalDate.now())));

        // 6. ELIMINAR
        verificar("Eliminar devuelve true", dao.eliminar(idMercado));
        verificar("Ya no existe tras eliminar", dao.consultarPorId(idMercado).isEmpty());
        verificar("Eliminar un id inexistente devuelve false", !dao.eliminar(idMercado));

        System.out.println();
        System.out.println(fallos == 0 ? "TODAS LAS PRUEBAS PASARON" : fallos + " PRUEBA(S) FALLARON");
        System.exit(fallos == 0 ? 0 : 1);
    }

    private static void verificar(String descripcion, boolean condicion) {
        System.out.println((condicion ? "[OK]    " : "[FALLO] ") + descripcion);
        if (!condicion) {
            fallos++;
        }
    }

    /** Verifica que la acción lance IllegalArgumentException. */
    private static void verificarError(String descripcion, AccionConError accion) {
        try {
            accion.ejecutar();
            verificar(descripcion, false);
        } catch (IllegalArgumentException e) {
            verificar(descripcion, true);
        } catch (Exception e) {
            verificar(descripcion + " (error inesperado: " + e + ")", false);
        }
    }

    @FunctionalInterface
    private interface AccionConError {
        void ejecutar() throws Exception;
    }
}
