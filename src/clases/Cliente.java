package clases;

/**
 * Clase abstracta: no se crean "Clientes" sueltos, sino Minorista,
 * Mayorista o Institucional. Cada uno implementa calcularDescuento().
 */
public abstract class Cliente extends Persona implements Descontable {

    protected String telefono;
    protected String correo;
    protected String direccion;

    public Cliente(String documento, String nombres, String telefono,
                   String correo, String direccion) {
        super(documento, nombres);
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
    }

    public String getTipoDocumento() {
        return documento.length() == 11 ? "RUC" : "DNI";
    }

    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public String getDireccion() { return direccion; }

    @Override
    public String toString() {
        return documento + " - " + nombres + " (" + getTipo() + ")";
    }
}
