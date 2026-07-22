package service;

import dao.ProductoDAO;
import dao.VentaDAO;
import model.Producto;
import model.Venta;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import java.util.Map;






public class StockService {

    ProductoDAO productoDAO = new ProductoDAO();
    VentaDAO ventaDAO = new VentaDAO();


public void mostrarVentasDetalladasPorDia() {
    ventaDAO.ventasDetalladasPorDia();
}


public void mostrarRankingProductos() {
    ventaDAO.rankingProductos();
}

public void mostrarAlertasStock() {
    productoDAO.alertaStockBajo(5);
}

public void exportarVentas() {
    ventaDAO.exportarVentasCSV();
}
public void ingresarStock(int productoId, int cantidad) {

    if (cantidad <= 0) {
        System.out.println("❌ La cantidad debe ser mayor a cero");
        return;
    }

    productoDAO.ingresarStock(productoId, cantidad);
}

public List<Producto> listarProductos() {
    return productoDAO.listarProductos();
}

public Optional<Producto> buscarProductoPorId(int id) {

    return productoDAO.listarProductos()
            .stream()
            .filter(p -> p.getId() == id)
            .findFirst();
}

public int registrarVentaMultiple(Map<Integer, Integer> carrito) {

    int numeroComprobante = ventaDAO.obtenerSiguienteComprobante();

    for (var entry : carrito.entrySet()) {

        int productoId = entry.getKey();
        int cantidad = entry.getValue();

        Producto p = buscarProductoPorId(productoId).get();

        int nuevoStock = p.getStock() - cantidad;
        productoDAO.actualizarStock(productoId, nuevoStock);

        double totalVenta = p.getPrecio() * cantidad;

        Venta v = new Venta(
            productoId,
            cantidad,
            LocalDate.now(),
            numeroComprobante,
            totalVenta
        );

        ventaDAO.registrarVenta(v);

    }

    return numeroComprobante;
}

public void exportarComprobante(int comprobante) {
    ventaDAO.exportarComprobanteCSV(comprobante);
}

public void cierreCajaHoy() {
    ventaDAO.cierreCajaPorDia(LocalDate.now());
}


public void cierreCajaDiario() {
    ventaDAO.cierreCajaPorDia(LocalDate.now());
}


}
