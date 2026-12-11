package cl.cyberzone;

import cl.cyberzone.excepciones.PersistenciaException;
import cl.cyberzone.persistencia.ClienteDAO;
import cl.cyberzone.persistencia.ClienteDAOMySQL;
import cl.cyberzone.persistencia.SesionDAO;
import cl.cyberzone.persistencia.SesionDAOMySQL;
import cl.cyberzone.persistencia.SesionRepository;
import cl.cyberzone.vista.PrincipalController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        SesionDAO sesionDAO = new SesionDAOMySQL();
        ClienteDAO clienteDAO = new ClienteDAOMySQL();
        SesionRepository repository = new SesionRepository(sesionDAO, clienteDAO);

        try {
            repository.cargarDatos();
        } catch (PersistenciaException e) {
            Alert alerta = new Alert(Alert.AlertType.WARNING);
            alerta.setTitle("Aviso de conexión");
            alerta.setHeaderText("No se pudieron cargar datos iniciales desde MySQL");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/cyberzone/vista/vista-principal.fxml"));
        Parent root = loader.load();

        PrincipalController controller = loader.getController();
        controller.setRepository(repository);

        Scene scene = new Scene(root, 1020, 620);
        URL cssUrl = getClass().getResource("/cl/cyberzone/vista/estilos.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("CyberZone - Gestión de Sesiones");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}