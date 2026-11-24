package co.sena.micuentaclara.modelo;

import java.time.LocalDate;

/**
 * Representa una transacción (ingreso o gasto) de Mi Cuenta Clara.
 * Corresponde a la clase Transaccion del diagrama de clases del proyecto.
 */
public class Transaccion {

    /** Valor permitido para el tipo cuando entra dinero. */
    public static final String TIPO_INGRESO = "INGRESO";

    /** Valor permitido para el tipo cuando sale dinero. */
    public static final String TIPO_GASTO = "GASTO";

    private int id;
    private String tipo;
    private String categoria;
    private String descripcion;
    private long monto;          // en pesos colombianos enteros
    private LocalDate fecha;

    /** Constructor para transacciones nuevas (todavía sin id asignado por la BD). */
    public Transaccion(String tipo, String categoria, String descripcion,
                       long monto, LocalDate fecha) {
        this(0, tipo, categoria, descripcion, monto, fecha);
    }

    /** Constructor completo, usado al leer una fila de la base de datos. */
    public Transaccion(int id, String tipo, String categoria, String descripcion,
                       long monto, LocalDate fecha) {
        this.id = id;
        this.tipo = tipo;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.monto = monto;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public long getMonto() {
        return monto;
    }

    public void setMonto(long monto) {
        this.monto = monto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    @Override
    public String toString() {
        return String.format("#%d | %s | %s | %s | $%,d | %s",
                id, fecha, tipo, categoria, monto,
                descripcion == null ? "" : descripcion);
    }
}
