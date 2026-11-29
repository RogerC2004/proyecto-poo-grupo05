package clases;

/**
 * Insumos o avíos: botones, cierres, etiquetas, hilos.
 */
public class Insumo implements Identificable {

    private String codigo;
    private String nombre;
    private int stock;
    private int stockMinimo;

    public Insumo(String codigo, String nombre, int stock, int stockMinimo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
    }

    public boolean estaBajoMinimo() {
        return stock < stockMinimo;
    }

    @Override
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getStock() { return stock; }
    public int getStockMinimo() { return stockMinimo; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setStock(int stock) { this.stock = stock; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
