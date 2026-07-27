package gestorfinanciero;

// Integrantes: Victor Pachacama, Alex Cangui, Isaac Ramos

import gestorfinanciero.model.*;
import gestorfinanciero.service.GestorFinanciero;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static GestorFinanciero gestor;

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        gestor = new GestorFinanciero("data/transacciones.dat");
        mostrarBienvenida();

        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            int opcion = leerEntero("Selecciona una opción: ");
            switch (opcion) {
                case 1 -> registrarIngreso();
                case 2 -> registrarGasto();
                case 3 -> verTransacciones();
                case 4 -> verResumenPorCategoria();
                case 5 -> verBalance();
                case 6 -> verSugerencias();
                case 7 -> eliminarTransaccion();
                case 8 -> exportarReporte();
                case 9 -> gestionarCategorias();
                case 0 -> continuar = false;
                default -> System.out.println("Opción inválida, intenta de nuevo.");
            }
        }
        System.out.println("\nDatos guardados correctamente. ¡Hasta pronto! 💰");
    }

    private static void mostrarBienvenida() {
        System.out.println("==================================================");
        System.out.println("     GESTOR DE FINANZAS PERSONALES");
        System.out.println("  Registra, clasifica y analiza tus finanzas");
        System.out.println("==================================================");
    }

    private static void mostrarMenu() {
        System.out.println("\n--------------------- MENÚ ----------------------");
        System.out.println("1. Registrar ingreso");
        System.out.println("2. Registrar gasto");
        System.out.println("3. Ver todas las transacciones");
        System.out.println("4. Ver resumen por categoría (fijos/variables/suntuarios)");
        System.out.println("5. Ver balance general");
        System.out.println("6. Ver análisis y sugerencias de ahorro");
        System.out.println("7. Eliminar una transacción");
        System.out.println("8. Exportar reporte a archivo de texto");
        System.out.println("9. Gestionar categorías");
        System.out.println("0. Salir");
        System.out.println("--------------------------------------------------");
    }

    private static void registrarIngreso() {
        List<CategoriaIngreso> categorias = gestor.listarCategoriasIngreso();
        if (categorias.isEmpty()) {
            System.out.println("\nNo hay categorías de ingreso registradas. Crea una primero en el menú 9.");
            return;
        }
        System.out.println("\nCategorías de ingreso disponibles:");
        for (int i = 0; i < categorias.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, categorias.get(i).getNombre());
        }
        int idx = leerEntero("Elige una categoría: ") - 1;
        if (idx < 0 || idx >= categorias.size()) {
            System.out.println("Categoría inválida.");
            return;
        }
        double monto = leerDouble("Monto: $");
        System.out.print("Descripción: ");
        String descripcion = scanner.nextLine();
        LocalDate fecha = leerFecha();

        gestor.registrarIngreso(categorias.get(idx), monto, descripcion, fecha);
        System.out.println("✔ Ingreso registrado correctamente.");
    }

    private static void registrarGasto() {
        List<CategoriaGasto> categorias = gestor.listarCategoriasGasto();
        if (categorias.isEmpty()) {
            System.out.println("\nNo hay categorías de gasto registradas. Crea una primero en el menú 9.");
            return;
        }
        System.out.println("\nCategorías de gasto disponibles (clasificación automática):");
        for (int i = 0; i < categorias.size(); i++) {
            System.out.printf("%d. %-35s [%s]%n", i + 1, categorias.get(i).getNombre(), categorias.get(i).getTipo());
        }
        int idx = leerEntero("Elige una categoría: ") - 1;
        if (idx < 0 || idx >= categorias.size()) {
            System.out.println("Categoría inválida.");
            return;
        }
        double monto = leerDouble("Monto: $");
        System.out.print("Descripción: ");
        String descripcion = scanner.nextLine();
        LocalDate fecha = leerFecha();

        gestor.registrarGasto(categorias.get(idx), monto, descripcion, fecha);
        System.out.println("✔ Gasto registrado correctamente (clasificado automáticamente como "
                + categorias.get(idx).getTipo() + ").");
    }

    private static void verTransacciones() {
        List<Transaccion> lista = gestor.listarTodas();
        if (lista.isEmpty()) {
            System.out.println("\nNo hay transacciones registradas todavía.");
            return;
        }
        System.out.println("\n--- TODAS LAS TRANSACCIONES ---");
        for (Transaccion t : lista) {
            System.out.println(t);
        }
    }

    private static void verResumenPorCategoria() {
        System.out.println("\n--- RESUMEN DE GASTOS POR TIPO ---");
        System.out.printf("Fijos:      $%.2f%n", gestor.totalPorTipoGasto(TipoGasto.FIJO));
        System.out.printf("Variables:  $%.2f%n", gestor.totalPorTipoGasto(TipoGasto.VARIABLE));
        System.out.printf("Suntuarios: $%.2f%n", gestor.totalPorTipoGasto(TipoGasto.SUNTUARIO));

        System.out.println("\n--- Detalle por categoría de gasto ---");
        Map<String, Double> porCategoria = gestor.totalPorCategoriaGasto();
        if (porCategoria.isEmpty()) {
            System.out.println("(sin datos)");
        } else {
            porCategoria.forEach((cat, val) -> System.out.printf("%-45s $%.2f%n", cat, val));
        }

        System.out.println("\n--- Detalle por categoría de ingreso ---");
        Map<String, Double> porCategoriaIngreso = gestor.totalPorCategoriaIngreso();
        if (porCategoriaIngreso.isEmpty()) {
            System.out.println("(sin datos)");
        } else {
            porCategoriaIngreso.forEach((cat, val) -> System.out.printf("%-45s $%.2f%n", cat, val));
        }
    }

    private static void verBalance() {
        System.out.println("\n--- BALANCE GENERAL ---");
        System.out.printf("Total ingresos: $%.2f%n", gestor.totalIngresos());
        System.out.printf("Total gastos:   $%.2f%n", gestor.totalGastos());
        System.out.printf("Balance:        $%.2f%n", gestor.balance());
    }

    private static void verSugerencias() {
        System.out.println("\n--- ANÁLISIS Y SUGERENCIAS DE AHORRO ---");
        for (String s : gestor.generarSugerencias()) {
            System.out.println("• " + s);
        }
    }

    private static void eliminarTransaccion() {
        verTransacciones();
        int id = leerEntero("\nID de la transacción a eliminar (0 para cancelar): ");
        if (id == 0) return;
        boolean ok = gestor.eliminarTransaccion(id);
        System.out.println(ok ? "✔ Transacción eliminada." : "No se encontró una transacción con ese ID.");
    }

    private static void exportarReporte() {
        System.out.print("\nNombre del archivo de salida (ej. reporte.txt): ");
        String nombre = scanner.nextLine().trim();
        if (nombre.isEmpty()) nombre = "reporte.txt";
        boolean ok = gestor.exportarReporte(nombre);
        System.out.println(ok ? "✔ Reporte exportado a " + nombre : "Error al exportar el reporte.");
    }

    private static void gestionarCategorias() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--------------- GESTIONAR CATEGORÍAS ---------------");
            System.out.println("1. Ver categorías de ingreso");
            System.out.println("2. Crear categoría de ingreso");
            System.out.println("3. Eliminar categoría de ingreso");
            System.out.println("4. Ver categorías de gasto");
            System.out.println("5. Crear categoría de gasto");
            System.out.println("6. Eliminar categoría de gasto");
            System.out.println("0. Volver al menú principal");
            System.out.println("-----------------------------------------------------");
            int opcion = leerEntero("Selecciona una opción: ");
            switch (opcion) {
                case 1 -> verCategoriasIngreso();
                case 2 -> crearCategoriaIngreso();
                case 3 -> eliminarCategoriaIngreso();
                case 4 -> verCategoriasGasto();
                case 5 -> crearCategoriaGasto();
                case 6 -> eliminarCategoriaGasto();
                case 0 -> volver = true;
                default -> System.out.println("Opción inválida, intenta de nuevo.");
            }
        }
    }

    private static void verCategoriasIngreso() {
        List<CategoriaIngreso> categorias = gestor.listarCategoriasIngreso();
        if (categorias.isEmpty()) {
            System.out.println("\nNo hay categorías de ingreso registradas.");
            return;
        }
        System.out.println("\n--- CATEGORÍAS DE INGRESO ---");
        for (CategoriaIngreso c : categorias) {
            System.out.printf("#%-4d %s%n", c.getId(), c.getNombre());
        }
    }

    private static void crearCategoriaIngreso() {
        System.out.print("\nNombre de la nueva categoría de ingreso: ");
        String nombre = scanner.nextLine().trim();
        CategoriaIngreso creada = gestor.crearCategoriaIngreso(nombre);
        if (creada != null) {
            System.out.println("✔ Categoría creada: " + creada.getNombre());
        } else {
            System.out.println("No se pudo crear la categoría (nombre vacío o ya existente).");
        }
    }

    private static void eliminarCategoriaIngreso() {
        verCategoriasIngreso();
        int id = leerEntero("\nID de la categoría a eliminar (0 para cancelar): ");
        if (id == 0) return;
        boolean ok = gestor.eliminarCategoriaIngreso(id);
        System.out.println(ok ? "✔ Categoría eliminada." : "No se encontró una categoría con ese ID.");
    }

    private static void verCategoriasGasto() {
        List<CategoriaGasto> categorias = gestor.listarCategoriasGasto();
        if (categorias.isEmpty()) {
            System.out.println("\nNo hay categorías de gasto registradas.");
            return;
        }
        System.out.println("\n--- CATEGORÍAS DE GASTO ---");
        for (CategoriaGasto c : categorias) {
            System.out.printf("#%-4d %-35s [%s]%n", c.getId(), c.getNombre(), c.getTipo());
        }
    }

    private static void crearCategoriaGasto() {
        System.out.print("\nNombre de la nueva categoría de gasto: ");
        String nombre = scanner.nextLine().trim();

        TipoGasto[] tipos = TipoGasto.values();
        System.out.println("¿A qué tipo pertenece?");
        for (int i = 0; i < tipos.length; i++) {
            System.out.printf("%d. %s%n", i + 1, tipos[i]);
        }
        int idx = leerEntero("Elige un tipo: ") - 1;
        if (idx < 0 || idx >= tipos.length) {
            System.out.println("Tipo inválido.");
            return;
        }

        CategoriaGasto creada = gestor.crearCategoriaGasto(nombre, tipos[idx]);
        if (creada != null) {
            System.out.println("✔ Categoría creada: " + creada.getNombre() + " [" + creada.getTipo() + "]");
        } else {
            System.out.println("No se pudo crear la categoría (nombre vacío o ya existente).");
        }
    }

    private static void eliminarCategoriaGasto() {
        verCategoriasGasto();
        int id = leerEntero("\nID de la categoría a eliminar (0 para cancelar): ");
        if (id == 0) return;
        boolean ok = gestor.eliminarCategoriaGasto(id);
        System.out.println(ok ? "✔ Categoría eliminada." : "No se encontró una categoría con ese ID.");
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingresa un número válido.");
            }
        }
    }

    private static double leerDouble(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String linea = scanner.nextLine().trim().replace(",", ".");
            try {
                double valor = Double.parseDouble(linea);
                if (valor <= 0) {
                    System.out.println("El monto debe ser mayor a 0.");
                    continue;
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Por favor ingresa un monto válido.");
            }
        }
    }

    private static LocalDate leerFecha() {
        System.out.print("Fecha (dd/MM/yyyy) [Enter para usar hoy]: ");
        String linea = scanner.nextLine().trim();
        if (linea.isEmpty()) return LocalDate.now();
        try {
            return LocalDate.parse(linea, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            System.out.println("Formato inválido, se usará la fecha de hoy.");
            return LocalDate.now();
        }
    }
}
