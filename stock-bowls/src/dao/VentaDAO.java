package dao;

import model.Venta;
import java.sql.*;
import java.time.LocalDate;
import java.io.File;
import java.io.FileWriter;

public class VentaDAO {

    public void registrarVenta(Venta venta) {
    	String sql = """
    	        INSERT INTO venta (producto_id, cantidad, fecha, comprobante, total)
    	        VALUES (?, ?, ?, ?,?)
    	    """;

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, venta.getProductoId());
            ps.setInt(2, venta.getCantidad());
            ps.setDate(3, Date.valueOf(venta.getFecha()));
            ps.setInt(4, venta.getComprobante());
            ps.setDouble(5, venta.getTotal());
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void ventasDetalladasPorDia() {

        String sql =
            "SELECT v.fecha, p.nombre, " +
            "SUM(v.cantidad) AS cantidad, " +
            "p.precio, " +
            "SUM(v.cantidad * p.precio) AS subtotal " +
            "FROM venta v " +
            "JOIN producto p ON p.id = v.producto_id " +
            "GROUP BY v.fecha, p.nombre, p.precio " +
            "ORDER BY v.fecha DESC";

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            LocalDate fechaActual = null;
            double totalDia = 0;

            while (rs.next()) {

                LocalDate fecha = rs.getDate("fecha").toLocalDate();

                if (fechaActual == null || !fecha.equals(fechaActual)) {
                    if (fechaActual != null) {
                        System.out.println("--------------------------------");
                        System.out.println("TOTAL DEL DÍA: $" + totalDia);
                        System.out.println();
                    }

                    fechaActual = fecha;
                    totalDia = 0;
                    System.out.println("📅 Fecha: " + fechaActual);
                }

                String nombre = rs.getString("nombre");
                int cantidad = rs.getInt("cantidad");
                double subtotal = rs.getDouble("subtotal");

                totalDia += subtotal;

                System.out.printf(
                    "- %-20s | %3d u | $%.2f%n",
                    nombre, cantidad, subtotal
                );
            }

            if (fechaActual != null) {
                System.out.println("--------------------------------");
                System.out.println("TOTAL DEL DÍA: $" + totalDia);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }




public void rankingProductos() {
    String sql = """
        SELECT p.nombre, SUM(v.cantidad) AS total
        FROM venta v
        JOIN producto p ON p.id = v.producto_id
        GROUP BY p.nombre
        ORDER BY total DESC
    """;

    try (Connection con = ConexionDB.conectar();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        System.out.println("🏆 Productos más vendidos:");
        while (rs.next()) {
            System.out.println(
                rs.getString("nombre") + " → " + rs.getInt("total") + " unidades"
            );
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}

public void exportarVentasCSV() {

    String sql =
        "SELECT v.fecha, p.nombre, " +
        "SUM(v.cantidad) AS cantidad, " +
        "p.precio, " +
        "SUM(v.cantidad * p.precio) AS subtotal " +
        "FROM venta v " +
        "JOIN producto p ON p.id = v.producto_id " +
        "GROUP BY v.fecha, p.nombre, p.precio " +
        "ORDER BY v.fecha";

    new File("reportes").mkdirs();

    try (Connection con = ConexionDB.conectar();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery();
         FileWriter fw = new FileWriter("reportes/ventas.csv")) {

        fw.write("Fecha,Producto,Cantidad,Precio,Subtotal\n");

        LocalDate fechaActual = null;
        double totalDia = 0;

        while (rs.next()) {

            LocalDate fecha = rs.getDate("fecha").toLocalDate();

            if (fechaActual == null || !fecha.equals(fechaActual)) {

                if (fechaActual != null) {
                    fw.write(
                        fechaActual + ",TOTAL DEL DÍA,,," + totalDia + "\n\n"
                    );
                }

                fechaActual = fecha;
                totalDia = 0;
            }

            String producto = rs.getString("nombre");
            int cantidad = rs.getInt("cantidad");
            double precio = rs.getDouble("precio");
            double subtotal = rs.getDouble("subtotal");

            totalDia += subtotal;

            fw.write(
                fecha + "," +
                producto + "," +
                cantidad + "," +
                precio + "," +
                subtotal + "\n"
            );
        }

        if (fechaActual != null) {
            fw.write(
                fechaActual + ",TOTAL DEL DÍA " + totalDia + "\n"
            );
        }

        System.out.println("📁 Reporte de ventas con montos generado en /reportes/ventas.csv");

    } catch (Exception e) {
        e.printStackTrace();
    }
}

public int obtenerSiguienteComprobante() {

    String sql = "SELECT COALESCE(MAX(comprobante), 0) + 1 FROM venta";

    try (Connection con = ConexionDB.conectar();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return 1;
}

public void exportarComprobanteCSV(int comprobante) {

    String sql = """
        SELECT p.nombre, v.cantidad, p.precio, v.fecha
        FROM venta v
        JOIN producto p ON p.id = v.producto_id
        WHERE v.comprobante = ?
    """;

    new File("reportes").mkdirs();

    try (Connection con = ConexionDB.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, comprobante);

        ResultSet rs = ps.executeQuery();
        FileWriter fw = new FileWriter("reportes/comprobante_" + comprobante + ".csv");

        fw.write("Producto,Cantidad,Precio,Subtotal,Fecha\n");

        double total = 0;

        while (rs.next()) {
            double subtotal = rs.getInt("cantidad") * rs.getDouble("precio");
            total += subtotal;

            fw.write(
                rs.getString("nombre") + "," +
                rs.getInt("cantidad") + "," +
                rs.getDouble("precio") + "," +
                subtotal + "," +
                rs.getDate("fecha") + "\n"
            );
        }

        fw.write("\nTOTAL,,,," + total + "\n");
        fw.close();

        System.out.println("📁 Comprobante exportado: comprobante_" + comprobante + ".csv");

    } catch (Exception e) {
        e.printStackTrace();
    }
}

public void imprimirComprobante(int comprobante) {

    System.out.println("\n🖨️ TICKET DE VENTA");
    System.out.println("Comprobante N° " + comprobante);
    System.out.println("-------------------------");

    String sql = """
        SELECT p.nombre, v.cantidad, p.precio
        FROM venta v
        JOIN producto p ON p.id = v.producto_id
        WHERE v.comprobante = ?
    """;

    try (Connection con = ConexionDB.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, comprobante);
        ResultSet rs = ps.executeQuery();

        double total = 0;

        while (rs.next()) {
            double subtotal = rs.getInt("cantidad") * rs.getDouble("precio");
            total += subtotal;

            System.out.printf(
                "%-20s x%-3d $%.2f%n",
                rs.getString("nombre"),
                rs.getInt("cantidad"),
                subtotal
            );
        }

        System.out.println("-------------------------");
        System.out.println("TOTAL: $" + total);

    } catch (Exception e) {
        e.printStackTrace();
    }
}

public void cierreCajaPorDia(LocalDate fecha) {

    String sql = """
        SELECT 
            COUNT(*) AS cantidad,
            SUM(total) AS total
        FROM venta
        WHERE fecha = ?
    """;

    try (Connection con = ConexionDB.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setDate(1, Date.valueOf(fecha));

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            int cantidad = rs.getInt("cantidad");
            double total = rs.getDouble("total");
            double iva = total * 0.21;

            System.out.println("\n💰 CIERRE DE CAJA - " + fecha);
            System.out.println("----------------------------");
            System.out.println("Ventas realizadas: " + cantidad);
            System.out.printf("Recaudación bruta: $%.2f%n", total);
            System.out.printf("IVA acumulado: $%.2f%n", iva);
            System.out.printf("Total neto: $%.2f%n", total - iva);
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}


}




