package candidaturas.controlador;

import candidaturas.dao.ContactoDAO;
import candidaturas.dao.EmpresaDAO;
import candidaturas.modelo.Contacto;
import candidaturas.modelo.Empresa;
import jakarta.persistence.PersistenceException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Controlador de la pantalla de contactos profesionales (tabla + formulario).
 */
public class ContactosController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TableView<Contacto> tablaContactos;
    @FXML private TableColumn<Contacto, String> colNombre;
    @FXML private TableColumn<Contacto, Empresa> colEmpresa;
    @FXML private TableColumn<Contacto, String> colPuesto;
    @FXML private TableColumn<Contacto, String> colEmail;
    @FXML private TableColumn<Contacto, LocalDate> colFecha;

    @FXML private Label lblFormulario;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<Empresa> cbEmpresa;
    @FXML private TextField txtPuesto;
    @FXML private DatePicker dpFecha;
    @FXML private TextArea txtNotas;
    @FXML private Label lblError;
    @FXML private Button btnBorrar;

    private final ContactoDAO contactoDAO = new ContactoDAO();
    private final EmpresaDAO empresaDAO = new EmpresaDAO();
    private final ObservableList<Contacto> contactos = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEmpresa.setCellValueFactory(new PropertyValueFactory<>("empresaActual"));
        colPuesto.setCellValueFactory(new PropertyValueFactory<>("puesto"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaContacto"));
        colFecha.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setText(vacia || fecha == null ? null : fecha.format(FORMATO_FECHA));
            }
        });
        tablaContactos.setItems(contactos);

        // Borrar solo se activa si hay un contacto seleccionado
        btnBorrar.disableProperty().bind(tablaContactos.getSelectionModel().selectedItemProperty().isNull());

        // Al seleccionar una fila se cargan sus datos, y al quitar la seleccion se vacia el formulario
        tablaContactos.getSelectionModel().selectedItemProperty().addListener(
                (obs, antiguo, nuevo) -> cargarFormulario(nuevo));

        cargarFormulario(null);
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            cbEmpresa.getItems().setAll(empresaDAO.listar());
            contactos.setAll(contactoDAO.listar());
        } catch (PersistenceException e) {
            mostrarError("No se pudieron cargar los contactos", e.getMessage());
        }
    }

    /**
     * Rellena el formulario con un contacto, o lo deja vacio si es null.
     */
    private void cargarFormulario(Contacto contacto) {
        lblError.setText("");
        if (contacto == null) {
            lblFormulario.setText("Nuevo contacto");
            txtNombre.clear();
            txtEmail.clear();
            txtTelefono.clear();
            cbEmpresa.setValue(null);
            txtPuesto.clear();
            dpFecha.setValue(LocalDate.now());
            txtNotas.clear();
            return;
        }
        lblFormulario.setText("Editar contacto");
        txtNombre.setText(contacto.getNombre());
        txtEmail.setText(contacto.getEmail());
        txtTelefono.setText(contacto.getTelefono());
        // Se busca la empresa en la lista por id para que el ComboBox la seleccione
        for (Empresa e : cbEmpresa.getItems()) {
            if (e.getId().equals(contacto.getEmpresaActual().getId())) {
                cbEmpresa.setValue(e);
            }
        }
        txtPuesto.setText(contacto.getPuesto());
        dpFecha.setValue(contacto.getFechaContacto());
        txtNotas.setText(contacto.getNotas());
    }

    @FXML
    private void nuevo() {
        tablaContactos.getSelectionModel().clearSelection();
        cargarFormulario(null);
        txtNombre.requestFocus();
    }

    @FXML
    private void guardar() {
        String error = validar();
        if (error != null) {
            lblError.setText(error);
            return;
        }

        Contacto seleccionado = tablaContactos.getSelectionModel().getSelectedItem();
        Contacto contacto = seleccionado == null ? new Contacto() : seleccionado;
        contacto.setNombre(txtNombre.getText().trim());
        contacto.setEmail(txtEmail.getText().trim());
        contacto.setTelefono(txtTelefono.getText());
        contacto.setEmpresaActual(cbEmpresa.getValue());
        contacto.setPuesto(txtPuesto.getText());
        contacto.setFechaContacto(dpFecha.getValue());
        contacto.setNotas(txtNotas.getText());

        try {
            if (seleccionado == null) {
                contactoDAO.insertar(contacto);
            } else {
                contactoDAO.actualizar(contacto);
            }
            cargarDatos();
            nuevo();
        } catch (PersistenceException e) {
            lblError.setText("No se pudo guardar el contacto");
        }
    }

    @FXML
    private void borrar() {
        Contacto seleccionado = tablaContactos.getSelectionModel().getSelectedItem();
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que quieres borrar a " + seleccionado.getNombre() + "?");
        confirmar.setHeaderText("Borrar contacto");
        if (confirmar.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            contactoDAO.borrar(seleccionado.getId());
            cargarDatos();
            nuevo();
        } catch (PersistenceException e) {
            mostrarError("No se pudo borrar el contacto", e.getMessage());
        }
    }

    /**
     * Comprueba los campos del formulario.
     *
     * @return mensaje de error o null si todo esta bien
     */
    private String validar() {
        if (txtNombre.getText().isBlank()) {
            return "El nombre es obligatorio";
        }
        if (txtNombre.getText().trim().length() > 100) {
            return "El nombre es demasiado largo";
        }
        if (!txtEmail.getText().trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return "Escribe un email válido, por ejemplo ana@empresa.com";
        }
        if (cbEmpresa.getValue() == null) {
            return "Elige una empresa (si no existe, créala en la pantalla Empresas)";
        }
        return null;
    }

    private void mostrarError(String cabecera, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText(cabecera);
        alerta.showAndWait();
    }
}
