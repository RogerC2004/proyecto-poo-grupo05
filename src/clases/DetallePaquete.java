package clases;

public class DetallePaquete extends DetallePedido {

    private Paquete paquete;
    private Tela[] telas;   // la tela de cada prenda del paquete (mismo orden)
    private int talla;
    private String color;

    // cantidad = número de paquetes (kits)
    public DetallePaquete(Paquete paquete, Tela[] telas, int talla, String color, int cantidad) {
        super(cantidad);
        this.paquete = paquete;
        this.telas = telas;
        this.talla = talla;
        this.color = color;
    }

    @Override
    public String getConcepto() {
        return "Paquete: " + paquete.getNombre() + " " + color + " T." + Prenda.TALLAS[talla];
    }

    @Override
    public double getPrecioUnitario() {
        return paquete.getPrecioPromocional(); // se respeta el precio cerrado
    }

    @Override
    public int getCantidadPrendas() {
        return paquete.getNumPrendas() * cantidad;
    }

    @Override
    public double getCostoProduccion() {
        double costoKit = 0;
        for (int i = 0; i < paquete.getNumPrendas(); i++) {
            costoKit += paquete.getPrenda(i).calcularCostoProduccion(talla, telas[i].getCostoMetro());
        }
        for (int i = 0; i < paquete.getNumServicios(); i++) {
            costoKit += paquete.getServicio(i).getCostoPorPrenda() * paquete.getNumPrendas();
        }
        return costoKit * cantidad;
    }

    @Override
    public String getCategoria() {
        return "Paquetes promocionales";
    }

    @Override
    public double metrosDeTela(Tela t) {
        double metros = 0;
        for (int i = 0; i < paquete.getNumPrendas(); i++) {
            if (telas[i] == t) {
                metros += paquete.getPrenda(i).getConsumo(talla) * cantidad;
            }
        }
        return metros;
    }

    @Override
    public int unidadesDeInsumo(Insumo insumo) {
        int unidades = 0;
        for (int i = 0; i < paquete.getNumPrendas(); i++) {
            Prenda p = paquete.getPrenda(i);
            if (insumo.getCodigo().equals(p.getCodigoInsumo())) {
                unidades += p.getCantidadInsumo() * cantidad;
            }
        }
        return unidades;
    }

    @Override
    public boolean requiereAcabado() {
        return paquete.requiereAcabado();
    }

    public Paquete getPaquete() { return paquete; }
    public Tela getTela(int i) { return telas[i]; }
    public int getTalla() { return talla; }
    public String getColor() { return color; }
}
