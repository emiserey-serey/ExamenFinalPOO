package cl.examenfinal.modelo;

//
//Subclase concreta con atributos propios.*/
public class EnvioPaquete extends OrdenEnvio {
    private String tamano;
    private String proteccion;

    public EnvioPaquete(String codigo, String descripcion, int cantidad, String estado,
                        Remitente remitente, String tamano, String proteccion) {
        super(codigo, descripcion, cantidad, estado, remitente);
        this.tamano = tamano;
        this.proteccion = proteccion;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String v) {
        tamano = v;
    }

    public String getProteccion() {
        return proteccion;
    }

    public void setProteccion(String v) {
        proteccion = v;
    }

    @Override
    public String getTipo() {
        return "PAQUETE";
    }

    @Override
    public String getDetalle() {
        return tamano + " - " + proteccion;
    }

    //Regla de negocio: cantidad x ($2.000 pequeño o $3.500 mediano + $500 si es reforzada)./
    @Override
    public double calcularValor() {
        int base = "PEQUENO".equals(tamano) ? 2000 : 3500;
        int extra = "REFORZADA".equals(proteccion) ? 500 : 0;
        return getCantidad() * (base + extra);}
}

