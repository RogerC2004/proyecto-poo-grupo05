package clases;

/**
 * Servicios de acabado: estampado, bordado de logo, empaque personalizado.
 */
public class ServicioAcabado implements Identificable {

    private String codigo;
    private String nombre;
    private double precioPorPrenda;
    private double costoPorPrenda;
    private boolean requiereAcabado; // true si es estampado o bordado (etapa "En Acabado")

    public ServicioAcabado(String codigo, String nombre, double precioPorPrenda,
                           double costoPorPrenda, boolean requiereAcabado) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioPorPrenda = precioPorPrenda;
        this.costoPorPrenda = costoPorPrenda;
        this.requiereAcabado = requiereAcabado;
    }

    @Override
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public double getPrecioPorPrenda() { return precioPorPrenda; }
    public double getCostoPorPrenda() { return costoPorPrenda; }
    public boolean isRequiereAcabado() { return requiereAcabado; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setPrecioPorPrenda(double precio) { this.precioPorPrenda = precio; }
    public void setCostoPorPrenda(double costo) { this.costoPorPrenda = costo; }
    public void setRequiereAcabado(boolean requiere) { this.requiereAcabado = requiere; }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
