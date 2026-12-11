package cl.cyberzone.vista;

import cl.cyberzone.modelo.Sesion;
import cl.cyberzone.persistencia.SesionRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class PrincipalController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private Label lblResumen;

    @FXML
    private TableView<Sesion> tablaSesiones;

    @FXML
    private TableColumn<Sesion, String> colCodigo;

    @FXML
    private TableColumn<Sesion, String> colCliente;

    @FXML
    private TableColumn<Sesion, String> colTipo;

    @FXML
    private TableColumn<Sesion, String> colPuesto;

    @FXML
    private TableColumn<Sesion, String> colHoras;

    @FXML
    private TableColumn<Sesion, String> colEstado;

    @FXML
    private TableColumn<Sesion, String> colCosto;

    private SesionRepository repository;
    private final ObservableList<Sesion> datosTabla = FXCollections.observableArrayList();

    public void setRepository(SesionRepository repository) {
        this.repository = repository;
        cargarSesiones();
    }

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente() != null ? c.getValue().getCliente().toString() : ""));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colPuesto.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getNumeroPuesto())));
        colHoras.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getHoras())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getTexto()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty("$" + c.getValue().calcularCosto()));
        tablaSesiones.setItems(datosTabla);
    }

    @FXML
    private void onBuscar() {
        if (repository == null) {
            return;
        }
        datosTabla.setAll(repository.buscar(txtBuscar.getText()));
        actualizarResumen();
    }

    @FXML
    private void onNuevaSesion() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarSesion() {
        Sesion seleccionada = tablaSesiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selecciona una sesión", "Elige una fila de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onAvanzarEstado() {
        Sesion seleccionada = tablaSesiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selecciona una sesión", "Elige una fila de la tabla para avanzar su estado.");
            return;
        }
        try {
            repository.avanzarEstado(seleccionada);
            cargarSesiones();
        } catch (Exception e) {
            mostrarAlerta("No se pudo avanzar", e.getMessage());
        }
    }

    @FXML
    private void onVerPuntosCliente() {
        Sesion seleccionada = tablaSesiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null || seleccionada.getCliente() == null) {
            mostrarAlerta("Selecciona una sesión", "Elige una sesión para ver los puntos del cliente.");
            return;
        }
        String rut = seleccionada.getCliente().getRut();
        int puntos = repository.puntosDeCliente(rut);
        mostrarAlerta("Puntos de fidelidad",
                "Cliente: " + seleccionada.getCliente().getNombreCompleto()
                        + "\nRUT: " + rut
                        + "\nPuntos acumulados: " + puntos);
    }

    @FXML
    private void onEliminarSesion() {
        Sesion seleccionada = tablaSesiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selecciona una sesión", "Elige una fila de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Deseas eliminar la sesión " + seleccionada.getCodigo() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarSesion(seleccionada.getCodigo());
                cargarSesiones();
            } catch (Exception e) {
                mostrarAlerta("Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void onActualizar() {
        txtBuscar.clear();
        if (repository == null) {
            return;
        }
        try {
            repository.cargarDatos();
            cargarSesiones();
        } catch (Exception e) {
            mostrarAlerta("Error al actualizar", e.getMessage());
        }
    }

    private void cargarSesiones() {
        if (repository == null) {
            return;
        }
        datosTabla.setAll(repository.listarSesiones());
        actualizarResumen();
    }

    private void actualizarResumen() {
        if (repository != null && lblResumen != null) {
            lblResumen.setText("Total sesiones: " + datosTabla.size() + "  |  Total recaudación: $" + repository.totalCostos());
        }
    }

    private void abrirFormulario(Sesion sesionEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/cyberzone/vista/formulario-sesion.fxml"));
            Parent root = loader.load();

            FormularioSesionController controller = loader.getController();
            controller.setDatos(repository, sesionEditar);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setTitle(sesionEditar == null ? "Nueva Sesión" : "Editar Sesión");

            Scene scene = new Scene(root, 480, 540);
            scene.getStylesheets().add(getClass().getResource("/cl/cyberzone/vista/estilos.css").toExternalForm());
            modal.setScene(scene);
            modal.showAndWait();

            cargarSesiones();
        } catch (IOException e) {
            mostrarAlerta("Error de ventana", "No se pudo abrir el formulario de sesión: " + e.getMessage());
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}