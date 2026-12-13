package candidaturas.dao;

import candidaturas.modelo.Contacto;
import candidaturas.modelo.Empresa;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas de las empresas y de sus contactos.
 */
class EmpresaDAOTest extends PruebaConBD {

    private final EmpresaDAO empresaDAO = new EmpresaDAO();

    @Test
    void listarCuentaLasOfertasDeCadaEmpresa() {
        Empresa indra = crearEmpresa("Indra");
        crearEmpresa("Accenture");
        crearOferta("Java", indra, "pendiente", LocalDate.of(2026, 10, 5), null);
        crearOferta("Web", indra, "pendiente", LocalDate.of(2026, 10, 6), null);

        for (Empresa empresa : empresaDAO.listar()) {
            assertEquals(empresa.getNombre().equals("Indra") ? 2 : 0, empresa.getNumOfertas());
        }
    }

    @Test
    void noSePuedenRepetirNombres() {
        crearEmpresa("Indra");
        assertThrows(PersistenceException.class, () -> crearEmpresa("Indra"));
    }

    @Test
    void noSePuedeBorrarUnaEmpresaConOfertas() {
        Empresa indra = crearEmpresa("Indra");
        crearOferta("Java", indra, "pendiente", LocalDate.of(2026, 10, 5), null);

        assertThrows(PersistenceException.class, () -> empresaDAO.borrar(indra.getId()));
        assertNotNull(empresaDAO.buscarPorId(indra.getId()));
    }

    @Test
    void noSePuedeBorrarUnaEmpresaConContactosHastaQuitarlos() {
        Empresa indra = crearEmpresa("Indra");
        ContactoDAO contactoDAO = new ContactoDAO();
        Contacto ana = new Contacto();
        ana.setNombre("Ana López");
        ana.setEmail("ana@indra.es");
        ana.setEmpresaActual(indra);
        contactoDAO.insertar(ana);
        assertEquals(List.of("Ana López"), contactoDAO.listar().stream().map(Contacto::getNombre).toList());
        assertThrows(PersistenceException.class, () -> empresaDAO.borrar(indra.getId()));

        contactoDAO.borrar(ana.getId());
        empresaDAO.borrar(indra.getId());

        assertNull(empresaDAO.buscarPorId(indra.getId()));
    }
}
