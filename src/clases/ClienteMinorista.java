package clases;

public class ClienteMinorista extends Cliente {

    public ClienteMinorista(String documento, String nombres, String telefono,
                            String correo, String direccion) {
        super(documento, nombres, telefono, correo, direccion);
    }

    @Override
    public double calcularDescuento(double montoPrendas, int totalPrendas, boolean tieneLogo) {
        return 0; // el minorista no tiene descuento
    }

    @Override
    public String getTipo() {
        return "Minorista";
    }
}
