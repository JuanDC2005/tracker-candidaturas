package candidaturas.dao;

import candidaturas.bd.HibernateUtil;
import candidaturas.modelo.Empresa;
import org.hibernate.SessionFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Operaciones CRUD de las empresas usando Hibernate y consultas HQL.
 * Si falla la base de datos los metodos lanzan una PersistenceException.
 */
public class EmpresaDAO {

    /**
     * Devuelve todas las empresas ordenadas por nombre, con el numero de
     * candidaturas de cada una. Se usa left join para que tambien salgan
     * las empresas que todavia no tienen ninguna oferta (con 0).
     *
     * @return lista de empresas
     */
    public List<Empresa> listar() {
        String hql = "select e, count(o) from Empresa e left join e.ofertas o group by e order by e.nombre";
        return sessionFactory().fromSession(session -> {
            List<Empresa> lista = new ArrayList<>();
            // Cada fila trae dos cosas: la empresa y su numero de ofertas
            for (Object[] fila : session.createQuery(hql, Object[].class).getResultList()) {
                Empresa empresa = (Empresa) fila[0];
                empresa.setNumOfertas(((Long) fila[1]).intValue());
                lista.add(empresa);
            }
            return lista;
        });
    }

    /**
     * Busca una empresa por su id.
     *
     * @param id id de la empresa
     * @return la empresa o null si no existe
     */
    public Empresa buscarPorId(int id) {
        return sessionFactory().fromSession(session -> session.find(Empresa.class, id));
    }

    /**
     * Inserta una empresa nueva. Hibernate le asigna el id generado.
     * Falla si ya hay otra con el mismo nombre.
     *
     * @param empresa empresa a insertar
     */
    public void insertar(Empresa empresa) {
        if (empresa.getFechaRegistro() == null) {
            empresa.setFechaRegistro(LocalDate.now());
        }
        sessionFactory().inTransaction(session -> session.persist(empresa));
    }

    /**
     * Actualiza los datos de una empresa existente.
     *
     * @param empresa empresa con los datos nuevos
     */
    public void actualizar(Empresa empresa) {
        sessionFactory().inTransaction(session -> session.merge(empresa));
    }

    /**
     * Borra una empresa. Si tiene ofertas o contactos asociados MySQL no deja borrarla
     * por la clave foranea y se lanza una PersistenceException.
     *
     * @param id id de la empresa
     */
    public void borrar(int id) {
        sessionFactory().inTransaction(session -> {
            Empresa empresa = session.find(Empresa.class, id);
            if (empresa != null) {
                session.remove(empresa);
            }
        });
    }

    private SessionFactory sessionFactory() {
        return HibernateUtil.getSessionFactory();
    }
}
