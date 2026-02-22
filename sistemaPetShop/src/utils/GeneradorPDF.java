package utils;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import models.Cliente;
import models.DetalleVenta;
import models.Producto;
import models.Venta;

import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class GeneradorPDF {

    // Fuentes predefinidas para reutilizar en todo el PDF
    private static final Font FONT_TITLE = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.DARK_GRAY);
    private static final Font FONT_SUBTITLE = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
    private static final Font FONT_NORMAL = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);
    private static final Font FONT_SMALL = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL);
    private static final Font FONT_HEADER_TABLE = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE);

    /**
     * Genera una factura PDF usando los datos de una venta, un cliente y los detalles.
     * @param datosVenta Map con: venta, cliente y detalles
     * @param rutaDestino Ruta final donde se guardará el PDF
     * @return boolean indicando si se generó correctamente
     */
    public static boolean generarFacturaPDF(Map<String, Object> datosVenta, String rutaDestino) {
        try {
            // Crea el documento con márgenes configurados
            Document documento = new Document(PageSize.A4, 40, 40, 50, 50);
            PdfWriter.getInstance(documento, new FileOutputStream(rutaDestino));
            documento.open();

            // Extraemos los objetos del Map
            Venta venta = (Venta) datosVenta.get("venta");
            Cliente cliente = (Cliente) datosVenta.get("cliente");

            @SuppressWarnings("unchecked") // Evita el warning del cast
            List<Map<String, Object>> detalles = (List<Map<String, Object>>) datosVenta.get("detalles");

            // Sección superior: nombre empresa + número factura
            agregarEncabezado(documento, venta);
            documento.add(new Paragraph(" "));

            // Datos del cliente
            agregarDatosCliente(documento, cliente);
            documento.add(new Paragraph(" "));

            // Tabla con los productos comprados
            agregarTablaProductos(documento, detalles);
            documento.add(new Paragraph(" "));

            // Totales: subtotal, IGV y total
            agregarTotales(documento, venta);
            documento.add(new Paragraph(" "));

            // Mensaje final
            agregarPiePagina(documento);

            documento.close();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Añade el encabezado con los datos de la empresa y la factura
     */
    private static void agregarEncabezado(Document documento, Venta venta) throws DocumentException {

        // Título principal centrado
        Paragraph titulo = new Paragraph("PETSHOP - FACTURA DE VENTA", FONT_TITLE);
        titulo.setAlignment(Element.ALIGN_CENTER);
        documento.add(titulo);

        documento.add(new Paragraph(" "));

        // Tabla de dos columnas (empresa - factura)
        PdfPTable tablaInfo = new PdfPTable(2);
        tablaInfo.setWidthPercentage(100);
        tablaInfo.setSpacingBefore(10);

        // --- Columna izquierda: datos empresa ---
        PdfPCell celdaIzq = new PdfPCell();
        celdaIzq.setBorder(Rectangle.NO_BORDER);

        Paragraph infoEmpresa = new Paragraph();
        infoEmpresa.add(new Chunk("PetShop S.A.C.\n", FONT_SUBTITLE));
        infoEmpresa.add(new Chunk("RUC: 20123456789\n", FONT_SMALL));
        infoEmpresa.add(new Chunk("Dirección: Av. Principal 123, Lima\n", FONT_SMALL));
        infoEmpresa.add(new Chunk("Teléfono: (01) 234-5678\n", FONT_SMALL));

        celdaIzq.addElement(infoEmpresa);
        tablaInfo.addCell(celdaIzq);

        // --- Columna derecha: datos factura ---
        PdfPCell celdaDer = new PdfPCell();
        celdaDer.setBorder(Rectangle.NO_BORDER);
        celdaDer.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph infoFactura = new Paragraph();
        infoFactura.add(new Chunk("FACTURA N°: " + venta.getNumeroFactura() + "\n", FONT_SUBTITLE));
        infoFactura.add(new Chunk("Fecha: " + venta.getFecha() + "\n", FONT_NORMAL));
        infoFactura.add(new Chunk("Cajero: " + venta.getUsuario() + "\n", FONT_NORMAL));
        infoFactura.add(new Chunk("Método de Pago: " + venta.getMetodoPago() + "\n", FONT_NORMAL));

        celdaDer.addElement(infoFactura);
        tablaInfo.addCell(celdaDer);

        documento.add(tablaInfo);

        // Línea separadora estética
        LineSeparator linea = new LineSeparator();
        linea.setLineColor(BaseColor.GRAY);
        documento.add(new Chunk(linea));
    }

    /**
     * Inserta los datos del cliente en una tabla de 2 columnas
     */
    private static void agregarDatosCliente(Document documento, Cliente cliente) throws DocumentException {
        Paragraph tituloCliente = new Paragraph("DATOS DEL CLIENTE", FONT_SUBTITLE);
        documento.add(tituloCliente);

        documento.add(new Paragraph(" "));

        PdfPTable tablaCliente = new PdfPTable(2);
        tablaCliente.setWidthPercentage(100);
        tablaCliente.setWidths(new float[]{1, 3});

        // Cada fila: Etiqueta - Valor
        agregarCeldaInfo(tablaCliente, "DNI:", cliente.getDni());
        agregarCeldaInfo(tablaCliente, "Nombre:", cliente.getNombre());
        agregarCeldaInfo(tablaCliente, "Teléfono:", cliente.getTelefono());
        agregarCeldaInfo(tablaCliente, "Correo:", cliente.getCorreo());
        agregarCeldaInfo(tablaCliente, "Dirección:", cliente.getDireccion());

        documento.add(tablaCliente);
    }

    /**
     * Inserta una fila de "etiqueta : valor" en el PDF
     */
    private static void agregarCeldaInfo(PdfPTable tabla, String etiqueta, String valor) {
        PdfPCell celdaEtiqueta = new PdfPCell(new Phrase(etiqueta, FONT_SUBTITLE));
        celdaEtiqueta.setBorder(Rectangle.NO_BORDER);
        celdaEtiqueta.setPadding(5);
        tabla.addCell(celdaEtiqueta);

        PdfPCell celdaValor = new PdfPCell(new Phrase(valor != null ? valor : "N/A", FONT_NORMAL));
        celdaValor.setBorder(Rectangle.NO_BORDER);
        celdaValor.setPadding(5);
        tabla.addCell(celdaValor);
    }

    /**
     * Genera la tabla con todos los productos de la venta
     */
    private static void agregarTablaProductos(Document documento, List<Map<String, Object>> detalles) throws DocumentException {
        Paragraph tituloProductos = new Paragraph("DETALLE DE PRODUCTOS", FONT_SUBTITLE);
        documento.add(tituloProductos);

        documento.add(new Paragraph(" "));

        // Tabla de 5 columnas
        PdfPTable tablaProductos = new PdfPTable(5);
        tablaProductos.setWidthPercentage(100);
        tablaProductos.setWidths(new float[]{1.5f, 3f, 1.2f, 1.5f, 1.5f});

        // Encabezados
        String[] encabezados = {"Código", "Descripción", "Cant.", "Precio Unit.", "Total"};
        for (String encabezado : encabezados) {
            PdfPCell celda = new PdfPCell(new Phrase(encabezado, FONT_HEADER_TABLE));
            celda.setBackgroundColor(new BaseColor(70, 130, 180));
            celda.setHorizontalAlignment(Element.ALIGN_CENTER);
            celda.setPadding(8);
            tablaProductos.addCell(celda);
        }

        // Filas con datos de cada producto en el carrito
        for (Map<String, Object> item : detalles) {
            DetalleVenta detalle = (DetalleVenta) item.get("detalle");
            Producto producto = (Producto) item.get("producto");

            // Código
            PdfPCell celdaCodigo = new PdfPCell(new Phrase(producto.getCodigo(), FONT_SMALL));
            celdaCodigo.setPadding(6);
            tablaProductos.addCell(celdaCodigo);

            // Nombre del producto
            PdfPCell celdaNombre = new PdfPCell(new Phrase(producto.getNombre(), FONT_SMALL));
            celdaNombre.setPadding(6);
            tablaProductos.addCell(celdaNombre);

            // Cantidad
            PdfPCell celdaCantidad = new PdfPCell(new Phrase(String.valueOf(detalle.getCantidad()), FONT_SMALL));
            celdaCantidad.setHorizontalAlignment(Element.ALIGN_CENTER);
            celdaCantidad.setPadding(6);
            tablaProductos.addCell(celdaCantidad);

            // Precio unitario
            PdfPCell celdaPrecio = new PdfPCell(new Phrase(String.format("S/ %.2f", detalle.getPrecioUnitario()), FONT_SMALL));
            celdaPrecio.setHorizontalAlignment(Element.ALIGN_RIGHT);
            celdaPrecio.setPadding(6);
            tablaProductos.addCell(celdaPrecio);

            // Total por fila (cantidad × precio)
            PdfPCell celdaTotal = new PdfPCell(new Phrase(String.format("S/ %.2f", detalle.getTotalLinea()), FONT_SMALL));
            celdaTotal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            celdaTotal.setPadding(6);
            tablaProductos.addCell(celdaTotal);
        }

        documento.add(tablaProductos);
    }

    /**
     * Inserta la tabla con el subtotal, IGV y total final
     */
    private static void agregarTotales(Document documento, Venta venta) throws DocumentException {
        PdfPTable tablaTotales = new PdfPTable(2);
        tablaTotales.setWidthPercentage(40);
        tablaTotales.setHorizontalAlignment(Element.ALIGN_RIGHT);
        tablaTotales.setWidths(new float[]{2, 1});

        agregarCeldaTotal(tablaTotales, "Subtotal:", String.format("S/ %.2f", venta.getSubtotal()));
        agregarCeldaTotal(tablaTotales, "IGV (18%):", String.format("S/ %.2f", venta.getImpuesto()));

        // Total general resaltado
        PdfPCell celdaTotalLabel = new PdfPCell(new Phrase("TOTAL:", FONT_SUBTITLE));
        celdaTotalLabel.setBorder(Rectangle.NO_BORDER);
        celdaTotalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
        celdaTotalLabel.setPadding(5);
        celdaTotalLabel.setBackgroundColor(new BaseColor(240, 240, 240));
        tablaTotales.addCell(celdaTotalLabel);

        PdfPCell celdaTotalValor = new PdfPCell(new Phrase(String.format("S/ %.2f", venta.getTotal()), FONT_SUBTITLE));
        celdaTotalValor.setBorder(Rectangle.NO_BORDER);
        celdaTotalValor.setHorizontalAlignment(Element.ALIGN_RIGHT);
        celdaTotalValor.setPadding(5);
        celdaTotalValor.setBackgroundColor(new BaseColor(240, 240, 240));
        tablaTotales.addCell(celdaTotalValor);

        documento.add(tablaTotales);
    }

    /**
     * Inserta una celda de totales (subtotal o IGV)
     */
    private static void agregarCeldaTotal(PdfPTable tabla, String etiqueta, String valor) {
        PdfPCell celdaEtiqueta = new PdfPCell(new Phrase(etiqueta, FONT_NORMAL));
        celdaEtiqueta.setBorder(Rectangle.NO_BORDER);
        celdaEtiqueta.setHorizontalAlignment(Element.ALIGN_RIGHT);
        celdaEtiqueta.setPadding(5);
        tabla.addCell(celdaEtiqueta);

        PdfPCell celdaValor = new PdfPCell(new Phrase(valor, FONT_NORMAL));
        celdaValor.setBorder(Rectangle.NO_BORDER);
        celdaValor.setHorizontalAlignment(Element.ALIGN_RIGHT);
        celdaValor.setPadding(5);
        tabla.addCell(celdaValor);
    }

    /**
     * Agrega un mensaje final con fecha y agradecimiento
     */
    private static void agregarPiePagina(Document documento) throws DocumentException {
        LineSeparator linea = new LineSeparator();
        linea.setLineColor(BaseColor.GRAY);
        documento.add(new Chunk(linea));

        documento.add(new Paragraph(" "));

        Paragraph pie = new Paragraph();
        pie.setAlignment(Element.ALIGN_CENTER);
        pie.add(new Chunk("Gracias por su compra\n", FONT_NORMAL));
        pie.add(new Chunk("Fecha de emisión: " +
                new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()), FONT_SMALL));

        documento.add(pie);
    }
}
