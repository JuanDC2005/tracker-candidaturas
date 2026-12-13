package candidaturas.dao;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Prueba la importacion con el CSV de ejemplo del proyecto.
 */
class ImportadorCSVTest extends PruebaConBD {

    @Test
    void importaLasQuinceCandidaturasDelCsvDePrueba() {
        assertEquals(15, new ImportadorCSV().importar("candidaturas.csv"));
        assertEquals(15, new OfertaDAO().listar().size());
    }
}
