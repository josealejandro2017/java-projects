package model;

public class Producto {

    private int id;
    private String nombre;
    private String categoria; // BOWL o YOGUR
    private int stock;
    private double precio;

    public Producto(int id, String nombre, String categoria, int stock, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.stock = stock;
        this.precio = precio;
    }

    public Producto(String nombre, String categoria, int stock, double precio) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.stock = stock;
        this.precio = precio;
    }

    // Getters y Setters
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public int getStock() { return stock; }
    public double getPrecio() { return precio; }

    public void setStock(int stock) { this.stock = stock; }
}
