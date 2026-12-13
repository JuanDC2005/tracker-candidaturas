package candidaturas.dao;

import candidaturas.bd.HibernateUtil;
import candidaturas.modelo.Empresa;
import candidaturas.modelo.Oferta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.time.LocalDate;

/**
 * Clase base de las pruebas que usan base de datos.
 * Cada prueba empieza con una base de datos H2 vacia en memoria.
 */
abstract class PruebaConBD {

    @BeforeEach
    void abrirBaseDeDatos() {
        HibernateUtil.cerrar();
        System.setProperty(HibernateUtil.PROPIEDAD_CONFIG, "src/test/resources/config-test.properties");
    }

    @AfterEach
    void cerrarBaseDeDatos() {
        // Con create-drop las tablas se borran al cerrar
        HibernateUtil.cerrar();
        System.clearProperty(HibernateUtil.PROPIEDAD_CONFIG);
    }

    protected Empresa crearEmpresa(String nombre) {
        Empresa empresa = new Empresa(null, nombre, "Tecnología", null, LocalDate.of(2026, 10, 1));
        new EmpresaDAO().insertar(empresa);
        return empresa;
    }

    protected Oferta crearOferta(String titulo, Empresa empresa, String estado, LocalDate fecha, Double salario) {
        Oferta oferta = new Oferta(null, titulo, empresa, estado, fecha, null, null, salario);
        new OfertaDAO().insertar(oferta);
        return oferta;
    }
}
