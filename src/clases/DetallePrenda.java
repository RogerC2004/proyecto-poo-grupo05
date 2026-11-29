package clases;

public class DetallePrenda extends DetallePedido {

    private Prenda prenda;
    private Tela tela;   // tela concreta (tipo + color)
    private int talla;   // índice en Prenda.TALLAS

    public DetallePrenda(Prenda prenda, Tela tela, int talla, int cantidad) {
        super(cantidad);
        this.prenda = prenda;
        this.tela = tela;
        this.talla = talla;
    }

    @Override
    public String getConcepto() {
        return prenda.getNombre() + " " + tela.getColor() + " T." + Prenda.TALLAS[talla];
    }

    @Override
    public double getPrecioUnitario() {
        return prenda.getPrecioVenta();
    }

    @Override
    public int getCantidadPrendas() {
        return cantidad;
    }

    @Override
    public double getCostoProduccion() {
        return prenda.calcularCostoProduccion(talla, tela.getCostoMetro()) * cantidad;
    }

    @Override
    public String getCategoria() {
        return prenda.getTipo();
    }

    @Override
    public double metrosDeTela(Tela t) {
        if (t == tela) {
            return prenda.getConsumo(talla) * cantidad;
        }
        return 0;
    }

    @Override
    public int unidadesDeInsumo(Insumo i) {
        if (i.getCodigo().equals(prenda.getCodigoInsumo())) {
            return prenda.getCantidadInsumo() * cantidad;
        }
        return 0;
    }

    public Prenda getPrenda() { return prenda; }
    public Tela getTela() { return tela; }
    public int getTalla() { return talla; }
}
