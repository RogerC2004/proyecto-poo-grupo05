package clases;

public class Jean extends Prenda {

    private double costoLavado;

    public Jean(String codigo, String nombre, String tipoTela, double[] consumo,
                int tiempoConfeccion, double precioVenta, double costoCostura,
                double costoLavado, String codigoInsumo, int cantidadInsumo, String estado) {
        super(codigo, nombre, tipoTela, consumo, tiempoConfeccion, precioVenta,
              costoCostura, codigoInsumo, cantidadInsumo, estado);
        this.costoLavado = costoLavado;
    }

    // Jean = tela + costura + proceso de lavado
    @Override
    public double calcularCostoProduccion(int talla, double costoMetroTela) {
        return costoTela(talla, costoMetroTela) + costoCostura + costoLavado;
    }

    @Override
    public String getTipo() {
        return "Jean";
    }

    public double getCostoLavado() {
        return costoLavado;
    }
}
