package com.mercashop.model;

import java.util.HashMap;
import java.util.Map;

public class Estadisticas {
    private double ventasTotales;
    private int clientesAtendidos;
    private Map<String, Double> ventasPorCaja;
    private Map<String, Long> tiempoTotalPorCaja;
    private Map<String, Integer> clientesPorCaja;
    private Map<String, Integer> ventasPorProducto;
    private long tiempoTotalProcesamiento;

    public Estadisticas() {
        this.ventasTotales = 0.0;
        this.clientesAtendidos = 0;
        this.ventasPorCaja = new HashMap<>();
        this.tiempoTotalPorCaja = new HashMap<>();
        this.clientesPorCaja = new HashMap<>();
        this.ventasPorProducto = new HashMap<>();
        this.tiempoTotalProcesamiento = 0;
    }

    public synchronized void registrarVenta(Venta venta) {
        this.ventasTotales += venta.getTotalPagado();
        this.clientesAtendidos++;
        this.tiempoTotalProcesamiento += venta.getTiempoProcesamientoSegundos();

        // Stats por caja
        String caja = venta.getNombreCaja();
        ventasPorCaja.put(caja, ventasPorCaja.getOrDefault(caja, 0.0) + venta.getTotalPagado());
        tiempoTotalPorCaja.put(caja, tiempoTotalPorCaja.getOrDefault(caja, 0L) + venta.getTiempoProcesamientoSegundos());
        clientesPorCaja.put(caja, clientesPorCaja.getOrDefault(caja, 0) + 1);

        // Stats por producto
        for (Producto p : venta.getProductos()) {
            ventasPorProducto.put(p.getNombre(), ventasPorProducto.getOrDefault(p.getNombre(), 0) + 1);
        }
    }

    public synchronized double getVentasTotales() {
        return ventasTotales;
    }

    public synchronized int getClientesAtendidos() {
        return clientesAtendidos;
    }

    public synchronized String getCajaLiderVentas() {
        if (ventasPorCaja.isEmpty()) return "N/A";
        return ventasPorCaja.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " ($" + String.format("%.2f", e.getValue()) + ")")
                .orElse("N/A");
    }

    public synchronized String getCajaMasRapida() {
        if (clientesPorCaja.isEmpty()) return "N/A";
        String mejorCaja = "N/A";
        double mejorPromedio = Double.MAX_VALUE;

        for (String caja : clientesPorCaja.keySet()) {
            double promedio = (double) tiempoTotalPorCaja.get(caja) / clientesPorCaja.get(caja);
            if (promedio < mejorPromedio) {
                mejorPromedio = promedio;
                mejorCaja = caja + " (" + String.format("%.1f", promedio) + "s avg)";
            }
        }
        return mejorCaja;
    }

    public synchronized String getProductoMasVendido() {
        if (ventasPorProducto.isEmpty()) return "N/A";
        return ventasPorProducto.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " (" + e.getValue() + " ventas)")
                .orElse("N/A");
    }

    public synchronized double getTiempoPromedioCompra() {
        if (clientesAtendidos == 0) return 0.0;
        return (double) tiempoTotalProcesamiento / clientesAtendidos;
    }
}
