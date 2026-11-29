package clases;

public class Tela implements Identificable {

    private String codigo;
    private String tipo;
    private String color;
    private double metrosStock;
    private double costoMetro;
    private double stockMinimo;

    public Tela(String codigo, String tipo, String color, double metrosStock,
                double costoMetro, double stockMinimo) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.color = color;
        this.metrosStock = metrosStock;
        this.costoMetro = costoMetro;
        this.stockMinimo = stockMinimo;
    }

    public boolean estaBajoMinimo() {
        return metrosStock < stockMinimo;
    }

    public String getDescripcion() {
        return tipo + " color " + color;
    }

    @Override
    public String getCodigo() { return codigo; }
    public String getTipo() { return tipo; }
    public String getColor() { return color; }
    public double getMetrosStock() { return metrosStock; }
    public double getCostoMetro() { return costoMetro; }
    public double getStockMinimo() { return stockMinimo; }

    public void setTipo(String tipo) { this.tipo = tipo; }
    public void setColor(String color) { this.color = color; }
    public void setMetrosStock(double metrosStock) { this.metrosStock = metrosStock; }
    public void setCostoMetro(double costoMetro) { this.costoMetro = costoMetro; }
    public void setStockMinimo(double stockMinimo) { this.stockMinimo = stockMinimo; }
}
