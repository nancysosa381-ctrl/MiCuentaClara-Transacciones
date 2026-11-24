package co.sena.micuentaclara.util;

import co.sena.micuentaclara.modelo.Transaccion;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Validaciones de los datos de una transacción.
 * Si un dato no es válido lanza IllegalArgumentException con un mensaje claro.
 */
public final class Validador {

    private static final int LONGITUD_MAXIMA_CATEGORIA = 50;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 100;

    private Validador() {
    }

    /** Valida todos los campos de una transacción antes de guardarla. */
    public static void validarTransaccion(Transaccion transaccion) {
        if (transaccion == null) {
            throw new IllegalArgumentException("La transacción no puede ser nula.");
        }
        validarTipo(transaccion.getTipo());
        validarCategoria(transaccion.getCategoria());
        validarDescripcion(transaccion.getDescripcion());
        validarMonto(transaccion.getMonto());
        if (transaccion.getFecha() == null) {
            throw new IllegalArgumentException("La fecha es obligatoria.");
        }
    }

    public static void validarTipo(String tipo) {
        if (!Transaccion.TIPO_INGRESO.equals(tipo) && !Transaccion.TIPO_GASTO.equals(tipo)) {
            throw new IllegalArgumentException("El tipo debe ser INGRESO o GASTO.");
        }
    }

    public static void validarCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría es obligatoria.");
        }
        if (categoria.length() > LONGITUD_MAXIMA_CATEGORIA) {
            throw new IllegalArgumentException("La categoría no puede superar "
                    + LONGITUD_MAXIMA_CATEGORIA + " caracteres.");
        }
    }

    public static void validarDescripcion(String descripcion) {
        if (descripcion != null && descripcion.length() > LONGITUD_MAXIMA_DESCRIPCION) {
            throw new IllegalArgumentException("La descripción no puede superar "
                    + LONGITUD_MAXIMA_DESCRIPCION + " caracteres.");
        }
    }

    public static void validarMonto(long monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
    }

    /** Convierte un texto AAAA-MM-DD en fecha; si el formato es incorrecto lanza error. */
    public static LocalDate convertirFecha(String texto) {
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("La fecha debe tener el formato AAAA-MM-DD.");
        }
    }

    /** Convierte un texto en monto entero; si no es un número lanza error. */
    public static long convertirMonto(String texto) {
        try {
            return Long.parseLong(texto.trim().replace(".", "").replace(",", ""));
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("El monto debe ser un número entero.");
        }
    }
}
