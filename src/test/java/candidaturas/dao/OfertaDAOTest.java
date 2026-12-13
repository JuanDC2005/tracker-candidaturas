package candidaturas.dao;

import candidaturas.modelo.Empresa;
import candidaturas.modelo.Entrevista;
import candidaturas.modelo.Nota;
import candidaturas.modelo.Oferta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del CRUD y de los filtros de las ofertas.
 */
class OfertaDAOTest extends PruebaConBD {

    private final OfertaDAO ofertaDAO = new OfertaDAO();
    private Empresa indra;
    private Oferta java;

    @BeforeEach
    void cargarDatos() {
        indra = crearEmpresa("Indra");
        Empresa everis = crearEmpresa("Everis");
        java = crearOferta("Desarrollador Java", indra, "pendiente", LocalDate.of(2026, 10, 5), 24000.0);
        crearOferta("Programador Web", indra, "rechazado", LocalDate.of(2026, 11, 10), 18000.0);
        crearOferta("Java Junior", everis, "pendiente", LocalDate.of(2026, 12, 1), null);
    }

    private List<String> titulos(List<Oferta> ofertas) {
        return ofertas.stream().map(Oferta::getTitulo).toList();
    }

    @Test
    void listarDevuelveTodasDeLaMasRecienteALaMasAntigua() {
        assertEquals(List.of("Java Junior", "Programador Web", "Desarrollador Java"), titulos(ofertaDAO.listar()));
    }

    @Test
    void filtrarPorTextoNoDistingueMayusculas() {
        assertEquals(List.of("Java Junior", "Desarrollador Java"),
                titulos(ofertaDAO.filtrar("JAVA", null, null, null, null, null)));
    }

    @Test
    void filtrarPorEmpresa() {
        assertEquals(List.of("Programador Web", "Desarrollador Java"),
                titulos(ofertaDAO.filtrar(null, indra.getId(), null, null, null, null)));
    }

    @Test
    void filtrarPorSalarioIncluyeElMinimoYDescartaLasQueNoTienen() {
        assertEquals(List.of("Desarrollador Java"),
                titulos(ofertaDAO.filtrar(null, null, null, 24000.0, null, null)));
    }

    @Test
    void filtrarPorFechasIncluyeLosExtremos() {
        assertEquals(List.of("Programador Web", "Desarrollador Java"),
                titulos(ofertaDAO.filtrar(null, null, null, null,
                        LocalDate.of(2026, 10, 5), LocalDate.of(2026, 11, 10))));
    }

    @Test
    void losFiltrosSeCombinan() {
        assertEquals(List.of("Desarrollador Java"),
                titulos(ofertaDAO.filtrar("java", indra.getId(), "pendiente", 20000.0, null, null)));
        assertTrue(ofertaDAO.filtrar("java", indra.getId(), "rechazado", null, null, null).isEmpty());
    }

    @Test
    void cambiarEstadoSoloCambiaElEstado() {
        ofertaDAO.cambiarEstado(java.getId(), "aceptado");

        Oferta guardada = ofertaDAO.buscarPorId(java.getId());
        assertEquals("aceptado", guardada.getEstado());
        assertEquals("Desarrollador Java", guardada.getTitulo());
    }

    @Test
    void actualizarGuardaLosDatosNuevos() {
        java.setTitulo("Desarrollador Senior");
        java.setSalario(30000.0);
        ofertaDAO.actualizar(java);

        Oferta guardada = ofertaDAO.buscarPorId(java.getId());
        assertEquals("Desarrollador Senior", guardada.getTitulo());
        assertEquals(30000.0, guardada.getSalario());
    }

    @Test
    void borrarOfertaBorraSusEntrevistasYSusNotas() {
        EntrevistaDAO entrevistaDAO = new EntrevistaDAO();
        NotaDAO notaDAO = new NotaDAO();
        entrevistaDAO.insertar(new Entrevista(java, LocalDate.of(2026, 10, 20), "técnica", null, "pendiente"));
        notaDAO.insertar(new Nota(java, "Llamar el lunes", LocalDate.of(2026, 10, 6)));
        assertEquals(1, entrevistaDAO.listarPorOferta(java.getId()).size());
        assertEquals(1, notaDAO.listarPorOferta(java.getId()).size());

        ofertaDAO.borrar(java.getId());

        assertNull(ofertaDAO.buscarPorId(java.getId()));
        assertTrue(entrevistaDAO.listarPorOferta(java.getId()).isEmpty());
        assertTrue(notaDAO.listarPorOferta(java.getId()).isEmpty());
    }
}
