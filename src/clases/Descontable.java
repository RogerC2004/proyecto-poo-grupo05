package clases;

/**
 * Interfaz para los clientes: cada tipo de cliente calcula su descuento
 * de forma distinta (polimorfismo).
 */
public interface Descontable {
    double calcularDescuento(double montoPrendas, int totalPrendas, boolean tieneLogo);
}
