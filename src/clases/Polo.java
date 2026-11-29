package clases;

public class Polo extends Prenda {

    public Polo(String codigo, String nombre, String tipoTela, double[] consumo,
                int tiempoConfeccion, double precioVenta, double costoCostura,
                String codigoInsumo, int cantidadInsumo, String estado) {
        super(codigo, nombre, tipoTela, consumo, tiempoConfeccion, precioVenta,
              costoCostura, codigoInsumo, cantidadInsumo, estado);
    }

    // Polo = tela + costura
    @Override
    public double calcularCostoProduccion(int talla, double costoMetroTela) {
        return costoTela(talla, costoMetroTela) + costoCostura;
    }

    @Override
    public String getTipo() {
        return "Polo";
    }
}
