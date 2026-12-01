package gestion;

import clases.Paquete;

public class GestionPaquete extends GestionBase {

    public GestionPaquete() {
        super(50);
    }

    public Paquete get(int i) {
        return (Paquete) datos[i];
    }
}
