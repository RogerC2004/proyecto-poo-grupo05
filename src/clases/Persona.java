package clases;


public abstract class Persona implements Identificable {

    protected String documento;
    protected String nombres;

    public Persona(String documento, String nombres) {
        this.documento = documento;
        this.nombres = nombres;
    }

    @Override
    public String getCodigo() {
        return documento;
    }

    public String getDocumento() {
        return documento;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

   
    public abstract String getTipo();
}
