package candidaturas.controlador;

import candidaturas.modelo.ResumenEstado;
import candidaturas.servicio.EstadisticasServicio;
import jakarta.persistence.PersistenceException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Map;

/**
 * Controlador del panel de estadisticas. Los datos se leen cada vez que se abre la pantalla.
 */
public class EstadisticasController {

    @FXML private Label lblTotal;
    @FXML private Label lblExito;
    @FXML private Label lblEnProceso;

    @FXML private BarChart<String, Number> graficoEmpresas;
    @FXML private BarChart<String, Number> graficoMeses;

    @FXML private TableView<ResumenEstado> tablaEstados;
    @FXML private TableColumn<ResumenEstado, String> colEstado;
    @FXML private TableColumn<ResumenEstado, Long> colTotal;
    @FXML private TableColumn<ResumenEstado, Double> colPorcentaje;

    private final EstadisticasServicio servicio = new EstadisticasServicio();
    private final ObservableList<ResumenEstado> resumen = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colPorcentaje.setCellValueFactory(new PropertyValueFactory<>("porcentaje"));
        colPorcentaje.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double porcentaje, boolean vacia) {
                super.updateItem(porcentaje, vacia);
                setText(vacia || porcentaje == null ? null : formatear(porcentaje));
            }
        });
        tablaEstados.setItems(resumen);

        cargarEstadisticas();
    }

    private void cargarEstadisticas() {
        try {
            resumen.setAll(servicio.resumenPorEstado());
            mostrarTarjetas(resumen);
            rellenarGrafico(graficoEmpresas, servicio.ofertasPorEmpresa());
            rellenarGrafico(graficoMeses, servicio.ofertasPorMes());
        } catch (PersistenceException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR, e.getMessage());
            alerta.setHeaderText("No se pudieron cargar las estadísticas");
            alerta.showAndWait();
        }
    }

    private void mostrarTarjetas(List<ResumenEstado> estados) {
        long total = 0;
        long enProceso = 0;
        for (ResumenEstado r : estados) {
            total += r.getTotal();
            if (r.getEstado().equals("pendiente") || r.getEstado().equals("entrevista")) {
                enProceso += r.getTotal();
            }
            if (r.getEstado().equals("aceptado")) {
                lblExito.setText(formatear(r.getPorcentaje()));
            }
        }
        lblTotal.setText(String.valueOf(total));
        lblEnProceso.setText(String.valueOf(enProceso));
    }

    /**
     * Pone una barra por cada elemento del mapa y ajusta el eje para que solo salgan numeros enteros.
     */
    private void rellenarGrafico(BarChart<String, Number> grafico, Map<String, Long> datos) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        long maximo = 0;
        for (Map.Entry<String, Long> dato : datos.entrySet()) {
            serie.getData().add(new XYChart.Data<>(dato.getKey(), dato.getValue()));
            maximo = Math.max(maximo, dato.getValue());
        }
        grafico.getData().setAll(List.of(serie));

        NumberAxis eje = (NumberAxis) grafico.getYAxis();
        long salto = maximo / 5 + 1;
        eje.setTickUnit(salto);
        eje.setUpperBound((maximo / salto + 1) * salto);
    }

    private String formatear(double porcentaje) {
        return String.format("%.1f %%", porcentaje);
    }
}
