package gestion;

import clases.Identificable;


public abstract class GestionBase {

    protected Identificable[] datos;
    protected int total;

    public GestionBase(int capacidad) {
        datos = new Identificable[capacidad];
        total = 0;
    }

    public Identificable buscar(String codigo) {
        for (int i = 0; i < total; i++) {
            if (datos[i].getCodigo().equalsIgnoreCase(codigo)) {
                return datos[i];
            }
        }
        return null;
    }

    public String registrar(Identificable obj) {
        if (total == datos.length) {
            return "El arreglo está lleno, no se puede registrar.";
        }
        if (buscar(obj.getCodigo()) != null) {
            return "Ya existe un registro con el código " + obj.getCodigo() + ".";
        }
        datos[total] = obj;
        total++;
        return null;
    }

    
    public String actualizar(Identificable obj) {
        for (int i = 0; i < total; i++) {
            if (datos[i].getCodigo().equalsIgnoreCase(obj.getCodigo())) {
                datos[i] = obj;
                return null;
            }
        }
        return "No existe un registro con el código " + obj.getCodigo() + ".";
    }

    public String eliminar(String codigo) {
        for (int i = 0; i < total; i++) {
            if (datos[i].getCodigo().equalsIgnoreCase(codigo)) {
                
                for (int j = i; j < total - 1; j++) {
                    datos[j] = datos[j + 1];
                }
                datos[total - 1] = null;
                total--;
                return null;
            }
        }
        return "No existe un registro con el código " + codigo + ".";
    }

    public int getTotal() {
        return total;
    }
}
