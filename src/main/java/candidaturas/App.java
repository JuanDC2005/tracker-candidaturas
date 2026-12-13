package candidaturas;

import candidaturas.bd.Conexion;
import candidaturas.bd.HibernateUtil;
import jakarta.persistence.PersistenceException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Clase principal de la aplicacion JavaFX (v3.0).
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        if (!prepararBaseDeDatos()) {
            return;
        }

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/vista/principal.fxml"));
        Scene scene = new Scene(loader.load(), 1150, 700);
        scene.getStylesheets().add(App.class.getResource("/vista/estilos.css").toExternalForm());

        stage.setTitle("Tracker de Candidaturas");
        stage.setMinWidth(950);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Conecta con MySQL y crea las tablas que falten.
     *
     * @return false si no se ha podido conectar (se avisa al usuario)
     */
    private boolean prepararBaseDeDatos() {
        try {
            HibernateUtil.getSessionFactory();
            Conexion.crearTablas();
            return true;
        } catch (PersistenceException | IllegalStateException | SQLException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR,
                    "Comprueba que Docker está abierto y ejecuta \"docker compose up -d\" en la carpeta del proyecto.");
            alerta.setHeaderText("No se puede conectar con la base de datos");
            alerta.showAndWait();
            return false;
        }
    }

    @Override
    public void stop() {
        HibernateUtil.cerrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
