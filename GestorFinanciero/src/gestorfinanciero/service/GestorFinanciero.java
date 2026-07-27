package gestorfinanciero.service;

import gestorfinanciero.model.*;
import gestorfinanciero.util.ArchivoManager;
import gestorfinanciero.util.Datos;

import java.time.LocalDate;
import java.util.*;

public class GestorFinanciero {

    private final Datos datos;
    private final ArchivoManager archivoManager;

    public GestorFinanciero(String rutaArchivo) {
        this.archivoManager = new ArchivoManager(rutaArchivo);
        Datos datosCargados = archivoManager.cargar();
        this.datos = (datosCargados != null) ? datosCargados : new Datos();

        int maxIdTransaccion = 0;
        for (Transaccion t : datos.getTransacciones()) {
            maxIdTransaccion = Math.max(maxIdTransaccion, t.getId());
        }
        Transaccion.ajustarContador(maxIdTransaccion);

        int maxIdCatIngreso = 0;
        for (CategoriaIngreso c : datos.getCategoriasIngreso()) {
            maxIdCatIngreso = Math.max(maxIdCatIngreso, c.getId());
        }
        CategoriaIngreso.ajustarContador(maxIdCatIngreso);

        int maxIdCatGasto = 0;
        for (CategoriaGasto c : datos.getCategoriasGasto()) {
            maxIdCatGasto = Math.max(maxIdCatGasto, c.getId());
        }
        CategoriaGasto.ajustarContador(maxIdCatGasto);

        if (!datos.isInicializado()) {
            inicializarCategoriasPorDefecto();
            datos.setInicializado(true);
            guardar();
        }
    }

    private void inicializarCategoriasPorDefecto() {
        datos.getCategoriasIngreso().addAll(List.of(
                new CategoriaIngreso("Salario / Sueldo"),
                new CategoriaIngreso("Negocio propio"),
                new CategoriaIngreso("Inversiones / Rentas"),
                new CategoriaIngreso("Trabajo independiente"),
                new CategoriaIngreso("Bono / Extra"),
                new CategoriaIngreso("Otros ingresos")
        ));

        datos.getCategoriasGasto().addAll(List.of(
                new CategoriaGasto("Alimentación", TipoGasto.FIJO),
                new CategoriaGasto("Servicios básicos (luz, agua, internet)", TipoGasto.FIJO),
                new CategoriaGasto("Vivienda / Arriendo", TipoGasto.FIJO),
                new CategoriaGasto("Transporte", TipoGasto.VARIABLE),
                new CategoriaGasto("Salud", TipoGasto.VARIABLE),
                new CategoriaGasto("Educación", TipoGasto.VARIABLE),
                new CategoriaGasto("Ropa y calzado", TipoGasto.VARIABLE),
                new CategoriaGasto("Entretenimiento", TipoGasto.SUNTUARIO),
                new CategoriaGasto("Lujos y caprichos", TipoGasto.SUNTUARIO),
                new CategoriaGasto("Viajes y vacaciones", TipoGasto.SUNTUARIO),
                new CategoriaGasto("Otros gastos", TipoGasto.VARIABLE)
        ));
    }

    public List<CategoriaIngreso> listarCategoriasIngreso() {
        return new ArrayList<>(datos.getCategoriasIngreso());
    }

    public List<CategoriaGasto> listarCategoriasGasto() {
        return new ArrayList<>(datos.getCategoriasGasto());
    }

    public CategoriaIngreso crearCategoriaIngreso(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return null;
        }
        String nombreLimpio = nombre.trim();
        boolean existe = datos.getCategoriasIngreso().stream()
                .anyMatch(c -> c.getNombre().equalsIgnoreCase(nombreLimpio));
        if (existe) {
            return null;
        }
        CategoriaIngreso nueva = new CategoriaIngreso(nombreLimpio);
        datos.getCategoriasIngreso().add(nueva);
        guardar();
        return nueva;
    }

    public boolean eliminarCategoriaIngreso(int id) {
        boolean eliminado = datos.getCategoriasIngreso().removeIf(c -> c.getId() == id);
        if (eliminado) {
            guardar();
        }
        return eliminado;
    }

    public CategoriaGasto crearCategoriaGasto(String nombre, TipoGasto tipo) {
        if (nombre == null || nombre.isBlank() || tipo == null) {
            return null;
        }
        String nombreLimpio = nombre.trim();
        boolean existe = datos.getCategoriasGasto().stream()
                .anyMatch(c -> c.getNombre().equalsIgnoreCase(nombreLimpio));
        if (existe) {
            return null;
        }
        CategoriaGasto nueva = new CategoriaGasto(nombreLimpio, tipo);
        datos.getCategoriasGasto().add(nueva);
        guardar();
        return nueva;
    }

    public boolean eliminarCategoriaGasto(int id) {
        boolean eliminado = datos.getCategoriasGasto().removeIf(c -> c.getId() == id);
        if (eliminado) {
            guardar();
        }
        return eliminado;
    }

    public Transaccion registrarIngreso(CategoriaIngreso categoria, double monto, String descripcion, LocalDate fecha) {
        Transaccion t = new Transaccion(TipoMovimiento.INGRESO, categoria.getNombre(), null, monto, descripcion, fecha);
        datos.getTransacciones().add(t);
        guardar();
        return t;
    }

    public Transaccion registrarGasto(CategoriaGasto categoria, double monto, String descripcion, LocalDate fecha) {
        Transaccion t = new Transaccion(TipoMovimiento.GASTO, categoria.getNombre(), categoria.getTipo(), monto, descripcion, fecha);
        datos.getTransacciones().add(t);
        guardar();
        return t;
    }

    public boolean eliminarTransaccion(int id) {
        boolean eliminado = datos.getTransacciones().removeIf(t -> t.getId() == id);
        if (eliminado) {
            guardar();
        }
        return eliminado;
    }

    public List<Transaccion> listarTodas() {
        List<Transaccion> copia = new ArrayList<>(datos.getTransacciones());
        copia.sort(Comparator.comparing(Transaccion::getFecha));
        return copia;
    }

    public double totalIngresos() {
        return datos.getTransacciones().stream()
                .filter(t -> t.getTipoMovimiento() == TipoMovimiento.INGRESO)
                .mapToDouble(Transaccion::getMonto)
                .sum();
    }

    public double totalGastos() {
        return datos.getTransacciones().stream()
                .filter(t -> t.getTipoMovimiento() == TipoMovimiento.GASTO)
                .mapToDouble(Transaccion::getMonto)
                .sum();
    }

    public double balance() {
        return totalIngresos() - totalGastos();
    }

    public double totalPorTipoGasto(TipoGasto tipo) {
        return datos.getTransacciones().stream()
                .filter(t -> t.getTipoMovimiento() == TipoMovimiento.GASTO && t.getTipoGasto() == tipo)
                .mapToDouble(Transaccion::getMonto)
                .sum();
    }

    public Map<String, Double> totalPorCategoriaGasto() {
        Map<String, Double> resultado = new LinkedHashMap<>();
        for (CategoriaGasto c : datos.getCategoriasGasto()) {
            double suma = datos.getTransacciones().stream()
                    .filter(t -> t.getTipoMovimiento() == TipoMovimiento.GASTO && t.getCategoria().equals(c.getNombre()))
                    .mapToDouble(Transaccion::getMonto)
                    .sum();
            if (suma > 0) {
                resultado.put(c.getNombre() + " [" + c.getTipo() + "]", suma);
            }
        }
        return resultado;
    }

    public Map<String, Double> totalPorCategoriaIngreso() {
        Map<String, Double> resultado = new LinkedHashMap<>();
        for (CategoriaIngreso c : datos.getCategoriasIngreso()) {
            double suma = datos.getTransacciones().stream()
                    .filter(t -> t.getTipoMovimiento() == TipoMovimiento.INGRESO && t.getCategoria().equals(c.getNombre()))
                    .mapToDouble(Transaccion::getMonto)
                    .sum();
            if (suma > 0) {
                resultado.put(c.getNombre(), suma);
            }
        }
        return resultado;
    }

    public List<String> generarSugerencias() {
        List<String> sugerencias = new ArrayList<>();
        double ingresos = totalIngresos();
        double gastos = totalGastos();

        if (ingresos == 0) {
            sugerencias.add("Aún no has registrado ingresos. Registra tus fuentes de ingreso para obtener un análisis completo.");
            return sugerencias;
        }

        double ahorro = ingresos - gastos;
        double porcentajeAhorro = (ahorro / ingresos) * 100;

        if (ahorro < 0) {
            sugerencias.add(String.format(
                    "⚠ Estás gastando más de lo que ganas (déficit de $%.2f). Revisa tus gastos suntuarios y variables cuanto antes.",
                    -ahorro));
        } else if (porcentajeAhorro < 10) {
            sugerencias.add(String.format(
                    "Tu ahorro actual es de %.1f%% de tus ingresos. Se recomienda ahorrar al menos 10-20%%.",
                    porcentajeAhorro));
        } else {
            sugerencias.add(String.format("¡Buen trabajo! Estás ahorrando %.1f%% de tus ingresos.", porcentajeAhorro));
        }

        if (gastos > 0) {
            double fijos = totalPorTipoGasto(TipoGasto.FIJO);
            double variables = totalPorTipoGasto(TipoGasto.VARIABLE);
            double suntuarios = totalPorTipoGasto(TipoGasto.SUNTUARIO);

            double pctFijo = (fijos / gastos) * 100;
            double pctVariable = (variables / gastos) * 100;
            double pctSuntuario = (suntuarios / gastos) * 100;

            if (pctSuntuario > 20) {
                sugerencias.add(String.format(
                        "Los gastos suntuarios representan %.1f%% de tus gastos totales. Reducirlos puede aumentar tu ahorro rápidamente.",
                        pctSuntuario));
            }
            if (pctFijo > 60) {
                sugerencias.add(String.format(
                        "Tus gastos fijos representan %.1f%% del total. Evalúa renegociar servicios, vivienda o alimentación.",
                        pctFijo));
            }
            sugerencias.add(String.format(
                    "Distribución actual → Fijos: %.1f%% | Variables: %.1f%% | Suntuarios: %.1f%%",
                    pctFijo, pctVariable, pctSuntuario));
        }
        return sugerencias;
    }

    public String generarReporteCompleto() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("   REPORTE FINANCIERO - ").append(LocalDate.now()).append("\n");
        sb.append("========================================\n\n");
        sb.append(String.format("Total Ingresos: $%.2f%n", totalIngresos()));
        sb.append(String.format("Total Gastos:   $%.2f%n", totalGastos()));
        sb.append(String.format("Balance:        $%.2f%n%n", balance()));

        sb.append("--- Gastos por tipo ---\n");
        sb.append(String.format("Fijos:      $%.2f%n", totalPorTipoGasto(TipoGasto.FIJO)));
        sb.append(String.format("Variables:  $%.2f%n", totalPorTipoGasto(TipoGasto.VARIABLE)));
        sb.append(String.format("Suntuarios: $%.2f%n%n", totalPorTipoGasto(TipoGasto.SUNTUARIO)));

        sb.append("--- Detalle por categoría de gasto ---\n");
        totalPorCategoriaGasto().forEach((cat, val) -> sb.append(String.format("%-45s $%.2f%n", cat, val)));

        sb.append("\n--- Detalle por categoría de ingreso ---\n");
        totalPorCategoriaIngreso().forEach((cat, val) -> sb.append(String.format("%-45s $%.2f%n", cat, val)));

        sb.append("\n--- Sugerencias de ahorro ---\n");
        for (String s : generarSugerencias()) {
            sb.append("• ").append(s).append("\n");
        }

        sb.append("\n--- Todas las transacciones ---\n");
        for (Transaccion t : listarTodas()) {
            sb.append(t).append("\n");
        }

        return sb.toString();
    }

    public boolean exportarReporte(String ruta) {
        return archivoManager.exportarReporteTexto(generarReporteCompleto(), ruta);
    }

    public void guardar() {
        archivoManager.guardar(datos);
    }
}
