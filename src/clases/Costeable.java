package clases;

/**
 * Interfaz para todo lo que tiene un costo de producción.
 * Cada tipo de prenda la implementa de forma distinta (polimorfismo).
 */
public interface Costeable {
    double calcularCostoProduccion(int talla, double costoMetroTela);
}
