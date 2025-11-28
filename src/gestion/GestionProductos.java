/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gestion;

/**
 *
 * @author PC
 */
import modelo.Producto;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de servicio para manejar la carga y guardado de la lista de productos
 * en el archivo .dat (Serialización/Deserialización).
 * Cubre: Serializable, ObjectInputStream/OutputStream, IOException, try-catch.
 */
public class GestionProductos {
    public static final String NOMBRE_ARCHIVO = "productos.dat";

    public List<Producto> cargarProductos() throws IOException, ClassNotFoundException {
        try (FileInputStream fileIn = new FileInputStream(NOMBRE_ARCHIVO);
             ObjectInputStream objectIn = new ObjectInputStream(fileIn)) {

            @SuppressWarnings("unchecked")
            List<Producto> productos = (List<Producto>) objectIn.readObject();
            return productos;

        } catch (FileNotFoundException e) {
            System.err.println("Archivo de productos no encontrado. Creando lista inicial.");
            return crearListaInicial();
        }
    }

    public void guardarProductos(List<Producto> productos) throws IOException {
        try (FileOutputStream fileOut = new FileOutputStream(NOMBRE_ARCHIVO);
             ObjectOutputStream objectOut = new ObjectOutputStream(fileOut)) {

            objectOut.writeObject(productos);
            System.out.println("Productos guardados exitosamente en " + NOMBRE_ARCHIVO);

        }
    }

    public List<Producto> crearListaInicial() {
        List<Producto> productos = new ArrayList<>();
        productos.add(new Producto(101, "Laptop", 1200.00, 15));
        productos.add(new Producto(102, "Mouse Inalámbrico", 25.50, 50));
        productos.add(new Producto(103, "Teclado Mecánico", 85.99, 20));
        productos.add(new Producto(104, "Monitor 27''", 350.00, 10));
        return productos;
    }
}