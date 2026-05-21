package com.mercashop.service;

import com.mercashop.model.Producto;
import com.mercashop.repository.JsonRepository;
import com.mercashop.util.Validaciones;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductoService {
    private List<Producto> inventario;
    private JsonRepository repository;

    public ProductoService(JsonRepository repository) {
        this.repository = repository;
        this.inventario = repository.cargarProductos();

        if (inventario.isEmpty()) {
            // Datos por defecto
            inventario.add(new Producto("Arroz", 5000, 1500));
            inventario.add(new Producto("Leche", 3500, 1000));
            inventario.add(new Producto("Pan", 2000, 800));
            guardarCambios();
        }
    }

    public List<Producto> obtenerTodos() {
        return new ArrayList<>(inventario);
    }

    public void crearProducto(String nombre, double precio, int tiempoProcesamiento) {
        Validaciones.validarCadenaNoVacia(nombre, "Nombre");
        Validaciones.validarNumeroPositivo(precio, "Precio");
        Validaciones.validarEnteroPositivo(tiempoProcesamiento, "Tiempo");

        if (buscarPorNombre(nombre).isPresent()) {
            throw new IllegalArgumentException("El producto ya existe.");
        }

        inventario.add(new Producto(nombre, precio, tiempoProcesamiento));
        guardarCambios();
    }

    public void editarProducto(String nombreOriginal, String nuevoNombre, double nuevoPrecio, int nuevoTiempo) {
        Validaciones.validarCadenaNoVacia(nuevoNombre, "Nuevo Nombre");
        Validaciones.validarNumeroPositivo(nuevoPrecio, "Nuevo Precio");
        Validaciones.validarEnteroPositivo(nuevoTiempo, "Nuevo Tiempo");

        Producto producto = buscarPorNombre(nombreOriginal)
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));

        if (!nombreOriginal.equalsIgnoreCase(nuevoNombre) && buscarPorNombre(nuevoNombre).isPresent()) {
            throw new IllegalArgumentException("Ya existe otro producto con el nuevo nombre.");
        }

        producto.setNombre(nuevoNombre);
        producto.setPrecio(nuevoPrecio);
        producto.setTiempoProcesamiento(nuevoTiempo);
        guardarCambios();
    }

    public void eliminarProducto(String nombre) {
        Producto producto = buscarPorNombre(nombre)
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));
        inventario.remove(producto);
        guardarCambios();
    }

    private Optional<Producto> buscarPorNombre(String nombre) {
        return inventario.stream()
                .filter(p -> p.getNombre().equalsIgnoreCase(nombre.trim()))
                .findFirst();
    }

    private void guardarCambios() {
        repository.guardarProductos(inventario);
    }
}
