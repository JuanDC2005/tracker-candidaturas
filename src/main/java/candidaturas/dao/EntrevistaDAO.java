package candidaturas.dao;

import candidaturas.bd.HibernateUtil;
import candidaturas.modelo.Entrevista;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * Operaciones CRUD de las entrevistas usando Hibernate y consultas HQL.
 * Si falla la base de datos los metodos lanzan una PersistenceException.
 */
public class EntrevistaDAO {

    /**
     * Devuelve las entrevistas de una oferta ordenadas por fecha.
     *
     * @param idOferta id de la oferta
     * @return lista de entrevistas
     */
    public List<Entrevista> listarPorOferta(int idOferta) {
        String hql = "from Entrevista e where e.oferta.id = :idOferta order by e.fecha";
        return sessionFactory().fromSession(session -> session.createQuery(hql, Entrevista.class)
                .setParameter("idOferta", idOferta)
                .getResultList());
    }

    /**
     * Inserta una entrevista nueva. Hibernate le asigna el id generado.
     *
     * @param entrevista entrevista a insertar (debe tener oferta)
     */
    public void insertar(Entrevista entrevista) {
        sessionFactory().inTransaction(session -> session.persist(entrevista));
    }

    /**
     * Actualiza una entrevista existente.
     *
     * @param entrevista entrevista con los datos nuevos
     */
    public void actualizar(Entrevista entrevista) {
        sessionFactory().inTransaction(session -> session.merge(entrevista));
    }

    /**
     * Borra una entrevista.
     *
     * @param id id de la entrevista
     */
    public void borrar(int id) {
        sessionFactory().inTransaction(session -> {
            Entrevista entrevista = session.find(Entrevista.class, id);
            if (entrevista != null) {
                session.remove(entrevista);
            }
        });
    }

    private SessionFactory sessionFactory() {
        return HibernateUtil.getSessionFactory();
    }
}
