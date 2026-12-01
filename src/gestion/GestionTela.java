package gestion;

import clases.Tela;

public class GestionTela extends GestionBase {

    public GestionTela() {
        super(100);
    }

    public Tela get(int i) {
        return (Tela) datos[i];
    }

    public Tela buscarPorTipoColor(String tipo, String color) {
        for (int i = 0; i < total; i++) {
            if (get(i).getTipo().equalsIgnoreCase(tipo) && get(i).getColor().equalsIgnoreCase(color)) {
                return get(i);
            }
        }
        return null;
    }

    // Costo por metro de referencia de un tipo de tela (la primera que encuentre)
    public double costoMetroDeTipo(String tipo) {
        for (int i = 0; i < total; i++) {
            if (get(i).getTipo().equalsIgnoreCase(tipo)) {
                return get(i).getCostoMetro();
            }
        }
        return 0;
    }

    // Lista de tipos de tela sin repetir (para los combos)
    public String[] getTipos() {
        String[] lista = new String[total];
        int n = 0;
        for (int i = 0; i < total; i++) {
            if (!existe(lista, n, get(i).getTipo())) {
                lista[n] = get(i).getTipo();
                n++;
            }
        }
        return recortar(lista, n);
    }

    // Lista de colores sin repetir
    public String[] getColores() {
        String[] lista = new String[total];
        int n = 0;
        for (int i = 0; i < total; i++) {
            if (!existe(lista, n, get(i).getColor())) {
                lista[n] = get(i).getColor();
                n++;
            }
        }
        return recortar(lista, n);
    }

    private boolean existe(String[] lista, int n, String valor) {
        for (int i = 0; i < n; i++) {
            if (lista[i].equalsIgnoreCase(valor)) return true;
        }
        return false;
    }

    private String[] recortar(String[] lista, int n) {
        String[] resultado = new String[n];
        for (int i = 0; i < n; i++) {
            resultado[i] = lista[i];
        }
        return resultado;
    }
}
