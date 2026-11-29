package clases;

public class Factura extends Comprobante {

    private static int correlativo = 0;
    private String ruc;
    private String razonSocial;

    public Factura(Pedido pedido, String ruc, String razonSocial) {
        super(pedido);
        this.ruc = ruc;
        this.razonSocial = razonSocial;
    }

    // La factura exige RUC (11 dígitos) y razón social
    public static String validarDatos(String ruc, String razonSocial) {
        if (ruc == null || !ruc.matches("\\d{11}")) {
            return "Para emitir Factura el RUC debe tener 11 dígitos.";
        }
        if (razonSocial == null || razonSocial.trim().isEmpty()) {
            return "Para emitir Factura debe ingresar la razón social.";
        }
        return null;
    }

    @Override
    protected String generarNumero() {
        correlativo++;
        return String.format("F001-%06d", correlativo);
    }

    @Override
    public String getTipo() {
        return "Factura";
    }

    @Override
    protected String getDatosCliente() {
        return "Razón social: " + razonSocial + "\nRUC: " + ruc + "\n"
             + "Dirección: " + pedido.getCliente().getDireccion() + "\n";
    }
}
