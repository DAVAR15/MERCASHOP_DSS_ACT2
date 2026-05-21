package com.mercashop.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Venta {
    private String nombreCliente;
    private String nombreCaja;
    private List<Producto> productos;
    private double totalPagado;
    private long tiempoProcesamientoSegundos;
    private String fechaHora;

    public Venta(String nombreCliente, String nombreCaja, List<Producto> productos, double totalPagado, long tiempoProcesamientoSegundos) {
        this.nombreCliente = nombreCliente;
        this.nombreCaja = nombreCaja;
        this.productos = productos;
        this.totalPagado = totalPagado;
        this.tiempoProcesamientoSegundos = tiempoProcesamientoSegundos;
        this.fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public String getNombreCaja() {
        return nombreCaja;
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public double getTotalPagado() {
        return totalPagado;
    }

    public long getTiempoProcesamientoSegundos() {
        return tiempoProcesamientoSegundos;
    }

    public String getFechaHora() {
        return fechaHora;
    }
    
    public int getCantidadProductos() {
        return productos != null ? productos.size() : 0;
    }
}
