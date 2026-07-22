package util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import model.Producto;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.Map;

public class ComprobantePDF {

	public static void generar(
		    int numero,
		    Map<Producto, Integer> items,
		    double subtotal,
		    double iva,
		    double descuentoPct,
		    double totalFinal

    ) {

        try {
        	
            new File("comprobantes/pdf").mkdirs();
            
            
            String ruta = "comprobantes/pdf/comprobante_" +
                    String.format("%06d", numero) + ".pdf";

            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(ruta));
            document.open();

            Font titulo = new Font(Font.HELVETICA, 16, Font.BOLD);
            Font normal = new Font(Font.HELVETICA, 11);

            document.add(new Paragraph("COMPROBANTE DE VENTA", titulo));
            document.add(new Paragraph("N° " + numero));
            document.add(new Paragraph("Fecha: " + LocalDate.now()));
            document.add(Chunk.NEWLINE);

            PdfPTable tabla = new PdfPTable(4);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{4, 2, 2, 2});

            tabla.addCell("Producto");
            tabla.addCell("Cantidad");
            tabla.addCell("Precio");
            tabla.addCell("Subtotal");

            for (var entry : items.entrySet()) {
                Producto p = entry.getKey();
                int cant = entry.getValue();

                tabla.addCell(p.getNombre());
                tabla.addCell(String.valueOf(cant));
                tabla.addCell(String.format("$%.2f", p.getPrecio()));
                tabla.addCell(String.format("$%.2f", p.getPrecio() * cant));
            }

            document.add(tabla);
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph(String.format("SUBTOTAL: $%.2f", subtotal), normal));
            document.add(new Paragraph(
                    String.format("DESCUENTO: %.2f%%", descuentoPct), normal
            ));
            
            document.add(new Paragraph(
                    String.format("IVA 21%%: $%.2f", subtotal * 0.21), normal
            ));

            document.add(new Paragraph(
                    String.format("TOTAL A PAGAR: $%.2f", totalFinal), titulo
            ));


            document.close();

            System.out.println("🖨️ PDF generado: " + ruta);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

