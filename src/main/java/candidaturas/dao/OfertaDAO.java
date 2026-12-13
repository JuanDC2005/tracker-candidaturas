package candidaturas.dao;

import candidaturas.bd.HibernateUtil;
import candidaturas.modelo.Oferta;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Operaciones CRUD de las ofertas usando Hibernate y consultas HQL.
 * Si falla la base de datos los metodos lanzan una PersistenceException.
 */
public class OfertaDAO {

    /**
     * Devuelve todas las ofertas con su empresa.
     *
     * @return lista de ofertas
     */
    public List<Oferta> listar() {
        return filtrar(null, null, null, null, null, null);
    }

    /**
     * Filtra las ofertas. Los parametros que lleguen a null no se tienen en cuenta,
     * asi se pueden combinar como se quiera.
     *
     * @param texto      texto que debe aparecer en el titulo
     * @param idEmpresa  id de la empresa
     * @param estado     estado de la oferta
     * @param salarioMin salario minimo
     * @param desde      fecha de postulacion minima
     * @param hasta      fecha de postulacion maxima
     * @return lista de ofertas que cumplen los filtros, de la mas reciente a la mas antigua
     */
    public List<Oferta> filtrar(String texto, Integer idEmpresa, String estado, Double salarioMin,
                                LocalDate desde, LocalDate hasta) {
        // join fetch trae la empresa en la misma consulta
        StringBuilder hql = new StringBuilder("from Oferta o join fetch o.empresa where 1 = 1");
        Map<String, Object> parametros = new HashMap<>();

        if (texto != null && !texto.isBlank()) {
            hql.append(" and lower(o.titulo) like :texto");
            parametros.put("texto", "%" + texto.toLowerCase() + "%");
        }
        if (idEmpresa != null) {
            hql.append(" and o.empresa.id = :idEmpresa");
            parametros.put("idEmpresa", idEmpresa);
        }
        if (estado != null && !estado.isBlank()) {
            hql.append(" and o.estado = :estado");
            parametros.put("estado", estado);
        }
        if (salarioMin != null) {
            hql.append(" and o.salario >= :salarioMin");
            parametros.put("salarioMin", salarioMin);
        }
        if (desde != null) {
            hql.append(" and o.fechaPostulacion >= :desde");
            parametros.put("desde", desde);
        }
        if (hasta != null) {
            hql.append(" and o.fechaPostulacion <= :hasta");
            parametros.put("hasta", hasta);
        }
        hql.append(" order by o.fechaPostulacion desc");

        return sessionFactory().fromSession(session -> {
            Query<Oferta> consulta = session.createQuery(hql.toString(), Oferta.class);
            parametros.forEach(consulta::setParameter);
            return consulta.getResultList();
        });
    }

    /**
     * Busca una oferta por su id.
     *
     * @param id id de la oferta
     * @return la oferta o null si no existe
     */
    public Oferta buscarPorId(int id) {
        return sessionFactory().fromSession(session -> session.find(Oferta.class, id));
    }

    /**
     * Inserta una oferta nueva. Hibernate le asigna el id generado.
     *
     * @param oferta oferta a insertar (debe tener empresa)
     */
    public void insertar(Oferta oferta) {
        sessionFactory().inTransaction(session -> session.persist(oferta));
    }

    /**
     * Actualiza todos los campos de una oferta.
     *
     * @param oferta oferta con los datos nuevos
     */
    public void actualizar(Oferta oferta) {
        sessionFactory().inTransaction(session -> session.merge(oferta));
    }

    /**
     * Cambia solo el estado de una oferta. No hace falta llamar a merge:
     * al hacer commit Hibernate detecta el cambio y lanza el UPDATE.
     *
     * @param id     id de la oferta
     * @param estado estado nuevo
     */
    public void cambiarEstado(int id, String estado) {
        sessionFactory().inTransaction(session -> {
            Oferta oferta = session.find(Oferta.class, id);
            if (oferta != null) {
                oferta.setEstado(estado);
            }
        });
    }

    /**
     * Borra una oferta. Sus entrevistas y sus notas se borran con ella por el cascade.
     *
     * @param id id de la oferta
     */
    public void borrar(int id) {
        sessionFactory().inTransaction(session -> {
            Oferta oferta = session.find(Oferta.class, id);
            if (oferta != null) {
                session.remove(oferta);
            }
        });
    }

    private SessionFactory sessionFactory() {
        return HibernateUtil.getSessionFactory();
    }
}
