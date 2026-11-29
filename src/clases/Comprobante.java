package clases;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Clase abstracta para Boleta y Factura.
 */
public abstract class Comprobante {

    protected String numero;
    protected Pedido pedido;
    protected LocalDate fecha;

    public Comprobante(Pedido pedido) {
        this.pedido = pedido;
        this.fecha = LocalDate.now();
        this.numero = generarNumero();
    }

    protected abstract String generarNumero();   // cada tipo tiene su serie y correlativo
    public abstract String getTipo();
    protected abstract String getDatosCliente(); // la factura muestra RUC y razón social

    public String generarTexto() {
        StringBuilder sb = new StringBuilder();
        String linea = "--------------------------------------------------------------------------\n";
        sb.append("              CONFECCIONES GAMARRA S.A.C. - RUC 20601234567\n");
        sb.append("                  Jr. Gamarra 1234, La Victoria - Lima\n");
        sb.append(linea);
        sb.append(getTipo().toUpperCase()).append(" ELECTRÓNICA N° ").append(numero).append("\n");
        sb.append("Fecha: ").append(fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
          .append("     Pedido N° ").append(pedido.getNumero()).append("\n");
        sb.append(getDatosCliente());
        sb.append(linea);
        sb.append(String.format("%-46s %6s %9s %10s%n", "Concepto", "Cant.", "P.Unit", "Importe"));
        sb.append(linea);
        for (int i = 0; i < pedido.getNumDetalles(); i++) {
            DetallePedido d = pedido.getDetalle(i);
            sb.append(String.format("%-46s %6d %9.2f %10.2f%n",
                    d.getConcepto(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()));
        }
        sb.append(linea);
        sb.append(String.format("%-63s %10.2f%n", "Prendas", pedido.getMontoPrendas()));
        sb.append(String.format("%-63s %10.2f%n", "(-) Descuento cliente " + pedido.getCliente().getTipo(),
                negativo(pedido.getDescuento())));
        sb.append(String.format("%-63s %10.2f%n", "Servicios de acabado", pedido.getMontoServicios()));
        sb.append(String.format("%-63s %10.2f%n", "Paquetes promocionales", pedido.getMontoPaquetes()));
        sb.append(String.format("%-63s %10.2f%n", "SUBTOTAL (valor de venta)", pedido.getValorVenta()));
        sb.append(String.format("%-63s %10.2f%n", "IGV 18%", pedido.getIgv()));
        sb.append(String.format("%-63s %10.2f%n", "TOTAL", pedido.getTotal()));
        sb.append(String.format("%-63s %10.2f%n", "(-) Adelanto pagado", negativo(pedido.getAdelanto())));
        sb.append(String.format("%-63s %10.2f%n", "SALDO A PAGAR", pedido.getSaldo()));
        return sb.toString();
    }

    // Evita que se muestre "-0.00"
    private double negativo(double valor) {
        return valor == 0 ? 0 : -valor;
    }

    public String getNumero() { return numero; }
    public Pedido getPedido() { return pedido; }
    public LocalDate getFecha() { return fecha; }
}
