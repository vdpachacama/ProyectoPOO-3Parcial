package gestorfinanciero.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Transaccion implements Serializable {

    private static final long serialVersionUID = 1L;
    private static int contadorId = 1;

    private final int id;
    private final TipoMovimiento tipoMovimiento;
    private final String categoria;
    private final TipoGasto tipoGasto;
    private final double monto;
    private final String descripcion;
    private final LocalDate fecha;

    public Transaccion(TipoMovimiento tipoMovimiento, String categoria, TipoGasto tipoGasto,
                        double monto, String descripcion, LocalDate fecha) {
        this.id = contadorId++;
        this.tipoMovimiento = tipoMovimiento;
        this.categoria = categoria;
        this.tipoGasto = tipoGasto;
        this.monto = monto;
        this.descripcion = (descripcion == null || descripcion.isBlank()) ? "(sin descripción)" : descripcion;
        this.fecha = fecha;
    }

    public static void ajustarContador(int ultimoId) {
        if (ultimoId >= contadorId) {
            contadorId = ultimoId + 1;
        }
    }

    public int getId() { return id; }
    public TipoMovimiento getTipoMovimiento() { return tipoMovimiento; }
    public String getCategoria() { return categoria; }
    public TipoGasto getTipoGasto() { return tipoGasto; }
    public double getMonto() { return monto; }
    public String getDescripcion() { return descripcion; }
    public LocalDate getFecha() { return fecha; }

    @Override
    public String toString() {
        String tipoStr = tipoMovimiento == TipoMovimiento.INGRESO ? "INGRESO" : "GASTO  ";
        String clasificacion = tipoGasto != null ? " [" + tipoGasto + "]" : "";
        return String.format("#%-4d %s | %-32s%-12s | $%10.2f | %s | %s",
                id, tipoStr, categoria, clasificacion, monto, fecha, descripcion);
    }
}
