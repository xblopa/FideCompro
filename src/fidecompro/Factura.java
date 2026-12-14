package fidecompro;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;

public class Factura implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int contadorFacturas = 1000;
    
    private int numeroFactura;
    private Cliente cliente;
    private ArrayList<DetalleFactura> detalles;
    private double subtotalGeneral;
    private double impuesto;
    private double total;

    public Factura(Cliente cliente) {
        this.numeroFactura = ++contadorFacturas;
        this.cliente = cliente;
        this.detalles = new ArrayList<>();
        this.subtotalGeneral = 0.0;
        this.impuesto = 0.0;
        this.total = 0.0;
    }

    public boolean agregarDetalle(Producto producto, int cantidad) {
        if (producto.reducirStock(cantidad)) {
            DetalleFactura detalle = new DetalleFactura(producto, cantidad);
            detalles.add(detalle);
            subtotalGeneral += detalle.getSubtotal();
            impuesto = subtotalGeneral * 0.13;
            total = subtotalGeneral + impuesto;
            return true;
        }
        return false;
    }

    public void generarFacturaFisica() {
        String nombreArchivo = "Factura_" + numeroFactura + ".txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(nombreArchivo))) {
            writer.println("==========================================");
            writer.println("          FIDECOMPRO - FACTURA           ");
            writer.println("==========================================");
            writer.println("Nº Factura: " + numeroFactura);
            writer.println("Cliente:    " + cliente.getNombre());
            writer.println("Cédula:     " + cliente.getCedula());
            writer.println("Correo:     " + cliente.getCorreo());
            writer.println("------------------------------------------");
            writer.println("Cant. | Producto             | Subtotal   ");
            writer.println("------------------------------------------");

            for (DetalleFactura df : detalles) {
                writer.printf("%-5d | %-20s | ₡%,.2f%n",
                        df.getCantidad(),
                        df.getProducto().getNombre(),
                        df.getSubtotal());
            }

            writer.println("------------------------------------------");
            writer.printf("Subtotal:  ₡%,.2f%n", subtotalGeneral);
            writer.printf("IVA (13%%): ₡%,.2f%n", impuesto);
            writer.printf("TOTAL:     ₡%,.2f%n", total);
            writer.println("==========================================");
            writer.println("    ¡Gracias por su compra en Fidecompro! ");
            writer.println("==========================================");
        } catch (IOException e) {
            System.err.println("Error al generar archivo: " + e.getMessage());
        }
    }

    public int getNumeroFactura() { return numeroFactura; }
    public double getSubtotalGeneral() { return subtotalGeneral; }
    public double getImpuesto() { return impuesto; }
    public double getTotal() { return total; }
    public ArrayList<DetalleFactura> getDetalles() { return detalles; }
}