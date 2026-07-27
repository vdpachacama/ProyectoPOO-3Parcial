package gestorfinanciero.model;

import java.io.Serializable;

public class CategoriaGasto implements Serializable {

    private static final long serialVersionUID = 1L;
    private static int contadorId = 1;

    private final int id;
    private String nombre;
    private TipoGasto tipo;

    public CategoriaGasto(String nombre, TipoGasto tipo) {
        this.id = contadorId++;
        this.nombre = nombre;
        this.tipo = tipo;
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

    public TipoGasto getTipo() {
        return tipo;
    }

    public void setTipo(TipoGasto tipo) {
        this.tipo = tipo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CategoriaGasto)) return false;
        return id == ((CategoriaGasto) o).id;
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
