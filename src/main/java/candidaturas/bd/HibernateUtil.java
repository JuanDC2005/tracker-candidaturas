package candidaturas.bd;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Crea y guarda la unica SessionFactory de la aplicacion.
 * El mapeo esta en hibernate.cfg.xml y los datos de conexion en config.properties.
 */
public class HibernateUtil {

    /** Las pruebas cambian esta propiedad para usar H2 en lugar de MySQL. */
    public static final String PROPIEDAD_CONFIG = "tracker.config";
    private static final String ARCHIVO_CONFIG = "config.properties";
    private static SessionFactory sessionFactory;

    private HibernateUtil() {}

    /**
     * Devuelve la SessionFactory. La primera vez la crea, que es cuando se conecta a MySQL.
     *
     * @return SessionFactory de la aplicacion
     */
    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            sessionFactory = new Configuration()
                    .configure()
                    .addProperties(leerConfiguracion())
                    .buildSessionFactory();
        }
        return sessionFactory;
    }

    /**
     * Cierra la SessionFactory y sus conexiones. Se llama al salir de la aplicacion.
     */
    public static synchronized void cerrar() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }

    private static Properties leerConfiguracion() {
        String archivo = System.getProperty(PROPIEDAD_CONFIG, ARCHIVO_CONFIG);
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(archivo)) {
            props.load(fis);
        } catch (IOException e) {
            throw new IllegalStateException("No se puede leer " + archivo, e);
        }
        return props;
    }
}
