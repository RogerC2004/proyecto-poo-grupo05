package clases;

public class Boleta extends Comprobante {

    private static int correlativo = 0;

    public Boleta(Pedido pedido) {
        super(pedido);
    }

    @Override
    protected String generarNumero() {
        correlativo++;
        return String.format("B001-%06d", correlativo);
    }

    @Override
    public String getTipo() {
        return "Boleta";
    }

    @Override
    protected String getDatosCliente() {
        Cliente c = pedido.getCliente();
        return "Cliente: " + c.getNombres() + "\n" + c.getTipoDocumento() + ": " + c.getDocumento() + "\n";
    }
}
