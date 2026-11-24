package co.sena.micuentaclara.app;

import co.sena.micuentaclara.dao.TransaccionDAO;
import co.sena.micuentaclara.modelo.Transaccion;
import co.sena.micuentaclara.util.Validador;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Aplicación de consola del módulo de Transacciones de Mi Cuenta Clara.
 * Muestra un menú para probar las cuatro operaciones del CRUD.
 */
public class Main {

    private static final TransaccionDAO transaccionDAO = new TransaccionDAO();
    private static final Scanner teclado = new Scanner(System.in);

    public static void main(String[] args) {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerOpcion();
            try {
                ejecutarOpcion(opcion);
            } catch (IllegalArgumentException e) {
                // Error de validación: el usuario escribió un dato incorrecto.
                System.out.println("Dato no válido: " + e.getMessage());
            } catch (SQLException e) {
                // Error de base de datos.
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        } while (opcion != 0);
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("=== MI CUENTA CLARA - TRANSACCIONES ===");
        System.out.println("1. Registrar transacción");
        System.out.println("2. Listar transacciones");
        System.out.println("3. Buscar transacción por id");
        System.out.println("4. Actualizar transacción");
        System.out.println("5. Eliminar transacción");
        System.out.println("6. Ver balance");
        System.out.println("0. Salir");
        System.out.print("Elija una opción: ");
    }

    private static int leerOpcion() {
        try {
            return Integer.parseInt(teclado.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1; // opción inválida
        }
    }

    private static void ejecutarOpcion(int opcion) throws SQLException {
        switch (opcion) {
            case 1 -> registrarTransaccion();
            case 2 -> listarTransacciones();
            case 3 -> buscarTransaccion();
            case 4 -> actualizarTransaccion();
            case 5 -> eliminarTransaccion();
            case 6 -> verBalance();
            case 0 -> System.out.println("Hasta luego.");
            default -> System.out.println("Opción no válida.");
        }
    }

    private static void registrarTransaccion() throws SQLException {
        Transaccion nueva = pedirDatos(0);
        int id = transaccionDAO.insertar(nueva);
        System.out.println("Transacción registrada con id " + id + ".");
    }

    private static void listarTransacciones() throws SQLException {
        List<Transaccion> lista = transaccionDAO.consultarTodas();
        if (lista.isEmpty()) {
            System.out.println("Todavía no hay transacciones registradas.");
            return;
        }
        lista.forEach(System.out::println);
    }

    private static void buscarTransaccion() throws SQLException {
        int id = pedirId();
        Optional<Transaccion> encontrada = transaccionDAO.consultarPorId(id);
        System.out.println(encontrada.map(Transaccion::toString)
                .orElse("No existe una transacción con id " + id + "."));
    }

    private static void actualizarTransaccion() throws SQLException {
        int id = pedirId();
        if (transaccionDAO.consultarPorId(id).isEmpty()) {
            System.out.println("No existe una transacción con id " + id + ".");
            return;
        }
        System.out.println("Escriba los nuevos datos:");
        Transaccion modificada = pedirDatos(id);
        boolean actualizada = transaccionDAO.actualizar(modificada);
        System.out.println(actualizada ? "Transacción actualizada." : "No se pudo actualizar.");
    }

    private static void eliminarTransaccion() throws SQLException {
        int id = pedirId();
        boolean eliminada = transaccionDAO.eliminar(id);
        System.out.println(eliminada ? "Transacción eliminada."
                : "No existe una transacción con id " + id + ".");
    }

    private static void verBalance() throws SQLException {
        System.out.printf("Balance actual: $%,d%n", transaccionDAO.calcularBalance());
    }

    /** Pide por teclado los datos de una transacción. El id 0 significa "nueva". */
    private static Transaccion pedirDatos(int id) {
        System.out.print("Tipo (INGRESO / GASTO): ");
        String tipo = teclado.nextLine().trim().toUpperCase();

        System.out.print("Categoría (ej. Alimentación): ");
        String categoria = teclado.nextLine();

        System.out.print("Descripción (opcional): ");
        String descripcion = teclado.nextLine().trim();

        System.out.print("Monto en pesos: ");
        long monto = Validador.convertirMonto(teclado.nextLine());

        System.out.print("Fecha AAAA-MM-DD (Enter = hoy): ");
        String textoFecha = teclado.nextLine().trim();
        LocalDate fecha = textoFecha.isEmpty() ? LocalDate.now() : Validador.convertirFecha(textoFecha);

        return new Transaccion(id, tipo, categoria, descripcion, monto, fecha);
    }

    private static int pedirId() {
        System.out.print("Id de la transacción: ");
        try {
            return Integer.parseInt(teclado.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El id debe ser un número entero.");
        }
    }
}
