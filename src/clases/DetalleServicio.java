package clases;

public class DetalleServicio extends DetallePedido {

    private ServicioAcabado servicio;

    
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
        return 0; 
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
