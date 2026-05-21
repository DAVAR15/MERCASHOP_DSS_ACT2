package com.mercashop.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mercashop.model.Cliente;
import com.mercashop.model.Producto;
import com.mercashop.model.Venta;
import com.mercashop.model.Estadisticas;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class JsonRepository {
    private static final String PRODUCTOS_FILE = "productos.json";
    private static final String CLIENTES_FILE = "clientes.json";
    private static final String VENTAS_FILE = "ventas.json";
    private static final String ESTADISTICAS_FILE = "estadisticas.json";
    private Gson gson;

    public JsonRepository() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public void guardarProductos(List<Producto> productos) {
        guardarDatos(PRODUCTOS_FILE, productos);
    }

    public List<Producto> cargarProductos() {
        Type type = new TypeToken<ArrayList<Producto>>() {}.getType();
        List<Producto> data = cargarDatos(PRODUCTOS_FILE, type);
        return data != null ? data : new ArrayList<>();
    }

    public void guardarClientes(List<Cliente> clientes) {
        guardarDatos(CLIENTES_FILE, clientes);
    }

    public List<Cliente> cargarClientes() {
        Type type = new TypeToken<ArrayList<Cliente>>() {}.getType();
        List<Cliente> data = cargarDatos(CLIENTES_FILE, type);
        return data != null ? data : new ArrayList<>();
    }

    public void guardarVentas(List<Venta> ventas) {
        guardarDatos(VENTAS_FILE, ventas);
    }

    public List<Venta> cargarVentas() {
        Type type = new TypeToken<ArrayList<Venta>>() {}.getType();
        List<Venta> data = cargarDatos(VENTAS_FILE, type);
        return data != null ? data : new ArrayList<>();
    }

    public void guardarEstadisticas(Estadisticas estadisticas) {
        guardarDatos(ESTADISTICAS_FILE, estadisticas);
    }

    public Estadisticas cargarEstadisticas() {
        Estadisticas data = cargarDatos(ESTADISTICAS_FILE, Estadisticas.class);
        return data != null ? data : new Estadisticas();
    }

    private void guardarDatos(String filename, Object data) {
        try (Writer writer = new FileWriter(filename)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            System.err.println("Error al guardar en " + filename + ": " + e.getMessage());
        }
    }

    private <T> T cargarDatos(String filename, Type type) {
        File file = new File(filename);
        if (!file.exists()) {
            return null;
        }

        try (Reader reader = new FileReader(file)) {
            return gson.fromJson(reader, type);
        } catch (IOException e) {
            System.err.println("Error al leer desde " + filename + ": " + e.getMessage());
            return null;
        }
    }
}
