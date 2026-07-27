package gestorfinanciero.util;

import gestorfinanciero.model.CategoriaGasto;
import gestorfinanciero.model.CategoriaIngreso;
import gestorfinanciero.model.Transaccion;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Datos implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<Transaccion> transacciones = new ArrayList<>();
    private List<CategoriaIngreso> categoriasIngreso = new ArrayList<>();
    private List<CategoriaGasto> categoriasGasto = new ArrayList<>();

    private boolean inicializado = false;

    public List<Transaccion> getTransacciones() {
        return transacciones;
    }

    public void setTransacciones(List<Transaccion> transacciones) {
        this.transacciones = transacciones;
    }

    public List<CategoriaIngreso> getCategoriasIngreso() {
        return categoriasIngreso;
    }

    public void setCategoriasIngreso(List<CategoriaIngreso> categoriasIngreso) {
        this.categoriasIngreso = categoriasIngreso;
    }

    public List<CategoriaGasto> getCategoriasGasto() {
        return categoriasGasto;
    }

    public void setCategoriasGasto(List<CategoriaGasto> categoriasGasto) {
        this.categoriasGasto = categoriasGasto;
    }

    public boolean isInicializado() {
        return inicializado;
    }

    public void setInicializado(boolean inicializado) {
        this.inicializado = inicializado;
    }
}
