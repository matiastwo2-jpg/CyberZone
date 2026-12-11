package cl.cyberzone.vista;

import cl.cyberzone.excepciones.DatoInvalidoException;
import cl.cyberzone.excepciones.PersistenciaException;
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
import java.net.URL;
import java.util.List;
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

        if (txtBuscar != null) {
            txtBuscar.textProperty().addListener((obs, oldV, newV) -> onBuscar());
        }
    }

    @FXML
    private void onBuscar() {
        if (repository == null) {
            return;
        }
        String filtro = txtBuscar != null ? txtBuscar.getText() : "";
        if (filtro == null || filtro.isBlank()) {
            cargarSesiones();
            return;
        }
        List<Sesion> filtradas = repository.buscar(filtro);
        datosTabla.setAll(filtradas);
        actualizarResumenFiltrado();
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
            refrescarRespetandoFiltro();
        } catch (DatoInvalidoException e) {
            mostrarAlerta("Operación no válida", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta("Error de persistencia", e.getMessage());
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
                refrescarRespetandoFiltro();
            } catch (DatoInvalidoException e) {
                mostrarAlerta("No se pudo eliminar", e.getMessage());
            } catch (PersistenciaException e) {
                mostrarAlerta("Error de persistencia", e.getMessage());
            }
        }
    }

    @FXML
    private void onActualizar() {
        if (txtBuscar != null) {
            txtBuscar.clear();
        }
        if (repository == null) {
            return;
        }
        try {
            repository.cargarDatos();
            cargarSesiones();
        } catch (PersistenciaException e) {
            mostrarAlerta("Error al actualizar", e.getMessage());
        }
    }

    private void refrescarRespetandoFiltro() {
        String filtro = txtBuscar != null ? txtBuscar.getText() : "";
        if (filtro != null && !filtro.isBlank()) {
            onBuscar();
        } else {
            cargarSesiones();
        }
    }

    private void cargarSesiones() {
        if (repository == null || lblResumen == null) {
            return;
        }
        List<Sesion> todas = repository.listarSesiones();
        datosTabla.setAll(todas);
        lblResumen.setText("Total sesiones: " + todas.size() + "  |  Total recaudación: $" + repository.totalCostos());
    }

    private void actualizarResumenFiltrado() {
        if (lblResumen != null) {
            int subtotal = datosTabla.stream().mapToInt(Sesion::calcularCosto).sum();
            lblResumen.setText("Sesiones filtradas: " + datosTabla.size() + "  |  Subtotal recaudación: $" + subtotal);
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

            Scene scene = new Scene(root, 500, 620);
            URL cssUrl = getClass().getResource("/cl/cyberzone/vista/estilos.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            modal.setScene(scene);
            modal.sizeToScene();
            modal.showAndWait();

            refrescarRespetandoFiltro();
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