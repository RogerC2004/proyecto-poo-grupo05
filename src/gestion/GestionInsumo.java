package gestion;

import clases.Insumo;

public class GestionInsumo extends GestionBase {

    public GestionInsumo() {
        super(100);
    }

    public Insumo get(int i) {
        return (Insumo) datos[i];
    }
}
