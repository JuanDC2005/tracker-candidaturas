package candidaturas.dao;

import candidaturas.modelo.Empresa;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de las consultas HQL de las estadisticas.
 */
class EstadisticasDAOTest extends PruebaConBD {

    private final EstadisticasDAO estadisticasDAO = new EstadisticasDAO();

    private void cargarDatos() {
        Empresa everis = crearEmpresa("Everis");
        Empresa indra = crearEmpresa("Indra");
        crearOferta("A", everis, "pendiente", LocalDate.of(2027, 1, 3), null);
        crearOferta("B", indra, "pendiente", LocalDate.of(2026, 12, 1), null);
        crearOferta("C", indra, "aceptado", LocalDate.of(2026, 12, 31), null);
        crearOferta("D", indra, "rechazado", null, null);
    }

    @Test
    void ofertasPorEmpresaEmpiezaPorLaQueMasTiene() {
        cargarDatos();
        Map<String, Long> resultado = estadisticasDAO.ofertasPorEmpresa();
        assertEquals(List.of("Indra", "Everis"), new ArrayList<>(resultado.keySet()));
        assertEquals(3L, resultado.get("Indra"));
    }

    @Test
    void ofertasPorMesVaEnOrdenYNoCuentaLasQueNoTienenFecha() {
        cargarDatos();
        Map<String, Long> resultado = estadisticasDAO.ofertasPorMes();
        assertEquals(List.of("12/2026", "01/2027"), new ArrayList<>(resultado.keySet()));
        assertEquals(2L, resultado.get("12/2026"));
    }

    @Test
    void ofertasPorEstado() {
        cargarDatos();
        assertEquals(Map.of("pendiente", 2L, "aceptado", 1L, "rechazado", 1L), estadisticasDAO.ofertasPorEstado());
    }

    @Test
    void sinOfertasNoDevuelveNada() {
        assertTrue(estadisticasDAO.ofertasPorEmpresa().isEmpty());
        assertTrue(estadisticasDAO.ofertasPorMes().isEmpty());
    }
}
