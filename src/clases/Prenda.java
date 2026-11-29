package clases;

/**
 * Clase abstracta para los modelos de prenda.
 * Polo, Jean y Casaca heredan de aquí y sobrescriben calcularCostoProduccion().
 */
public abstract class Prenda implements Identificable, Costeable {

    public static final String[] TALLAS = {"S", "M", "L", "XL"};
    public static final String ACTIVO = "Activo";
    public static final String DESCONTINUADO = "Descontinuado";

    protected String codigo;
    protected String nombre;
    protected String tipoTela;        // tela principal (ej. "Jersey Algodón Pima")
    protected double[] consumo;       // metros de tela por talla S, M, L, XL
    protected int tiempoConfeccion;   // minutos por prenda
    protected double precioVenta;
    protected double costoCostura;
    protected String codigoInsumo;    // insumo que usa cada prenda (ej. botón)
    protected int cantidadInsumo;     // unidades de ese insumo por prenda
    protected String estado;

    public Prenda(String codigo, String nombre, String tipoTela, double[] consumo,
                  int tiempoConfeccion, double precioVenta, double costoCostura,
                  String codigoInsumo, int cantidadInsumo, String estado) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.tipoTela = tipoTela;
        this.consumo = consumo;
        this.tiempoConfeccion = tiempoConfeccion;
        this.precioVenta = precioVenta;
        this.costoCostura = costoCostura;
        this.codigoInsumo = codigoInsumo;
        this.cantidadInsumo = cantidadInsumo;
        this.estado = estado;
    }

    // Costo de la tela que usa una prenda de cierta talla
    protected double costoTela(int talla, double costoMetroTela) {
        return consumo[talla] * costoMetroTela;
    }

    public abstract String getTipo();

    public boolean isActivo() {
        return ACTIVO.equals(estado);
    }

    @Override
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getTipoTela() { return tipoTela; }
    public double getConsumo(int talla) { return consumo[talla]; }
    public int getTiempoConfeccion() { return tiempoConfeccion; }
    public double getPrecioVenta() { return precioVenta; }
    public double getCostoCostura() { return costoCostura; }
    public String getCodigoInsumo() { return codigoInsumo; }
    public int getCantidadInsumo() { return cantidadInsumo; }
    public String getEstado() { return estado; }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + getTipo() + ")";
    }
}
