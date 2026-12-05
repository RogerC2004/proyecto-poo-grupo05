package clases;


public abstract class DetallePedido {

    protected int cantidad;

    public DetallePedido(int cantidad) {
        this.cantidad = cantidad;
    }

    public abstract String getConcepto();
    public abstract double getPrecioUnitario();
    public abstract int getCantidadPrendas();     
    public abstract double getCostoProduccion();  
    public abstract String getCategoria();        

    public double getSubtotal() {
        return getPrecioUnitario() * cantidad;
    }

    
    public double metrosDeTela(Tela tela) {
        return 0;
    }

    public int unidadesDeInsumo(Insumo insumo) {
        return 0;
    }

    public boolean requiereAcabado() {
        return false;
    }

    public int getCantidad() {
        return cantidad;
    }
}
