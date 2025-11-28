/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

/**
 *
 * @author PC
 */
import controlador.ControladorVentas;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;
import modelo.ItemCarrito;
import modelo.Producto;

import java.text.NumberFormat;
import java.util.Locale;

public class AppVentas extends Application {

    private TableView<Producto> tvProductos;
    private ListView<ItemCarrito> lvCarrito;
    private TextField txtCantidad;
    private Label lblTotal;
    private ControladorVentas controlador;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Sistema de Gestión de Ventas");

        tvProductos = new TableView<>();
        lvCarrito = new ListView<>();
        txtCantidad = new TextField("1");
        lblTotal = new Label("Total: 0.00");

        configurarTableView();

        controlador = new ControladorVentas(tvProductos, lvCarrito, txtCantidad);
        controlador.cargarDatosIniciales(); // Carga de datos al inicio

        lvCarrito.getItems().addListener((javafx.collections.ListChangeListener<ItemCarrito>) c -> actualizarTotalCompra());

        Button btnFinalizar = new Button("Finalizar Compra");
        btnFinalizar.getStyleClass().add("button-success");
        btnFinalizar.setOnAction(e -> controlador.finalizarCompra());
        btnFinalizar.setMaxWidth(Double.MAX_VALUE);

        VBox vbCarrito = new VBox(10, new Label("Carrito de Compras:"), lvCarrito, lblTotal, btnFinalizar);
        vbCarrito.setPadding(new Insets(10));
        vbCarrito.setMinWidth(250);

        Button btnAgregar = new Button("Agregar al Carrito");
        btnAgregar.getStyleClass().add("button-primary");
        btnAgregar.setOnAction(e -> controlador.agregarProductoAlCarrito());
        btnAgregar.setMaxWidth(Double.MAX_VALUE);

        GridPane gpControles = new GridPane();
        gpControles.setVgap(10);
        gpControles.setHgap(10);
        gpControles.setPadding(new Insets(10));
        gpControles.add(new Label("Cantidad:"), 0, 0);
        gpControles.add(txtCantidad, 1, 0);
        gpControles.add(btnAgregar, 0, 1, 2, 1);
        gpControles.setAlignment(Pos.CENTER);
        gpControles.setMaxWidth(250);

        HBox hbCentral = new HBox(10, tvProductos, gpControles);
        HBox.setHgrow(tvProductos, Priority.ALWAYS);

        // 4. Contenedor Principal
        BorderPane root = new BorderPane();
        root.setCenter(hbCentral);
        root.setRight(vbCarrito);

        Scene scene = new Scene(root, 1000, 600);
        scene.getStylesheets().add("styles.css");

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void configurarTableView() {
        TableColumn<Producto, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(300);

        TableColumn<Producto, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colPrecio.setPrefWidth(100);

        TableColumn<Producto, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colStock.setPrefWidth(80);

        tvProductos.getColumns().addAll(colId, colNombre, colPrecio, colStock);
        tvProductos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private void actualizarTotalCompra() {
        double total = lvCarrito.getItems().stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();
        String totalFormateado = NumberFormat.getCurrencyInstance(new Locale("es", "CL")).format(total);
        lblTotal.setText("Total: " + totalFormateado);
    }
}