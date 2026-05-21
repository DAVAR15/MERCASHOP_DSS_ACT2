package com.mercashop.model;

import java.util.List;
import java.util.function.Consumer;

import com.mercashop.repository.JsonRepository;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Cajera implements Runnable {
    public enum Estado {
        DISPONIBLE, PROCESANDO, FINALIZADO
    }

    private String nombreCaja;
    private Cliente clienteActual;
    private Estado estado;
    
    // Propiedades para la UI
    private StringProperty mensajeProperty = new SimpleStringProperty("");
    private StringProperty progresoProperty = new SimpleStringProperty("");
    private StringProperty estadoProperty = new SimpleStringProperty("DISPONIBLE");

    private Consumer<Void> onFinalizado;

    // Compartido
    private static double ventasTotales = 0.0;
    private static final Object lock = new Object();
    private static Estadisticas estadisticasGlobales;
    private static List<Venta> historialVentas;
    private static JsonRepository repoGlobal;

    public static void inicializarGlobales(Estadisticas stats, List<Venta> historial, JsonRepository repo) {
        estadisticasGlobales = stats;
        historialVentas = historial;
        repoGlobal = repo;
    }

    public Cajera(String nombreCaja) {
        this.nombreCaja = nombreCaja;
        this.estado = Estado.DISPONIBLE;
    }

    public void setCliente(Cliente cliente) {
        this.clienteActual = cliente;
    }
    
    public Cliente getCliente() {
        return this.clienteActual;
    }

    public void setOnFinalizado(Consumer<Void> onFinalizado) {
        this.onFinalizado = onFinalizado;
    }

    public StringProperty getMensajeProperty() { return mensajeProperty; }
    public StringProperty getProgresoProperty() { return progresoProperty; }
    public StringProperty getEstadoProperty() { return estadoProperty; }

    public Estado getEstado() {
        return estado;
    }

    private void actualizarEstado(Estado nuevoEstado) {
        this.estado = nuevoEstado;
        Platform.runLater(() -> estadoProperty.set(nuevoEstado.name()));
    }

    @Override
    public void run() {
        if (clienteActual == null || clienteActual.getListaProductos().isEmpty()) {
            return;
        }

        actualizarEstado(Estado.PROCESANDO);
        enviarMensaje("Atendiendo a: " + clienteActual.getNombre());
        
        long tiempoInicial = System.currentTimeMillis();
        double totalCompra = 0.0;
        int totalProductos = clienteActual.getListaProductos().size();
        int procesados = 0;

        for (Producto producto : clienteActual.getListaProductos()) {
            procesados++;
            String progreso = procesados + "/" + totalProductos;
            Platform.runLater(() -> progresoProperty.set(progreso));
            
            enviarMensaje("Procesando: " + producto.getNombre() + " ($" + producto.getPrecio() + ")");
            totalCompra += producto.getPrecio();
            
            try {
                Thread.sleep(producto.getTiempoProcesamiento());
            } catch (InterruptedException e) {
                enviarMensaje("Interrumpido.");
                actualizarEstado(Estado.DISPONIBLE);
                Thread.currentThread().interrupt();
                return;
            }
        }

        long tiempoFinal = System.currentTimeMillis();
        long tiempoTotal = (tiempoFinal - tiempoInicial) / 1000;

        enviarMensaje("Total: $" + totalCompra + " en " + tiempoTotal + "s\n\n--- COMPRA FINALIZADA ---");

        synchronized (lock) {
            ventasTotales += totalCompra;
            if (estadisticasGlobales != null) {
                Venta venta = new Venta(clienteActual.getNombre(), nombreCaja, clienteActual.getListaProductos(), totalCompra, tiempoTotal);
                estadisticasGlobales.registrarVenta(venta);
                historialVentas.add(venta);
                repoGlobal.guardarEstadisticas(estadisticasGlobales);
                repoGlobal.guardarVentas(historialVentas);
            }
        }

        actualizarEstado(Estado.FINALIZADO);

        if (onFinalizado != null) {
            onFinalizado.accept(null);
        }

        // Auto-limpieza dinámica después de 3 segundos
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        limpiarCaja();
    }
    
    public void limpiarCaja() {
        this.clienteActual = null;
        Platform.runLater(() -> {
            mensajeProperty.set("");
            progresoProperty.set("");
        });
        actualizarEstado(Estado.DISPONIBLE);
    }

    private void enviarMensaje(String mensaje) {
        Platform.runLater(() -> mensajeProperty.set(mensaje));
    }

    public static double getVentasTotales() {
        synchronized (lock) {
            return ventasTotales;
        }
    }
    
    public static void reiniciarVentas() {
        synchronized (lock) {
            ventasTotales = 0.0;
        }
    }

    public String getNombreCaja() {
        return nombreCaja;
    }
}
