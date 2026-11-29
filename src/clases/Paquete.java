package clases;

/**
 * Paquete promocional: lista de prendas y servicios con un precio cerrado.
 * Usa arreglos de objetos (composición/agregación).
 */
public class Paquete implements Identificable {

    private String codigo;
    private String nombre;
    private double precioPromocional;
    private Prenda[] prendas = new Prenda[10];
    private int numPrendas = 0;
    private ServicioAcabado[] servicios = new ServicioAcabado[10];
    private int numServicios = 0;

    public Paquete(String codigo, String nombre, double precioPromocional) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioPromocional = precioPromocional;
    }

    public boolean agregarPrenda(Prenda p) {
        if (numPrendas == prendas.length) {
            return false;
        }
        prendas[numPrendas] = p;
        numPrendas++;
        return true;
    }

    public boolean agregarServicio(ServicioAcabado s) {
        if (numServicios == servicios.length) {
            return false;
        }
        servicios[numServicios] = s;
        numServicios++;
        return true;
    }

    public boolean contiene(Identificable obj) {
        for (int i = 0; i < numPrendas; i++) {
            if (prendas[i].getCodigo().equals(obj.getCodigo())) return true;
        }
        for (int i = 0; i < numServicios; i++) {
            if (servicios[i].getCodigo().equals(obj.getCodigo())) return true;
        }
        return false;
    }

    public boolean requiereAcabado() {
        for (int i = 0; i < numServicios; i++) {
            if (servicios[i].isRequiereAcabado()) return true;
        }
        return false;
    }

    // Lo que costaría comprar todo por separado (para comparar con el precio promocional)
    public double getPrecioRegular() {
        double suma = 0;
        for (int i = 0; i < numPrendas; i++) {
            suma += prendas[i].getPrecioVenta();
        }
        for (int i = 0; i < numServicios; i++) {
            suma += servicios[i].getPrecioPorPrenda() * numPrendas;
        }
        return suma;
    }

    public String getContenido() {
        String texto = "";
        for (int i = 0; i < numPrendas; i++) {
            texto += (i > 0 ? ", " : "") + prendas[i].getNombre();
        }
        for (int i = 0; i < numServicios; i++) {
            texto += " + " + servicios[i].getNombre();
        }
        return texto;
    }

    @Override
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public double getPrecioPromocional() { return precioPromocional; }
    public int getNumPrendas() { return numPrendas; }
    public Prenda getPrenda(int i) { return prendas[i]; }
    public int getNumServicios() { return numServicios; }
    public ServicioAcabado getServicio(int i) { return servicios[i]; }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
