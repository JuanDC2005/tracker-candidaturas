package candidaturas.dao;

import candidaturas.bd.HibernateUtil;
import candidaturas.modelo.Contacto;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * Operaciones CRUD de los contactos usando Hibernate y consultas HQL.
 * Si falla la base de datos los metodos lanzan una PersistenceException.
 */
public class ContactoDAO {

    /**
     * Devuelve todos los contactos con su empresa, ordenados por nombre.
     *
     * @return lista de contactos
     */
    public List<Contacto> listar() {
        String hql = "from Contacto c join fetch c.empresaActual order by c.nombre";
        return sessionFactory().fromSession(session ->
                session.createQuery(hql, Contacto.class).getResultList());
    }

    /**
     * Devuelve los contactos que trabajan en una empresa, ordenados por nombre.
     *
     * @param idEmpresa id de la empresa
     * @return lista de contactos
     */
    public List<Contacto> listarPorEmpresa(int idEmpresa) {
        String hql = "from Contacto c join fetch c.empresaActual e where e.id = :idEmpresa order by c.nombre";
        return sessionFactory().fromSession(session -> session.createQuery(hql, Contacto.class)
                .setParameter("idEmpresa", idEmpresa)
                .getResultList());
    }

    /**
     * Inserta un contacto nuevo. Hibernate le asigna el id generado.
     *
     * @param contacto contacto a insertar (debe tener empresa)
     */
    public void insertar(Contacto contacto) {
        sessionFactory().inTransaction(session -> session.persist(contacto));
    }

    /**
     * Actualiza un contacto existente.
     *
     * @param contacto contacto con los datos nuevos
     */
    public void actualizar(Contacto contacto) {
        sessionFactory().inTransaction(session -> session.merge(contacto));
    }

    /**
     * Borra un contacto.
     *
     * @param id id del contacto
     */
    public void borrar(int id) {
        sessionFactory().inTransaction(session -> {
            Contacto contacto = session.find(Contacto.class, id);
            if (contacto != null) {
                session.remove(contacto);
            }
        });
    }

    private SessionFactory sessionFactory() {
        return HibernateUtil.getSessionFactory();
    }
}
