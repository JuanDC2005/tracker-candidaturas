package candidaturas.modelo;

/**
 * Cuantas ofertas hay en un estado y que porcentaje del total son.
 * No es una entidad, solo se usa para la tabla de estadisticas.
 */
public class ResumenEstado {
    private final String estado;
    private final long total;
    private final double porcentaje;

    public ResumenEstado(String estado, long total, double porcentaje) {
        this.estado = estado;
        this.total = total;
        this.porcentaje = porcentaje;
    }

    public String getEstado() { return estado; }
    public long getTotal() { return total; }
    public double getPorcentaje() { return porcentaje; }
}
