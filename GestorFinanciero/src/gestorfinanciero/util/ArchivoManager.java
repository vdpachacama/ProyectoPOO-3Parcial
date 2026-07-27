package gestorfinanciero.util;

import java.io.*;

public class ArchivoManager {

    private final String rutaArchivo;

    public ArchivoManager(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public Datos cargar() {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            Object obj = ois.readObject();
            if (obj instanceof Datos) {
                return (Datos) obj;
            }
            return null;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Aviso: no se pudo leer el archivo de datos (" + e.getMessage()
                    + "). Se iniciará con datos vacíos.");
            return null;
        }
    }

    public boolean guardar(Datos datos) {
        File archivo = new File(rutaArchivo);
        File carpetaPadre = archivo.getParentFile();
        if (carpetaPadre != null && !carpetaPadre.exists()) {
            carpetaPadre.mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivo))) {
            oos.writeObject(datos);
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar los datos: " + e.getMessage());
            return false;
        }
    }

    public boolean exportarReporteTexto(String contenido, String rutaSalida) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(rutaSalida))) {
            pw.print(contenido);
            return true;
        } catch (IOException e) {
            System.out.println("Error al exportar el reporte: " + e.getMessage());
            return false;
        }
    }
}
