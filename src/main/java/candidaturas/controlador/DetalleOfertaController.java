package candidaturas.controlador;

import candidaturas.dao.ContactoDAO;
import candidaturas.dao.EntrevistaDAO;
import candidaturas.dao.NotaDAO;
import candidaturas.modelo.Contacto;
import candidaturas.modelo.Entrevista;
import candidaturas.modelo.Nota;
import candidaturas.modelo.Oferta;
import jakarta.persistence.PersistenceException;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Accordion;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TitledPane;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Controlador de la ventana de detalle de una candidatura.
 * Muestra todos los datos de la oferta, sus entrevistas, sus notas y los contactos de la empresa.
 */
public class DetalleOfertaController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private Label lblTitulo;
    @FXML private Label lblEmpresa;
    @FXML private Label lblEstado;
    @FXML private Label lblFecha;
    @FXML private Label lblSalario;
    @FXML private Label lblEnlace;
    @FXML private Label lblSector;
    @FXML private Label lblDescripcion;

    @FXML private Accordion acordeon;
    @FXML private TitledPane panelEntrevistas;
    @FXML private TableView<Entrevista> tablaEntrevistas;
    @FXML private TableColumn<Entrevista, LocalDate> colFecha;
    @FXML private TableColumn<Entrevista, String> colTipo;
    @FXML private TableColumn<Entrevista, String> colResultado;
    @FXML private TableColumn<Entrevista, String> colNotas;
    @FXML private Button btnEditarEntrevista;
    @FXML private Button btnBorrarEntrevista;

    @FXML private TitledPane panelNotas;
    @FXML private TableView<Nota> tablaNotas;
    @FXML private TableColumn<Nota, LocalDate> colFechaNota;
    @FXML private TableColumn<Nota, String> colContenido;
    @FXML private Label lblNota;
    @FXML private TextArea txtNota;
    @FXML private Button btnGuardarNota;
    @FXML private Button btnCancelarNota;
    @FXML private Button btnBorrarNota;

    @FXML private TitledPane panelContactos;
    @FXML private TableView<Contacto> tablaContactos;
    @FXML private TableColumn<Contacto, String> colNombreContacto;
    @FXML private TableColumn<Contacto, String> colPuestoContacto;
    @FXML private TableColumn<Contacto, String> colEmailContacto;
    @FXML private TableColumn<Contacto, String> colTelefonoContacto;

    private final EntrevistaDAO entrevistaDAO = new EntrevistaDAO();
    private final ObservableList<Entrevista> entrevistas = FXCollections.observableArrayList();
    private final NotaDAO notaDAO = new NotaDAO();
    private final ObservableList<Nota> notas = FXCollections.observableArrayList();
    private final ContactoDAO contactoDAO = new ContactoDAO();
    private final ObservableList<Contacto> contactos = FXCollections.observableArrayList();

    private Oferta oferta;

    /**
     * Abre el detalle de una oferta en una ventana modal.
     *
     * @param padre  ventana desde la que se abre
     * @param oferta oferta que se quiere ver
     */
    public static void abrir(Window padre, Oferta oferta) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    DetalleOfertaController.class.getResource("/vista/detalle-oferta.fxml"));
            Parent raiz = loader.load();
            DetalleOfertaController controlador = loader.getController();
            controlador.setOferta(oferta);

            Scene scene = new Scene(raiz);
            scene.getStylesheets().addAll(padre.getScene().getStylesheets());

            Stage ventana = new Stage();
            ventana.setTitle("Detalle de la candidatura");
            ventana.initOwner(padre);
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setScene(scene);
            ventana.showAndWait();
        } catch (IOException e) {
            System.out.println("No se pudo abrir el detalle: " + e.getMessage());
        }
    }

    @FXML
    private void initialize() {
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colResultado.setCellValueFactory(new PropertyValueFactory<>("resultado"));
        colNotas.setCellValueFactory(new PropertyValueFactory<>("notas"));

        colFecha.setCellFactory(col -> new CeldaFecha<>());

        tablaEntrevistas.setItems(entrevistas);

        // Editar y borrar solo si hay una entrevista seleccionada
        btnEditarEntrevista.disableProperty().bind(tablaEntrevistas.getSelectionModel().selectedItemProperty().isNull());
        btnBorrarEntrevista.disableProperty().bind(tablaEntrevistas.getSelectionModel().selectedItemProperty().isNull());

        // Doble clic en una entrevista para editarla
        tablaEntrevistas.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                editarEntrevista();
            }
        });

        prepararNotas();
        prepararContactos();
        acordeon.setExpandedPane(panelEntrevistas);
    }

    /**
     * Prepara la tabla de notas y enlaza el titulo y los botones con los datos.
     */
    private void prepararNotas() {
        colFechaNota.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colFechaNota.setCellFactory(col -> new CeldaFecha<>());
        colContenido.setCellValueFactory(new PropertyValueFactory<>("contenido"));
        tablaNotas.setItems(notas);

        // El titulo del panel se actualiza solo cuando cambia la lista
        panelNotas.textProperty().bind(Bindings.size(notas).asString("Notas (%d)"));

        var sinSeleccion = tablaNotas.getSelectionModel().selectedItemProperty().isNull();
        btnBorrarNota.disableProperty().bind(sinSeleccion);
        btnCancelarNota.disableProperty().bind(sinSeleccion);
        btnGuardarNota.disableProperty().bind(Bindings.createBooleanBinding(
                () -> txtNota.getText() == null || txtNota.getText().isBlank(), txtNota.textProperty()));

        // Al seleccionar una nota se carga en el cuadro de texto para editarla
        tablaNotas.getSelectionModel().selectedItemProperty().addListener((obs, antes, ahora) -> {
            lblNota.setText(ahora == null ? "Nueva nota" : "Editar nota");
            txtNota.setText(ahora == null ? "" : ahora.getContenido());
        });
    }

    private void prepararContactos() {
        colNombreContacto.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPuestoContacto.setCellValueFactory(new PropertyValueFactory<>("puesto"));
        colEmailContacto.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelefonoContacto.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        tablaContactos.setItems(contactos);
        panelContactos.textProperty().bind(Bindings.size(contactos).asString("Contactos en la empresa (%d)"));
    }

    private void setOferta(Oferta oferta) {
        this.oferta = oferta;

        lblTitulo.setText(oferta.getTitulo());
        lblEmpresa.setText(oferta.getNombreEmpresa());
        lblEstado.setText(oferta.getEstado());
        lblEstado.getStyleClass().add("estado-" + oferta.getEstado());
        lblFecha.setText(oferta.getFechaPostulacion() != null ? oferta.getFechaPostulacion().format(FORMATO_FECHA) : "-");
        lblSalario.setText(oferta.getSalario() != null ? String.format("%,.0f €", oferta.getSalario()) : "-");
        lblEnlace.setText(textoOGuion(oferta.getEnlace()));
        lblSector.setText(oferta.getEmpresa() != null ? textoOGuion(oferta.getEmpresa().getSector()) : "-");
        lblDescripcion.setText(textoOGuion(oferta.getDescripcion()));

        cargarEntrevistas();
        cargarNotas();
        cargarContactos();
    }

    private String textoOGuion(String texto) {
        return texto == null || texto.isBlank() ? "-" : texto;
    }

    private void cargarEntrevistas() {
        try {
            entrevistas.setAll(entrevistaDAO.listarPorOferta(oferta.getId()));
            panelEntrevistas.setText("Entrevistas (" + entrevistas.size() + ")");
        } catch (PersistenceException e) {
            mostrarError("No se pudieron cargar las entrevistas", e.getMessage());
        }
    }

    @FXML
    private void nuevaEntrevista() {
        if (FormularioEntrevistaController.abrir(ventana(), oferta, null)) {
            cargarEntrevistas();
        }
    }

    @FXML
    private void editarEntrevista() {
        Entrevista seleccionada = tablaEntrevistas.getSelectionModel().getSelectedItem();
        if (seleccionada != null && FormularioEntrevistaController.abrir(ventana(), oferta, seleccionada)) {
            cargarEntrevistas();
        }
    }

    @FXML
    private void borrarEntrevista() {
        Entrevista seleccionada = tablaEntrevistas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION, "Se borrará la entrevista seleccionada.");
        confirmar.setHeaderText("¿Borrar entrevista?");
        if (confirmar.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            entrevistaDAO.borrar(seleccionada.getId());
            cargarEntrevistas();
        } catch (PersistenceException e) {
            mostrarError("No se pudo borrar la entrevista", e.getMessage());
        }
    }

    private void cargarNotas() {
        try {
            notas.setAll(notaDAO.listarPorOferta(oferta.getId()));
        } catch (PersistenceException e) {
            mostrarError("No se pudieron cargar las notas", e.getMessage());
        }
    }

    private void cargarContactos() {
        try {
            contactos.setAll(contactoDAO.listarPorEmpresa(oferta.getEmpresa().getId()));
        } catch (PersistenceException e) {
            mostrarError("No se pudieron cargar los contactos", e.getMessage());
        }
    }

    @FXML
    private void guardarNota() {
        String contenido = txtNota.getText().trim();
        Nota seleccionada = tablaNotas.getSelectionModel().getSelectedItem();
        try {
            if (seleccionada == null) {
                notaDAO.insertar(new Nota(oferta, contenido, LocalDate.now()));
            } else {
                seleccionada.setContenido(contenido);
                notaDAO.actualizar(seleccionada);
            }
            limpiarNota();
            cargarNotas();
        } catch (PersistenceException e) {
            mostrarError("No se pudo guardar la nota", e.getMessage());
        }
    }

    @FXML
    private void limpiarNota() {
        tablaNotas.getSelectionModel().clearSelection();
        txtNota.clear();
    }

    @FXML
    private void borrarNota() {
        Nota seleccionada = tablaNotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION, "Se borrará la nota seleccionada.");
        confirmar.setHeaderText("¿Borrar nota?");
        if (confirmar.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            notaDAO.borrar(seleccionada.getId());
            limpiarNota();
            cargarNotas();
        } catch (PersistenceException e) {
            mostrarError("No se pudo borrar la nota", e.getMessage());
        }
    }

    @FXML
    private void cerrar() {
        ((Stage) ventana()).close();
    }

    private Window ventana() {
        return lblTitulo.getScene().getWindow();
    }

    private void mostrarError(String cabecera, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText(cabecera);
        alerta.showAndWait();
    }

    /**
     * Celda que muestra una fecha con el formato dd/MM/yyyy.
     */
    private static class CeldaFecha<T> extends TableCell<T, LocalDate> {
        @Override
        protected void updateItem(LocalDate fecha, boolean vacia) {
            super.updateItem(fecha, vacia);
            setText(vacia || fecha == null ? null : fecha.format(FORMATO_FECHA));
        }
    }
}
