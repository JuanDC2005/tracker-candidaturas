package candidaturas.servicio;

import candidaturas.dao.EstadisticasDAO;
import candidaturas.modelo.ResumenEstado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas de los porcentajes. El DAO se simula con Mockito, asi no hace falta base de datos.
 */
@ExtendWith(MockitoExtension.class)
class EstadisticasServicioTest {

    @Mock
    private EstadisticasDAO estadisticasDAO;

    @InjectMocks
    private EstadisticasServicio servicio;

    @Test
    void calculaElPorcentajeDeCadaEstado() {
        when(estadisticasDAO.ofertasPorEstado()).thenReturn(Map.of("pendiente", 5L, "rechazado", 2L, "aceptado", 1L));

        List<ResumenEstado> resumen = servicio.resumenPorEstado();

        assertEquals(62.5, resumen.get(0).getPorcentaje(), 0.001);
        assertEquals("aceptado", resumen.get(3).getEstado());
        assertEquals(1, resumen.get(3).getTotal());
        assertEquals(12.5, resumen.get(3).getPorcentaje(), 0.001);
        verify(estadisticasDAO).ofertasPorEstado();
    }

    @Test
    void salenSiempreLosCuatroEstados() {
        when(estadisticasDAO.ofertasPorEstado()).thenReturn(Map.of("aceptado", 3L));

        List<ResumenEstado> resumen = servicio.resumenPorEstado();

        assertEquals(List.of("pendiente", "entrevista", "rechazado", "aceptado"),
                resumen.stream().map(ResumenEstado::getEstado).toList());
        assertEquals(0, resumen.get(0).getTotal());
        assertEquals(100, resumen.get(3).getPorcentaje(), 0.001);
    }

    @Test
    void sinOfertasElPorcentajeEsCero() {
        when(estadisticasDAO.ofertasPorEstado()).thenReturn(Map.of());

        for (ResumenEstado estado : servicio.resumenPorEstado()) {
            assertEquals(0, estado.getPorcentaje());
        }
    }
}
