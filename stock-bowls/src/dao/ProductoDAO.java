package dao;

import model.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    public List<Producto> listarProductos1() {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT * FROM producto";

        try (Connection con = ConexionDB.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                productos.add(new Producto(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("categoria"),
                        rs.getInt("stock"),
                        rs.getDouble("precio")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return productos;
    }

    public void actualizarStock(int productoId, int nuevoStock) {
        String sql = "UPDATE producto SET stock=? WHERE id=?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, nuevoStock);
            ps.setInt(2, productoId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void alertaStockBajo(int limite) {
        String sql = "SELECT nombre, stock FROM producto WHERE stock <= ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limite);
            ResultSet rs = ps.executeQuery();

            System.out.println("⚠️ ALERTA DE STOCK BAJO:");
            while (rs.next()) {
                System.out.println(
                    rs.getString("nombre") + " → Stock: " + rs.getInt("stock")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void ingresarStock(int productoId, int cantidad) {

        String sql =
            "UPDATE producto " +
            "SET stock = stock + ? " +
            "WHERE id = ?";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, productoId);

            int filas = ps.executeUpdate();

            if (filas > 0) {
                System.out.println("📦 Stock actualizado correctamente");
            } else {
                System.out.println("❌ Producto no encontrado");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public List<Producto> listarProductos() {

        List<Producto> lista = new ArrayList<>();

        String sql =
            "SELECT id, nombre, stock, precio " +
            "FROM producto " +
            "ORDER BY id";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Producto(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    null,
                    rs.getInt("stock"),
                    rs.getDouble("precio")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

}

