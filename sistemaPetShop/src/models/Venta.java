package models;

/*
 * Esta clase representa la tabla "ventas" de tu base de datos.
 * Cada atributo aquí es una columna de la tabla.
 * Esta clase se usa para transportar la información de una venta
 * entre las capas del proyecto (DAO - lógica - interfaz).
 */
public class Venta {

    private int id;                // ID único de la venta (PRIMARY KEY en la BD)
    private Integer clienteId;     // ID del cliente que hizo la compra (FK hacia tabla clientes)
    private String usuario;        // Usuario del sistema que registró la venta
    private String fecha;          // Fecha y hora en que se realizó la venta
    private double subtotal;       // Precio total sin impuesto
    private double impuesto;       // Impuesto calculado (IGV, por ejemplo)
    private double total;          // Precio final de la venta
    private String metodoPago;     // Método de pago (efectivo, tarjeta, Yape...)
    private String numeroFactura;  // Código o número de comprobante emitido

    // Constructor vacío: necesario para librerías/uso básico
    public Venta() {}

    // Constructor completo para crear una venta con todos sus datos
    public Venta(int id, Integer clienteId, String usuario, String fecha,
                 double subtotal, double impuesto, double total,
                 String metodoPago, String numeroFactura) {
        this.id = id;
        this.clienteId = clienteId;
        this.usuario = usuario;
        this.fecha = fecha;
        this.subtotal = subtotal;
        this.impuesto = impuesto;
        this.total = total;
        this.metodoPago = metodoPago;
        this.numeroFactura = numeroFactura;
    }

    // Métodos GET y SET → permiten obtener y modificar los valores

    public int getId() { return id; }                 // Devuelve el ID de la venta
    public void setId(int id) { this.id = id; }       // Modifica el ID

    public Integer getClienteId() { return clienteId; }   // Obtiene el cliente asociado
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }

    public String getUsuario() { return usuario; }     // Usuario que realizó la venta
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public String getFecha() { return fecha; }         // Fecha de registro
    public void setFecha(String fecha) { this.fecha = fecha; }

    public double getSubtotal() { return subtotal; }   // Total sin impuestos
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getImpuesto() { return impuesto; }   // Impuesto de la venta
    public void setImpuesto(double impuesto) { this.impuesto = impuesto; }

    public double getTotal() { return total; }         // Total final
    public void setTotal(double total) { this.total = total; }

    public String getMetodoPago() { return metodoPago; }  // Tipo de pago
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public String getNumeroFactura() { return numeroFactura; }  // Código de comprobante
    public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }

}
