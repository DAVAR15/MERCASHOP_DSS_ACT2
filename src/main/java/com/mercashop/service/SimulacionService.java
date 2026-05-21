package com.mercashop.service;

import com.mercashop.model.Cajera;
import com.mercashop.model.Cliente;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SimulacionService {
    
    private List<Cajera> cajas;
    private List<Thread> hilos;

    public SimulacionService() {
        cajas = new ArrayList<>();
        cajas.add(new Cajera("Caja 1"));
        cajas.add(new Cajera("Caja 2"));
        cajas.add(new Cajera("Caja 3"));
        hilos = new ArrayList<>();
    }

    public List<Cajera> getCajas() {
        return cajas;
    }

    public void iniciarCaja(Cajera cajera) {
        if (cajera.getEstado() == Cajera.Estado.DISPONIBLE && cajera.getCliente() != null) {
            Thread hilo = new Thread(cajera);
            hilos.add(hilo);
            hilo.start();
        }
    }

    public void iniciarTodas() {
        for (Cajera cajera : cajas) {
            iniciarCaja(cajera);
        }
    }

    public boolean asignarClienteAutomático(Cliente cliente) {
        Optional<Cajera> cajaLibre = cajas.stream()
                .filter(c -> c.getEstado() == Cajera.Estado.DISPONIBLE && c.getCliente() == null)
                .findFirst();
                
        if (cajaLibre.isPresent()) {
            cajaLibre.get().setCliente(cliente);
            return true;
        }
        return false; // No hay cajas libres
    }

    public void reiniciarSimulacion() {
        // Interrumpir hilos activos si es necesario
        for (Thread hilo : hilos) {
            if (hilo.isAlive()) {
                hilo.interrupt();
            }
        }
        hilos.clear();
        
        for (Cajera cajera : cajas) {
            cajera.limpiarCaja();
        }
        Cajera.reiniciarVentas();
    }
}
