package gestion;

import clases.Prenda;

public class GestionPrenda extends GestionBase {

    public GestionPrenda() {
        super(100);
    }

    public Prenda get(int i) {
        return (Prenda) datos[i];
    }
}
