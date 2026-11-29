package clases;

public class Casaca extends Prenda {

    private double costoForro;
    private double costoAvios; // cierres y broches

    public Casaca(String codigo, String nombre, String tipoTela, double[] consumo,
                  int tiempoConfeccion, double precioVenta, double costoCostura,
                  double costoForro, double costoAvios,
                  String codigoInsumo, int cantidadInsumo, String estado) {
        super(codigo, nombre, tipoTela, consumo, tiempoConfeccion, precioVenta,
              costoCostura, codigoInsumo, cantidadInsumo, estado);
        this.costoForro = costoForro;
        this.costoAvios = costoAvios;
    }

    // Casaca = tela + costura + forro + avíos
    @Override
    public double calcularCostoProduccion(int talla, double costoMetroTela) {
        return costoTela(talla, costoMetroTela) + costoCostura + costoForro + costoAvios;
    }

    @Override
    public String getTipo() {
        return "Casaca";
    }

    public double getCostoForro() { return costoForro; }
    public double getCostoAvios() { return costoAvios; }
}
