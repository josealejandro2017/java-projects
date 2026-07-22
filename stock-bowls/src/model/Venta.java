package model;

import java.time.LocalDate;

public class Venta {

    private int productoId;
    private int cantidad;
    private LocalDate fecha;
    private int comprobante;

    public Venta(int productoId, int cantidad, LocalDate fecha, int comprobante, double total) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.fecha = fecha;
        this.comprobante = comprobante;
        this.total = total;
    }

    public int getProductoId() {
        return productoId;
    }

    public int getCantidad() {
        return cantidad;
    }
    
    private double total;

    public double getTotal() {
        return total;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getComprobante() {
        return comprobante;
    }
}
