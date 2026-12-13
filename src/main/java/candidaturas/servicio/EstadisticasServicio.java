package candidaturas.servicio;

import candidaturas.dao.EstadisticasDAO;
import candidaturas.modelo.ResumenEstado;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Calcula las estadisticas a partir de los datos que devuelve el DAO.
 */
public class EstadisticasServicio {

    private static final List<String> ESTADOS = List.of("pendiente", "entrevista", "rechazado", "aceptado");

    private final EstadisticasDAO estadisticasDAO;

    public EstadisticasServicio() {
        this(new EstadisticasDAO());
    }

    /**
     * Permite pasar otro DAO, por ejemplo uno simulado en las pruebas.
     *
     * @param estadisticasDAO DAO del que se sacan los datos
     */
    public EstadisticasServicio(EstadisticasDAO estadisticasDAO) {
        this.estadisticasDAO = estadisticasDAO;
    }

    /**
     * Numero de ofertas de cada empresa.
     *
     * @return mapa con el nombre de la empresa y sus ofertas
     */
    public Map<String, Long> ofertasPorEmpresa() {
        return estadisticasDAO.ofertasPorEmpresa();
    }

    /**
     * Numero de ofertas de cada mes.
     *
     * @return mapa con el mes (MM/yyyy) y sus ofertas
     */
    public Map<String, Long> ofertasPorMes() {
        return estadisticasDAO.ofertasPorMes();
    }

    /**
     * Total y porcentaje de ofertas de cada estado. Salen siempre los cuatro
     * estados, aunque alguno tenga 0. El porcentaje de exito es el de "aceptado".
     *
     * @return lista con un resumen por estado
     */
    public List<ResumenEstado> resumenPorEstado() {
        Map<String, Long> porEstado = estadisticasDAO.ofertasPorEstado();
        long total = porEstado.values().stream().mapToLong(Long::longValue).sum();

        List<ResumenEstado> resumen = new ArrayList<>();
        for (String estado : ESTADOS) {
            long cantidad = porEstado.getOrDefault(estado, 0L);
            resumen.add(new ResumenEstado(estado, cantidad, calcularPorcentaje(cantidad, total)));
        }
        return resumen;
    }

    private double calcularPorcentaje(long parte, long total) {
        // Sin ofertas no se puede dividir entre 0
        return total == 0 ? 0 : parte * 100.0 / total;
    }
}
