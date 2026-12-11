package cl.cyberzone.vista;

import cl.cyberzone.excepciones.DatoInvalidoException;
import cl.cyberzone.excepciones.PersistenciaException;
import cl.cyberzone.modelo.Cliente;
import cl.cyberzone.modelo.EstadoSesion;
import cl.cyberzone.modelo.Sesion;
import cl.cyberzone.modelo.SesionConsola;
import cl.cyberzone.modelo.SesionGamer;
import cl.cyberzone.modelo.SesionOficina;
import cl.cyberzone.persistencia.SesionRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;

public class FormularioSesionController {

    @FXML
    private TextField txtCodigo;

    @FXML
    private TextField txtRutCliente;

    @FXML
    private TextField txtNombreCliente;

    @FXML
    private TextField txtTelefonoCliente;

    @FXML
    private TextField txtCorreoCliente;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private TextField txtPuesto;

    @FXML
    private TextField txtHoras;

    @FXML
    private ComboBox<String> cmbCalidad;

    @FXML
    private CheckBox chkAudifonos;

    @FXML
    private TextField txtPaginasBn;

    @FXML
    private TextField txtPaginasColor;

    @FXML
    private ComboBox<String> cmbConsola;

    @FXML
    private TextField txtControles;

    private SesionRepository repository;
    private Sesion sesionEdicion;

    @FXML
    public void initialize() {
        cmbTipo.getItems().setAll("GAMER", "OFICINA", "CONSOLA");
        cmbCalidad.getItems().setAll(SesionGamer.CALIDADES);
        cmbConsola.getItems().setAll(SesionConsola.CONSOLAS);

        cmbTipo.setOnAction(e -> actualizarCamposTipo());
        cmbTipo.getSelectionModel().select("GAMER");
        cmbCalidad.getSelectionModel().selectFirst();
        cmbConsola.getSelectionModel().selectFirst();
        actualizarCamposTipo();
    }

    public void setDatos(SesionRepository repository, Sesion sesion) {
        this.repository = repository;
        this.sesionEdicion = sesion;

        if (sesion == null) {
            txtCodigo.setDisable(false);
            cmbTipo.setDisable(false);
            txtCodigo.setText(repository.siguienteCodigo("GAM"));
            txtPuesto.setText("1");
            txtHoras.setText("1");
            txtPaginasBn.setText("0");
            txtPaginasColor.setText("0");
            txtControles.setText("1");
            actualizarCamposTipo();
            return;
        }

        txtCodigo.setText(sesion.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipo.setDisable(true);
        txtPuesto.setText(String.valueOf(sesion.getNumeroPuesto()));
        txtHoras.setText(String.valueOf(sesion.getHoras()));

        if (sesion.getCliente() != null) {
            txtRutCliente.setText(sesion.getCliente().getRut());
            txtNombreCliente.setText(sesion.getCliente().getNombreCompleto());
            txtTelefonoCliente.setText(sesion.getCliente().getTelefono());
            txtCorreoCliente.setText(sesion.getCliente().getCorreo());
        }

        if (sesion instanceof SesionGamer g) {
            cmbTipo.setValue("GAMER");
            cmbCalidad.setValue(g.getCalidadGrafica());
            chkAudifonos.setSelected(g.isAudifonos());
        } else if (sesion instanceof SesionOficina o) {
            cmbTipo.setValue("OFICINA");
            txtPaginasBn.setText(String.valueOf(o.getPaginasBN()));
            txtPaginasColor.setText(String.valueOf(o.getPaginasColor()));
        } else if (sesion instanceof SesionConsola c) {
            cmbTipo.setValue("CONSOLA");
            cmbConsola.setValue(c.getTipoConsola());
            txtControles.setText(String.valueOf(c.getControles()));
        }
        actualizarCamposTipo();
    }

    private void actualizarCamposTipo() {
        String tipo = cmbTipo.getValue();
        boolean esGamer = "GAMER".equals(tipo);
        boolean esOficina = "OFICINA".equals(tipo);
        boolean esConsola = "CONSOLA".equals(tipo);

        cmbCalidad.setDisable(!esGamer);
        chkAudifonos.setDisable(!esGamer);

        txtPaginasBn.setDisable(!esOficina);
        txtPaginasColor.setDisable(!esOficina);

        cmbConsola.setDisable(!esConsola);
        txtControles.setDisable(!esConsola);

        if (sesionEdicion == null && tipo != null && repository != null) {
            String prefijo = esGamer ? "GAM" : (esOficina ? "OFI" : "CON");
            if (txtCodigo.getText().isBlank() || txtCodigo.getText().matches("(GAM|OFI|CON)-\\d{4}")) {
                txtCodigo.setText(repository.siguienteCodigo(prefijo));
            }
        }
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String rut = txtRutCliente.getText().trim().toUpperCase();
            String tipo = cmbTipo.getValue();

            if (rut.isEmpty()) {
                mostrarAlerta("RUT obligatorio", "Debes ingresar el RUT del cliente.");
                return;
            }
            if (codigo.isEmpty()) {
                mostrarAlerta("Código obligatorio", "Debes ingresar el código de la sesión.");
                return;
            }
            if (tipo == null || tipo.isBlank()) {
                mostrarAlerta("Tipo obligatorio", "Debes seleccionar un tipo de sesión.");
                return;
            }

            int puesto = Integer.parseInt(txtPuesto.getText().trim());
            int horas = Integer.parseInt(txtHoras.getText().trim());
            int bn = "OFICINA".equals(tipo) ? Integer.parseInt(txtPaginasBn.getText().trim()) : 0;
            int color = "OFICINA".equals(tipo) ? Integer.parseInt(txtPaginasColor.getText().trim()) : 0;
            int controles = "CONSOLA".equals(tipo) ? Integer.parseInt(txtControles.getText().trim()) : 0;

            boolean clienteNuevo = false;
            Cliente cliente = repository.buscarCliente(rut);
            if (cliente == null) {
                String nombre = txtNombreCliente.getText().trim();
                String telefono = txtTelefonoCliente.getText().trim();
                String correo = txtCorreoCliente.getText().trim();
                if (nombre.isEmpty() && telefono.isEmpty() && correo.isEmpty()) {
                    mostrarAlerta("Cliente no encontrado",
                            "El RUT no está registrado. Completa nombre, teléfono y correo para registrarlo aquí mismo.");
                    return;
                }
                cliente = new Cliente(rut, nombre, telefono, correo);
                clienteNuevo = true;
            }

            LocalDate fecha = (sesionEdicion != null && sesionEdicion.getFecha() != null)
                    ? sesionEdicion.getFecha()
                    : LocalDate.now();
            EstadoSesion estado = (sesionEdicion != null)
                    ? sesionEdicion.getEstado()
                    : EstadoSesion.RESERVADA;

            Sesion nuevaSesion;
            if ("GAMER".equals(tipo)) {
                nuevaSesion = new SesionGamer(codigo, cliente, puesto, fecha, horas, estado,
                        cmbCalidad.getValue(), chkAudifonos.isSelected());
            } else if ("OFICINA".equals(tipo)) {
                nuevaSesion = new SesionOficina(codigo, cliente, puesto, fecha, horas, estado, bn, color);
            } else {
                nuevaSesion = new SesionConsola(codigo, cliente, puesto, fecha, horas, estado,
                        cmbConsola.getValue(), controles);
            }

            if (clienteNuevo) {
                repository.registrarCliente(cliente);
            }

            try {
                if (sesionEdicion == null) {
                    repository.registrarSesion(nuevaSesion);
                } else {
                    repository.actualizarSesion(nuevaSesion);
                }
            } catch (DatoInvalidoException | PersistenciaException e) {
                if (clienteNuevo) {
                    // Evita dejar un cliente registrado sin sesión si falla el registro de la sesión
                    repository.cargarDatos();
                }
                throw e;
            }

            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarAlerta("Número inválido", "Revisa que puesto, horas, páginas y controles sean números enteros.");
        } catch (DatoInvalidoException e) {
            mostrarAlerta("Dato inválido", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta("Error de persistencia", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}