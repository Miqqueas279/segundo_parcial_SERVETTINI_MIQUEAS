/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author PC
 */
import excepciones.ExcepcionStockInsuficiente;
import gestion.GestionProductos;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import modelo.ItemCarrito;
import modelo.Producto;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ControladorVentas {
    private final GestionProductos gestionProductos;
    private ObservableList<Producto> productosData;
    private final ObservableList<ItemCarrito> carritoData;

    private TableView<Producto> tvProductos;
    private ListView<ItemCarrito> lvCarrito;
    private TextField txtCantidad;

    public ControladorVentas(TableView<Producto> tvProductos, ListView<ItemCarrito> lvCarrito, TextField txtCantidad) {
        this.gestionProductos = new GestionProductos();
        this.carritoData = FXCollections.observableArrayList();
        this.tvProductos = tvProductos;
        this.lvCarrito = lvCarrito;
        this.txtCantidad = txtCantidad;

        // Enlaza el ListView con el ObservableList del carrito
        this.lvCarrito.setItems(carritoData);
    }

    public void cargarDatosIniciales() {
        try {
            List<Producto> productos = gestionProductos.cargarProductos();
            this.productosData = FXCollections.observableArrayList(productos);
            this.tvProductos.setItems(productosData); 
            mostrarAlerta(Alert.AlertType.INFORMATION, "Carga Exitosa", "Productos cargados correctamente desde " + GestionProductos.NOMBRE_ARCHIVO);

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error al cargar productos: " + e.getMessage());
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Lectura", "Error al leer el archivo de productos. Se creó una lista inicial.");
            this.productosData = FXCollections.observableArrayList(gestionProductos.crearListaInicial());
            this.tvProductos.setItems(productosData);
        }
    }

    public void agregarProductoAlCarrito() {
        Producto productoSeleccionado = tvProductos.getSelectionModel().getSelectedItem();

        if (productoSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "Debe seleccionar un producto de la tabla.");
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText());
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "La cantidad debe ser un número entero válido.");
            return;
        }

        if (cantidad <= 0) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "La cantidad a comprar debe ser mayor a 0.");
            return;
        }

        try {
            if (cantidad > productoSeleccionado.getStock()) {
                throw new ExcepcionStockInsuficiente(String.format("Stock insuficiente para %s. Stock disponible: %d",
                        productoSeleccionado.getNombre(), productoSeleccionado.getStock()));
            }

            Optional<ItemCarrito> itemExistente = carritoData.stream()
                    .filter(item -> item.getProducto().equals(productoSeleccionado))
                    .findFirst();

            if (itemExistente.isPresent()) {
                itemExistente.get().setCantidad(itemExistente.get().getCantidad() + cantidad);
                lvCarrito.refresh();
            } else {

                carritoData.add(new ItemCarrito(productoSeleccionado, cantidad));
            }

            mostrarAlerta(Alert.AlertType.INFORMATION, "Agregado", cantidad + "x " + productoSeleccionado.getNombre() + " agregado al carrito.");
            txtCantidad.setText("1");

        } catch (ExcepcionStockInsuficiente e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Stock Insuficiente", e.getMessage());
        }
    }
    public void finalizarCompra() {

        if (carritoData.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", "El carrito de compras está vacío.");
            return;
        }

        double total = carritoData.stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();
        String nombreTicket = "ticket_" + System.currentTimeMillis() + ".txt";
        boolean ticketGenerado = generarTicket(nombreTicket, total);

        if (ticketGenerado) {
            actualizarStockReal();
            guardarProductosActualizados();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Compra Finalizada",
                    String.format("Compra realizada con éxito.\nTotal: %s\nTicket guardado en %s",
                            NumberFormat.getCurrencyInstance(new Locale("es", "CL")).format(total), nombreTicket));

            carritoData.clear();
        } else {
             mostrarAlerta(Alert.AlertType.ERROR, "Error de Escritura", "No se pudo generar el ticket de compra.");
        }
    }

    private boolean generarTicket(String nombreArchivo, double total) {
        // Usamos try-with-resources para el manejo automático de recursos (cierre de flujos)
        try (FileWriter fileWriter = new FileWriter(nombreArchivo); 
            BufferedWriter writer = new BufferedWriter(fileWriter)) {

            writer.write("=======================================\n");
            writer.write("            TICKET DE VENTA\n");
            writer.write("=======================================\n");

            for (ItemCarrito item : carritoData) {
                String linea = String.format("%-25s x%-3d %10s",
                        item.getProducto().getNombre(),
                        item.getCantidad(),
                        NumberFormat.getCurrencyInstance(new Locale("es", "CL")).format(item.getSubtotal()));
                writer.write(linea + "\n");
            }

            writer.write("---------------------------------------\n");
            writer.write(String.format("%-28s %10s\n", "TOTAL:", NumberFormat.getCurrencyInstance(new Locale("es", "CL")).format(total)));
            writer.write("=======================================\n");

            return true;
        } catch (IOException e) {
            System.err.println("Error al escribir el ticket: " + e.getMessage());
            return false;
        }
    }
    private void actualizarStockReal() {
        for (ItemCarrito item : carritoData) {
            Producto productoVendido = item.getProducto();
            int cantidadVendida = item.getCantidad();

            productosData.stream()
                    .filter(p -> p.equals(productoVendido))
                    .findFirst()
                    .ifPresent(p -> p.setStock(p.getStock() - cantidadVendida));
        }

        tvProductos.refresh();
    }

    private void guardarProductosActualizados() {
        try {
            gestionProductos.guardarProductos(new ArrayList<>(productosData));
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Persistencia", "Error al sobrescribir el archivo .dat. Los datos no se guardaron.");
            e.printStackTrace();
        }
    }

    private void mostrarAlerta(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}