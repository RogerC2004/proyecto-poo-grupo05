package clases;

/**
 * Clase abstracta para cada línea de un pedido.
 * Hijas: DetallePrenda, DetalleServicio, DetallePaquete.
 * El pedido trabaja con un arreglo de DetallePedido y llama a los mismos
 * métodos sin saber de qué tipo es cada línea (polimorfismo).
 */
public abstract class DetallePedido {

    protected int cantidad;

    public DetallePedido(int cantidad) {
        this.cantidad = cantidad;
    }

    public abstract String getConcepto();
    public abstract double getPrecioUnitario();
    public abstract int getCantidadPrendas();     // prendas a fabricar
    public abstract double getCostoProduccion();  // costo total de la línea
    public abstract String getCategoria();        // para el reporte de ingresos

    public double getSubtotal() {
        return getPrecioUnitario() * cantidad;
    }

    // Por defecto una línea no consume tela ni insumos (las hijas lo sobrescriben)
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
