package gestion;

import clases.ServicioAcabado;

public class GestionServicio extends GestionBase {

    public GestionServicio() {
        super(50);
    }

    public ServicioAcabado get(int i) {
        return (ServicioAcabado) datos[i];
    }
}
