package candidaturas.dao;

import candidaturas.bd.HibernateUtil;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Consultas HQL con GROUP BY para las estadisticas.
 * Devuelven un LinkedHashMap para mantener el orden de la consulta.
 * Si falla la base de datos los metodos lanzan una PersistenceException.
 */
public class EstadisticasDAO {

    /**
     * Numero de ofertas de cada empresa, de la que mas tiene a la que menos.
     *
     * @return mapa con el nombre de la empresa y sus ofertas
     */
    public Map<String, Long> ofertasPorEmpresa() {
        return contar("select o.empresa.nombre, count(o) from Oferta o " +
                "group by o.empresa.nombre order by count(o) desc, o.empresa.nombre");
    }

    /**
     * Numero de ofertas en cada estado. Los estados sin ofertas no aparecen.
     *
     * @return mapa con el estado y sus ofertas
     */
    public Map<String, Long> ofertasPorEstado() {
        return contar("select o.estado, count(o) from Oferta o group by o.estado");
    }

    /**
     * Numero de ofertas de cada mes de postulacion, en orden cronologico.
     * Las ofertas sin fecha no se cuentan.
     *
     * @return mapa con el mes (MM/yyyy) y sus ofertas
     */
    public Map<String, Long> ofertasPorMes() {
        String hql = "select year(o.fechaPostulacion), month(o.fechaPostulacion), count(o) from Oferta o " +
                "where o.fechaPostulacion is not null " +
                "group by year(o.fechaPostulacion), month(o.fechaPostulacion) " +
                "order by year(o.fechaPostulacion), month(o.fechaPostulacion)";
        return HibernateUtil.getSessionFactory().fromSession(session -> {
            Map<String, Long> resultado = new LinkedHashMap<>();
            for (Object[] fila : session.createQuery(hql, Object[].class).getResultList()) {
                resultado.put(String.format("%02d/%d", fila[1], fila[0]), (Long) fila[2]);
            }
            return resultado;
        });
    }

    /**
     * Ejecuta una consulta que devuelve un texto y un numero por fila.
     */
    private Map<String, Long> contar(String hql) {
        return HibernateUtil.getSessionFactory().fromSession(session -> {
            Map<String, Long> resultado = new LinkedHashMap<>();
            for (Object[] fila : session.createQuery(hql, Object[].class).getResultList()) {
                resultado.put((String) fila[0], (Long) fila[1]);
            }
            return resultado;
        });
    }
}
