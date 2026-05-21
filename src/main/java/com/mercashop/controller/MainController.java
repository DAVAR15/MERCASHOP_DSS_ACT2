package com.mercashop.controller;

import com.mercashop.model.Cajera;
import com.mercashop.model.Cliente;
import com.mercashop.model.Producto;
import com.mercashop.model.Estadisticas;
import com.mercashop.model.Venta;
import com.mercashop.repository.JsonRepository;
import com.mercashop.service.ClienteService;
import com.mercashop.service.ProductoService;
import com.mercashop.service.SimulacionService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;

public class MainController {

    // Servicios
    private ProductoService productoService;
    private ClienteService clienteService;
    private SimulacionService simulacionService;
    
    // Globales
    private Estadisticas estadisticasGlobales;
    private List<Venta> historialVentas;
    private JsonRepository repository;

    // FXML: Gestión de Clientes
    @FXML
    private TextField txtNombreCliente;
    @FXML
    private ComboBox<Producto> cbProductos;
    @FXML
    private ListView<Producto> lvCarritoTemp;
    private List<Producto> carritoTemp = new ArrayList<>();

    // FXML: Asignación
    @FXML
    private ComboBox<Cliente> cbClientesPendientes;
    @FXML
    private ComboBox<String> cbCajaDestino;
    @FXML
    private RadioButton rbAuto;
    @FXML
    private RadioButton rbManual;
    @FXML
    private ToggleGroup tgModoAsignacion;

    // FXML: CRUD Productos
    @FXML
    private TextField txtProdNombre;
    @FXML
    private TextField txtProdPrecio;
    @FXML
    private TextField txtProdTiempo;
    @FXML
    private ListView<Producto> lvProductos;

    // FXML: Cajas UI
    @FXML
    private Label lblVentasTotales;

    @FXML
    private Label lblEstado1, lblCliente1, lblProgreso1;
    @FXML
    private TextArea txtLog1;

    @FXML
    private Label lblEstado2, lblCliente2, lblProgreso2;
    @FXML
    private TextArea txtLog2;

    @FXML
    private Label lblEstado3, lblCliente3, lblProgreso3;
    @FXML
    private TextArea txtLog3;
    
    // FXML: Estadísticas e Historial
    @FXML private Label lblClientesTotales;
    @FXML private Label lblCajaLider;
    @FXML private Label lblCajaRapida;
    @FXML private Label lblProdVendido;
    @FXML private Label lblPromedioTiempo;
    
    @FXML private TableView<Venta> tbHistorial;

    @FXML
    public void initialize() {
        repository = new JsonRepository();
        productoService = new ProductoService(repository);
        clienteService = new ClienteService(repository);
        simulacionService = new SimulacionService();
        
        estadisticasGlobales = repository.cargarEstadisticas();
        historialVentas = repository.cargarVentas();
        
        // Inicializar dependencias estáticas en Cajera
        Cajera.inicializarGlobales(estadisticasGlobales, historialVentas, repository);

        actualizarListas();
        configurarBindingsUI();

        // Configurar Radio Buttons (Modo asignación)
        tgModoAsignacion.selectedToggleProperty().addListener((obs, oldV, newV) -> {
            cbCajaDestino.setDisable(rbAuto.isSelected());
        });

        cbCajaDestino.setItems(FXCollections.observableArrayList("Caja 1", "Caja 2", "Caja 3"));

        // Hilo en fondo para actualizar las estadísticas periódicamente
        Thread actualizadorTotales = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    Platform.runLater(() -> {
                        lblVentasTotales.setText("$" + String.format("%.2f", estadisticasGlobales.getVentasTotales()));
                        lblClientesTotales.setText(String.valueOf(estadisticasGlobales.getClientesAtendidos()));
                        lblCajaLider.setText(estadisticasGlobales.getCajaLiderVentas());
                        lblCajaRapida.setText(estadisticasGlobales.getCajaMasRapida());
                        lblProdVendido.setText(estadisticasGlobales.getProductoMasVendido());
                        lblPromedioTiempo.setText(String.format("%.1f s", estadisticasGlobales.getTiempoPromedioCompra()));
                        
                        // Refrescar tabla si hay nuevas ventas
                        if (tbHistorial.getItems().size() != historialVentas.size()) {
                            tbHistorial.setItems(FXCollections.observableArrayList(historialVentas));
                            tbHistorial.scrollTo(historialVentas.size() - 1);
                        }
                    });
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        actualizadorTotales.setDaemon(true);
        actualizadorTotales.start();
    }

    private void actualizarListas() {
        ObservableList<Producto> productos = FXCollections.observableArrayList(productoService.obtenerTodos());
        lvProductos.setItems(productos);
        cbProductos.setItems(productos);

        ObservableList<Cliente> clientes = FXCollections.observableArrayList(clienteService.obtenerTodos());
        cbClientesPendientes.setItems(clientes);
    }

    private void configurarBindingsUI() {
        bindCaja(0, lblEstado1, lblCliente1, lblProgreso1, txtLog1);
        bindCaja(1, lblEstado2, lblCliente2, lblProgreso2, txtLog2);
        bindCaja(2, lblEstado3, lblCliente3, lblProgreso3, txtLog3);
    }

    private void bindCaja(int index, Label lblEstado, Label lblCliente, Label lblProgreso, TextArea txtLog) {
        Cajera cajera = simulacionService.getCajas().get(index);

        cajera.getEstadoProperty().addListener((obs, oldVal, newVal) -> {
            lblEstado.setText(newVal);
            // Cambiar clase CSS según estado
            lblEstado.getStyleClass().removeAll("caja-estado-disponible", "caja-estado-procesando",
                    "caja-estado-finalizado");
            switch (newVal) {
                case "DISPONIBLE" -> lblEstado.getStyleClass().add("caja-estado-disponible");
                case "PROCESANDO" -> lblEstado.getStyleClass().add("caja-estado-procesando");
                case "FINALIZADO" -> lblEstado.getStyleClass().add("caja-estado-finalizado");
            }

            if (newVal.equals("DISPONIBLE") && cajera.getCliente() == null) {
                lblCliente.setText("Cliente: Ninguno");
            } else if (cajera.getCliente() != null) {
                lblCliente.setText("Cliente: " + cajera.getCliente().getNombre());
            }
        });

        cajera.getProgresoProperty().addListener((obs, old, newVal) -> lblProgreso.setText("Progreso: " + newVal));

        cajera.getMensajeProperty().addListener((obs, old, newVal) -> {
            if (!newVal.isEmpty()) {
                txtLog.appendText(newVal + "\n");
            } else {
                txtLog.clear(); // Limpiar cuando se resetea la caja
            }
        });
    }

    // --- ACCIONES DE CLIENTE ---
    @FXML
    void agregarProductoAClienteTemp(ActionEvent event) {
        Producto p = cbProductos.getValue();
        if (p != null) {
            carritoTemp.add(p);
            lvCarritoTemp.setItems(FXCollections.observableArrayList(carritoTemp));
        }
    }

    @FXML
    void crearCliente(ActionEvent event) {
        try {
            if (carritoTemp.isEmpty()) {
                mostrarError("El cliente debe tener al menos un producto.");
                return;
            }
            Cliente c = clienteService.crearCliente(txtNombreCliente.getText());
            c.setListaProductos(new ArrayList<>(carritoTemp));
            clienteService.guardarCambios(); // Guardar el cliente actualizado

            carritoTemp.clear();
            lvCarritoTemp.setItems(FXCollections.observableArrayList());
            txtNombreCliente.clear();
            actualizarListas();

            mostrarInfo("Cliente creado con éxito.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    // --- ACCIONES DE ASIGNACIÓN ---
    @FXML
    void asignarCliente(ActionEvent event) {
        Cliente c = cbClientesPendientes.getValue();
        if (c == null) {
            mostrarError("Seleccione un cliente.");
            return;
        }

        if (rbAuto.isSelected()) {
            boolean asignado = simulacionService.asignarClienteAutomático(c);
            if (!asignado) {
                mostrarError("No hay cajas libres en este momento.");
            } else {
                mostrarInfo("Cliente asignado automáticamente. Presione iniciar en la caja correspondiente.");
                clienteService.eliminarCliente(c);
                actualizarListas();
            }
        } else {
            String destino = cbCajaDestino.getValue();
            if (destino == null) {
                mostrarError("Seleccione una caja destino.");
                return;
            }
            int cajaIndex = Integer.parseInt(destino.split(" ")[1]) - 1;
            Cajera cajera = simulacionService.getCajas().get(cajaIndex);

            if (cajera.getEstado() != Cajera.Estado.DISPONIBLE) {
                mostrarError("La " + destino + " no está disponible.");
                return;
            }
            cajera.setCliente(c);
            clienteService.eliminarCliente(c);
            actualizarListas();
            mostrarInfo("Cliente asignado a " + destino + ". Presione Iniciar en la caja.");
        }
    }

    // --- ACCIONES DE PRODUCTOS ---
    @FXML
    void guardarProducto(ActionEvent event) {
        try {
            String nombre = txtProdNombre.getText();
            double precio = Double.parseDouble(txtProdPrecio.getText());
            int tiempo = Integer.parseInt(txtProdTiempo.getText());

            productoService.crearProducto(nombre, precio, tiempo);
            actualizarListas();

            txtProdNombre.clear();
            txtProdPrecio.clear();
            txtProdTiempo.clear();
        } catch (NumberFormatException e) {
            mostrarError("Precio y Tiempo deben ser números válidos.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    void eliminarProducto(ActionEvent event) {
        Producto p = lvProductos.getSelectionModel().getSelectedItem();
        if (p != null) {
            productoService.eliminarProducto(p.getNombre());
            actualizarListas();
        }
    }

    // --- CONTROLES SIMULACIÓN ---
    @FXML
    void iniciarCaja1(ActionEvent event) {
        simulacionService.iniciarCaja(simulacionService.getCajas().get(0));
    }

    @FXML
    void iniciarCaja2(ActionEvent event) {
        simulacionService.iniciarCaja(simulacionService.getCajas().get(1));
    }

    @FXML
    void iniciarCaja3(ActionEvent event) {
        simulacionService.iniciarCaja(simulacionService.getCajas().get(2));
    }

    @FXML
    void iniciarTodasCajas(ActionEvent event) {
        simulacionService.iniciarTodas();
    }

    @FXML
    void reiniciarSimulacion(ActionEvent event) {
        simulacionService.reiniciarSimulacion();
        lblVentasTotales.setText("0.0");
    }

    private void mostrarError(String msj) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setContentText(msj);
        a.show();
    }

    private void mostrarInfo(String msj) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Información");
        a.setContentText(msj);
        a.show();
    }
}
