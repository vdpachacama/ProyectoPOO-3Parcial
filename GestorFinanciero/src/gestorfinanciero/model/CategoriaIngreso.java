package gestorfinanciero.model;

import java.io.Serializable;

public class CategoriaIngreso implements Serializable {

    private static final long serialVersionUID = 1L;
    private static int contadorId = 1;

    private final int id;
    private String nombre;

    public CategoriaIngreso(String nombre) {
        this.id = contadorId++;
        this.nombre = nombre;
    }

    public static void ajustarContador(int ultimoId) {
        if (ultimoId >= contadorId) {
            contadorId = ultimoId + 1;
        }
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CategoriaIngreso)) return false;
        return id == ((CategoriaIngreso) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
