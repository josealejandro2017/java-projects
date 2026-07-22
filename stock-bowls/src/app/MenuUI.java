package app;

import service.StockService;
import model.Producto;

import java.util.List;
import java.util.Scanner;

import java.util.Map;
import java.util.HashMap;

import util.ComprobantePDF;

import java.io.File;
import java.awt.Desktop;





public class MenuUI {

    private final StockService service;
    private final Scanner scanner;

    public MenuUI() {
        this.service = new StockService();
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {

        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero("Elegí una opción: ");

            switch (opcion) {
                case 1 -> registrarVenta();
                case 2 -> service.mostrarVentasDetalladasPorDia();
                case 3 -> service.mostrarRankingProductos();
                case 4 -> service.mostrarAlertasStock();
                case 5 -> service.exportarVentas();
                case 6 -> ingresarStock();
                case 7 -> reimprimirComprobante();
                case 8 -> service.cierreCajaDiario();
                case 0 -> System.out.println("👋 Saliendo del sistema...");
                default -> System.out.println("❌ Opción inválida");
            }

        } while (opcion != 0);
    }

    private void mostrarMenu() {
        System.out.println("\n==============================");
        System.out.println("   SISTEMA DE STOCK - BOWLS");
        System.out.println("==============================");
        System.out.println("1 - Registrar venta");
        System.out.println("2 - Ver ventas por día");
        System.out.println("3 - Ranking de productos");
        System.out.println("4 - Alertas de stock");
        System.out.println("5 - Exportar ventas (CSV)");
        System.out.println("6 - Ingresar stock");
        System.out.println("7 - Reimprimir comprobante");
        System.out.println("8 - Cierre de caja diario");
        System.out.println("0 - Salir");
    }

    // 🔥 ACÁ va el famoso PASO 4
    private void registrarVenta() {

        Map<Integer, Integer> carrito = new HashMap<>();

        while (true) {
            mostrarProductosParaVenta();

            int id = leerEntero("ID del producto (0 para finalizar): ");

            if (id == 0) break;

            int cantidad = leerEntero("Cantidad: ");

            carrito.merge(id, cantidad, Integer::sum);
        }

        if (carrito.isEmpty()) {
            System.out.println("❌ No se cargaron productos");
            return;
        }
        

        confirmarVenta(carrito);
    }

    private void ingresarStock() {

        mostrarProductosParaVenta();

        int id = leerEntero("ID del producto: ");
        int cantidad = leerEntero("Cantidad a ingresar: ");

        service.ingresarStock(id, cantidad);
    }

    private void mostrarProductosParaVenta() {

        List<Producto> productos = service.listarProductos();

        System.out.println("\nID   Producto               Stock   Precio");
        System.out.println("-------------------------------------------");

        for (Producto p : productos) {
            System.out.printf(
                "%-4d %-22s %-7d %.2f%n",
                p.getId(),
                p.getNombre(),
                p.getStock(),
                p.getPrecio()
            );
        }

        System.out.println();
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Ingresá un número válido");
            }
        }
    }
    
    private void confirmarVenta(Map<Integer, Integer> carrito) {
    	Map<Producto, Integer> itemsParaPDF = new HashMap<>(); //agregado para imprimir comprobante
   
        double total = 0;

        System.out.println("\n🧾 COMPROBANTE DE VENTA");
        System.out.println("----------------------------");

        for (var entry : carrito.entrySet()) {

            int id = entry.getKey();
            int cantidad = entry.getValue();

            var productoOpt = service.buscarProductoPorId(id);

            if (productoOpt.isEmpty()) {
                System.out.println("❌ Producto ID " + id + " inexistente");
                return;
            }

            var producto = productoOpt.get();

            if (producto.getStock() < cantidad) {
                System.out.println("❌ Stock insuficiente: " + producto.getNombre());
                return;
            }
            
            itemsParaPDF.put(producto, cantidad); //agregado
            
            double subtotal = producto.getPrecio() * cantidad;
            total += subtotal;

            System.out.printf(
                "%-20s x%-3d $%.2f%n",
                producto.getNombre(),
                cantidad,
                subtotal
            );
        }
        
        double descuento = 0;

        System.out.print("¿Aplicar descuento? (% o 0): ");
        descuento = Double.parseDouble(scanner.nextLine());

        double subtotal = total;                 // neto
        double iva = subtotal * 0.21;
        double totalConIva = subtotal + iva;
        double totalFinal = totalConIva - (subtotal * descuento / 100);

        System.out.println("----------------------------");
        System.out.printf("SUBTOTAL NETO: $%.2f%n", total);
        System.out.printf("IVA 21%%: $%.2f%n", iva);
        System.out.printf("DESCUENTO: %.2f%%%n", descuento);
        System.out.printf("TOTAL A PAGAR: $%.2f%n", totalConIva);
        System.out.print("¿Confirmar venta? (S/N): ");

        String resp = scanner.nextLine().trim().toUpperCase();

        if (!resp.equals("S")) {
            System.out.println("❌ Venta cancelada");
            return;
        }

        int comprobante = service.registrarVentaMultiple(carrito);

        System.out.println("✅ Venta registrada");
        System.out.println("🧾 Comprobante N° " + comprobante);

        System.out.print("¿Imprimir comprobante? (S/N): ");
        String imprimir = scanner.nextLine().trim().toUpperCase();

        if (imprimir.equals("S")) {
        	ComprobantePDF.generar(
        		    comprobante,
        		    itemsParaPDF,
        		    subtotal,
        		    iva,
        		    descuento,
        		    totalFinal
        		);

        }
      
 
        System.out.println("----------------------------------");
        System.out.printf("SUBTOTAL: $%.2f%n", total);
        System.out.printf("DESCUENTO: %.2f%%%n", descuento);
        System.out.printf("TOTAL A PAGAR: $%.2f%n", totalFinal);
        System.out.println("----------------------------------");
    }
    
    private void reimprimirComprobante() {

        int numero = leerEntero("Ingresá número de comprobante: ");

        String ruta = "comprobantes/pdf/comprobante_" +
                String.format("%06d", numero) + ".pdf";

        File archivo = new File(ruta);

        if (!archivo.exists()) {
            System.out.println("❌ El comprobante no existe");
            return;
        }

        try {
            Desktop.getDesktop().open(archivo);
            System.out.println("🖨️ Abriendo comprobante...");
        } catch (Exception e) {
            System.out.println("⚠️ No se pudo abrir el comprobante");
        }
    }


    
    

}

