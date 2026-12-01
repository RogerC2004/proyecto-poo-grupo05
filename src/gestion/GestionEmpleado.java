package gestion;

import clases.Empleado;
import clases.Identificable;

public class GestionEmpleado extends GestionBase {

    public GestionEmpleado() {
        super(50);
    }

    public Empleado get(int i) {
        return (Empleado) datos[i];
    }

    public Empleado buscarPorUsuario(String usuario) {
        for (int i = 0; i < total; i++) {
            if (get(i).getUsuario().equalsIgnoreCase(usuario)) {
                return get(i);
            }
        }
        return null;
    }

    // Sobrescribe registrar para validar también que el usuario no se repita
    @Override
    public String registrar(Identificable obj) {
        Empleado e = (Empleado) obj;
        if (buscar(e.getDocumento()) != null) {
            return "Ya existe un empleado con el DNI " + e.getDocumento() + ".";
        }
        if (buscarPorUsuario(e.getUsuario()) != null) {
            return "El usuario '" + e.getUsuario() + "' ya está en uso.";
        }
        return super.registrar(obj);
    }

    @Override
    public String actualizar(Identificable obj) {
        Empleado e = (Empleado) obj;
        Empleado otro = buscarPorUsuario(e.getUsuario());
        if (otro != null && !otro.getDocumento().equals(e.getDocumento())) {
            return "El usuario '" + e.getUsuario() + "' ya pertenece a otro empleado.";
        }
        return super.actualizar(obj);
    }

    // RF09: devuelve el empleado si las credenciales son correctas, o null
    public Empleado autenticar(String usuario, String contrasena) {
        for (int i = 0; i < total; i++) {
            if (get(i).validarCredenciales(usuario, contrasena)) {
                return get(i);
            }
        }
        return null;
    }
}
