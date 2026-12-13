package candidaturas.bd;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Abre conexiones JDBC con MySQL para los DAO que todavia no usan Hibernate.
 * Los datos de conexion se leen del archivo config.properties.
 */
public class Conexion {

    private static final String ARCHIVO_CONFIG = "config.properties";

    /**
     * Devuelve una conexion nueva a la base de datos.
     * Hay que cerrarla despues de usarla (try-with-resources).
     *
     * @return conexion abierta
     * @throws SQLException si no se puede conectar
     */
    public static Connection getConexion() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(ARCHIVO_CONFIG)) {
            props.load(fis);
        } catch (IOException e) {
            throw new SQLException("No se puede leer " + ARCHIVO_CONFIG, e);
        }
        return DriverManager.getConnection(
                props.getProperty("hibernate.connection.url"),
                props.getProperty("hibernate.connection.username"),
                props.getProperty("hibernate.connection.password"));
    }

    /**
     * Crea las tablas que falten ejecutando el script schema.sql.
     *
     * @throws SQLException si falla la conexion o el script
     */
    public static void crearTablas() throws SQLException {
        try (InputStream in = Conexion.class.getResourceAsStream("/schema.sql");
             Connection con = getConexion();
             Statement st = con.createStatement()) {

            String script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String sentencia : script.split(";")) {
                if (!sentencia.isBlank()) {
                    st.execute(sentencia);
                }
            }
        } catch (IOException e) {
            throw new SQLException("No se puede leer schema.sql", e);
        }
    }
}
