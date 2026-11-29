package clases;

public class ClienteInstitucional extends Cliente {

    public static final double PORCENTAJE = 0.15; // 15%

    public ClienteInstitucional(String documento, String nombres, String telefono,
                                String correo, String direccion) {
        super(documento, nombres, telefono, correo, direccion);
    }

    @Override
    public double calcularDescuento(double montoPrendas, int totalPrendas, boolean tieneLogo) {
        // Precio especial en uniformes con logo (estampado o bordado)
        if (tieneLogo) {
            return montoPrendas * PORCENTAJE;
        }
        return 0;
    }

    @Override
    public String getTipo() {
        return "Institucional";
    }
}
