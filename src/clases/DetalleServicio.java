package clases;

public class DetalleServicio extends DetallePedido {

    private ServicioAcabado servicio;

    // cantidad = número de prendas a las que se aplica el servicio
    public DetalleServicio(ServicioAcabado servicio, int cantidad) {
        super(cantidad);
        this.servicio = servicio;
    }

    @Override
    public String getConcepto() {
        return "Servicio: " + servicio.getNombre();
    }

    @Override
    public double getPrecioUnitario() {
        return servicio.getPrecioPorPrenda();
    }

    @Override
    public int getCantidadPrendas() {
        return 0; // un servicio no agrega prendas nuevas
    }

    @Override
    public double getCostoProduccion() {
        return servicio.getCostoPorPrenda() * cantidad;
    }

    @Override
    public String getCategoria() {
        return "Servicios de acabado";
    }

    @Override
    public boolean requiereAcabado() {
        return servicio.isRequiereAcabado();
    }
}
