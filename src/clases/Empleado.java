package clases;

public class Empleado extends Persona {

    public static final String ADMINISTRADOR = "Administrador";
    public static final String EJECUTIVO_VENTAS = "Ejecutivo de Ventas";
    public static final String JEFE_PRODUCCION = "Jefe de Producción";
    public static final String[] ROLES = {ADMINISTRADOR, EJECUTIVO_VENTAS, JEFE_PRODUCCION};

    private String apellidos;
    private String usuario;
    private String contrasena;
    private String rol;

    public Empleado(String dni, String nombres, String apellidos,
                    String usuario, String contrasena, String rol) {
        super(dni, nombres);
        this.apellidos = apellidos;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.rol = rol;
    }

    public boolean validarCredenciales(String usuario, String contrasena) {
        return this.usuario.equals(usuario) && this.contrasena.equals(contrasena);
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    @Override
    public String getTipo() {
        return rol;
    }

    public String getApellidos() { return apellidos; }
    public String getUsuario() { return usuario; }
    public String getContrasena() { return contrasena; }
    public String getRol() { return rol; }

    @Override
    public String toString() {
        return getNombreCompleto();
    }
}
