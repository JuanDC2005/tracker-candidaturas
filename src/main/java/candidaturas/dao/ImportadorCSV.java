package candidaturas.dao;

import candidaturas.Candidatura;
import candidaturas.GestorArchivos;
import candidaturas.bd.HibernateUtil;
import candidaturas.modelo.Empresa;
import candidaturas.modelo.Nota;
import candidaturas.modelo.Oferta;
import org.hibernate.Session;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Importa las candidaturas del CSV de la v1 a la base de datos.
 * Todo se hace en una transaccion: o se importan todas o ninguna.
 */
public class ImportadorCSV {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Lee el CSV e inserta cada candidatura como oferta. Si la empresa no existe se crea.
     * Si algo falla, inTransaction hace rollback y lanza la excepcion.
     *
     * @param ruta ruta del archivo CSV
     * @return numero de ofertas importadas
     */
    public int importar(String ruta) {
        if (!new File(ruta).exists()) {
            throw new IllegalArgumentException("No se encuentra el archivo " + ruta);
        }
        List<Candidatura> candidaturas = GestorArchivos.cargar(ruta);

        HibernateUtil.getSessionFactory().inTransaction(session -> {
            for (Candidatura c : candidaturas) {
                Empresa empresa = buscarOCrearEmpresa(session, c.getEmpresa());
                Oferta oferta = new Oferta(null, c.getTitulo(), empresa, c.getEstado(),
                        convertirFecha(c.getFechaPostulacion()), c.getEnlace(), null, null);
                if (c.getNotas() != null && !c.getNotas().isBlank()) {
                    oferta.addNota(new Nota(oferta, c.getNotas(), LocalDate.now()));
                }
                session.persist(oferta);
            }
        });
        return candidaturas.size();
    }

    private Empresa buscarOCrearEmpresa(Session session, String nombre) {
        Empresa empresa = session.createQuery("from Empresa e where e.nombre = :nombre", Empresa.class)
                .setParameter("nombre", nombre)
                .uniqueResult();
        if (empresa == null) {
            empresa = new Empresa(null, nombre, null, null, LocalDate.now());
            session.persist(empresa);
        }
        return empresa;
    }

    private LocalDate convertirFecha(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(texto, FORMATO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
