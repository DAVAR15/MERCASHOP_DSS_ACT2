package com.mercashop.service;

import com.mercashop.model.Cliente;
import com.mercashop.model.Producto;
import com.mercashop.repository.JsonRepository;
import com.mercashop.util.Validaciones;

import java.util.ArrayList;
import java.util.List;

public class ClienteService {
    private List<Cliente> clientes;
    private JsonRepository repository;
    private static int contadorClientes = 1;

    public ClienteService(JsonRepository repository) {
        this.repository = repository;
        this.clientes = repository.cargarClientes();

        if (clientes.isEmpty()) {
            clientes.add(new Cliente("Carlos"));
            clientes.add(new Cliente("Ana"));
            clientes.add(new Cliente("Luis"));
            guardarCambios();
        }
    }

    public List<Cliente> obtenerTodos() {
        return new ArrayList<>(clientes);
    }

    public Cliente crearCliente(String nombre) {
        String nombreFinal = nombre;
        if (nombre == null || nombre.trim().isEmpty()) {
            nombreFinal = "Cliente " + contadorClientes++;
        }
        
        Cliente nuevo = new Cliente(nombreFinal);
        clientes.add(nuevo);
        guardarCambios();
        return nuevo;
    }

    public void eliminarCliente(Cliente cliente) {
        if (cliente != null) {
            clientes.remove(cliente);
            guardarCambios();
        }
    }

    public void guardarCambios() {
        repository.guardarClientes(clientes);
    }
}
