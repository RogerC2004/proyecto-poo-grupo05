package clases;

/**
 * Interfaz que implementan todas las entidades que se guardan en un arreglo.
 * Permite buscar cualquier objeto por su código (DNI, RUC, código de tela, etc.).
 */
public interface Identificable {
    String getCodigo();
}
