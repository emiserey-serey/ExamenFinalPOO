package cl.examenfinal.modelo;

/**

 Clase abstracta: atributos comunes y polimorfismo.*/
public abstract class OrdenEnvio implements Resumible {
    private String codigo;
    private String descripcion;
    private int cantidad;
    private String estado;
    private Remitente remitente;

    protected OrdenEnvio(String codigo, String descripcion, int cantidad,
                         String estado, Remitente remitente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.estado = estado;
        this.remitente = remitente;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String v) {
        codigo = v;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String v) {
        descripcion = v;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int v) {
        cantidad = v;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String v) {
        estado = v;
    }

    public Remitente getRemitente() {
        return remitente;
    }

    public void setRemitente(Remitente v) {
        remitente = v;
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public abstract double calcularValor();

    @Override
    public String obtenerResumen() {
        return codigo + " | " + getTipo() + " | " + descripcion + " | $" + calcularValor();
    }
}