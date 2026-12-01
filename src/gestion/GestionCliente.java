package gestion;

import clases.Cliente;

public class GestionCliente extends GestionBase {

    public GestionCliente() {
        super(100);
    }

    public Cliente get(int i) {
        return (Cliente) datos[i];
    }
}
