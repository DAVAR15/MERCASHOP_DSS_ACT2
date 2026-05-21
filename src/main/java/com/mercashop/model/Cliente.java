package com.mercashop.model;

import java.util.ArrayList;
import java.util.List;

public class Cliente {
    private String nombre;
    private List<Producto> listaProductos;

    public Cliente(String nombre) {
        this.nombre = nombre;
        this.listaProductos = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<Producto> getListaProductos() {
        return listaProductos;
    }

    public void setListaProductos(List<Producto> listaProductos) {
        this.listaProductos = listaProductos;
    }

    public void agregarProducto(Producto producto) {
        if (producto != null) {
            this.listaProductos.add(producto);
        }
    }

    public double calcularTotal() {
        double total = 0.0;
        for (Producto p : listaProductos) {
            total += p.getPrecio();
        }
        return total;
    }

    @Override
    public String toString() {
        return nombre + " (" + listaProductos.size() + " prod)";
    }
}
