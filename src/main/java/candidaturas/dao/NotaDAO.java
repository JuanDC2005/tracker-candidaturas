package candidaturas.dao;

import candidaturas.bd.HibernateUtil;
import candidaturas.modelo.Nota;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * Operaciones CRUD de las notas de las ofertas usando Hibernate y HQL.
 * Si falla la base de datos los metodos lanzan una PersistenceException.
 */
public class NotaDAO {

    /**
     * Devuelve las notas de una oferta, de la mas reciente a la mas antigua.
     *
     * @param idOferta id de la oferta
     * @return lista de notas
     */
    public List<Nota> listarPorOferta(int idOferta) {
        String hql = "from Nota n where n.oferta.id = :idOferta order by n.fecha desc, n.id desc";
        return sessionFactory().fromSession(session -> session.createQuery(hql, Nota.class)
                .setParameter("idOferta", idOferta)
                .getResultList());
    }

    /**
     * Inserta una nota nueva. Hibernate le asigna el id generado.
     *
     * @param nota nota a insertar (debe tener oferta)
     */
    public void insertar(Nota nota) {
        sessionFactory().inTransaction(session -> session.persist(nota));
    }

    /**
     * Actualiza una nota existente.
     *
     * @param nota nota con los datos nuevos
     */
    public void actualizar(Nota nota) {
        sessionFactory().inTransaction(session -> session.merge(nota));
    }

    /**
     * Borra una nota.
     *
     * @param id id de la nota
     */
    public void borrar(int id) {
        sessionFactory().inTransaction(session -> {
            Nota nota = session.find(Nota.class, id);
            if (nota != null) {
                session.remove(nota);
            }
        });
    }

    private SessionFactory sessionFactory() {
        return HibernateUtil.getSessionFactory();
    }
}
