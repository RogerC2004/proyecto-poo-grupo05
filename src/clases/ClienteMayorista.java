package clases;

public class ClienteMayorista extends Cliente {

    public static final int PRENDAS_PARA_DESCUENTO = 200;
    public static final double PORCENTAJE = 0.10; // 10%

    public ClienteMayorista(String documento, String nombres, String telefono,
                            String correo, String direccion) {
        super(documento, nombres, telefono, correo, direccion);
    }

    @Override
    public double calcularDescuento(double montoPrendas, int totalPrendas, boolean tieneLogo) {
        // Descuento por volumen a partir de 200 prendas
        if (totalPrendas >= PRENDAS_PARA_DESCUENTO) {
            return montoPrendas * PORCENTAJE;
        }
        return 0;
    }

    @Override
    public String getTipo() {
        return "Mayorista";
    }
}
