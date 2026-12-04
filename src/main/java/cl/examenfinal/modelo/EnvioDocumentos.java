package cl.examenfinal.modelo;

//Subclase concreta con atributos propios.*/
public class EnvioDocumentos extends OrdenEnvio {
    private int kilometros;
    private String prioridad;

    public EnvioDocumentos(String codigo, String descripcion, int cantidad, String estado,
                           Remitente remitente, int kilometros, String prioridad) {
        super(codigo, descripcion, cantidad, estado, remitente);
        this.kilometros = kilometros;
        this.prioridad = prioridad;
    }

    public int getKilometros() {
        return kilometros;
    }

    public void setKilometros(int v) {
        kilometros = v;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String v) {
        prioridad = v;
    }

    @Override
    public String getTipo() {
        return "DOCUMENTO";
    }

    @Override
    public String getDetalle() {
        return kilometros + " km - " + prioridad;
    }

    //Regla de negocio: cantidad x km x $50 (normal) o $150 (urgente)./
    @Override
    public double calcularValor() {
        int tarifa = "URGENTE".equals(prioridad) ? 150 : 50;
        return getCantidad() * kilometros * tarifa;}
}
