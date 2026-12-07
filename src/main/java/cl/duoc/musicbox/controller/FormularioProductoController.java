package cl.duoc.musicbox.controller;

import cl.duoc.musicbox.dao.PersistenciaException;
import cl.duoc.musicbox.model.CD;
import cl.duoc.musicbox.model.ProductoMusical;
import cl.duoc.musicbox.model.Proveedor;
import cl.duoc.musicbox.model.Vinilo;
import cl.duoc.musicbox.repository.MusicBoxRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormularioProductoController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtArtista;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private TextField txtCantidadDiscos;
    @FXML private TextField txtCantidadCanciones;
    @FXML private ComboBox<Integer> cmbVelocidadRpm;

    @FXML private ComboBox<Proveedor> cmbProveedor;
    @FXML private CheckBox chkNuevoProveedor;
    @FXML private VBox boxNuevoProveedor;
    @FXML private TextField txtProvNombre;
    @FXML private TextField txtProvCorreo;
    @FXML private TextField txtProvTelefono;

    @FXML private Button btnGuardar;
    @FXML private Label lblError;

    private MusicBoxRepository repository;
    private ProductoMusical productoEnEdicion;
    private boolean guardadoExitoso = false;
    private String mensajeResultado = "";

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(ProductoMusical.TIPO_CD, ProductoMusical.TIPO_VINILO));
        cmbEstado.setItems(FXCollections.observableArrayList(ProductoMusical.ESTADOS_VALIDOS));
        cmbVelocidadRpm.setItems(FXCollections.observableArrayList(33, 45));

        cmbTipo.valueProperty().addListener((obs, viejo, nuevoTipo) -> actualizarCamposPorTipo(nuevoTipo));

        chkNuevoProveedor.selectedProperty().addListener((obs, viejo, esNuevo) -> {
            boxNuevoProveedor.setDisable(!esNuevo);
            cmbProveedor.setDisable(esNuevo);
        });

        actualizarCamposPorTipo(null);
        boxNuevoProveedor.setDisable(true);
    }

    public void inicializarDatos(MusicBoxRepository repository, ProductoMusical productoEditar) {
        this.repository = repository;
        this.productoEnEdicion = productoEditar;

        cargarProveedores();

        if (productoEditar == null) {
            lblTituloFormulario.setText("Registrar Nuevo Producto");
            cmbEstado.setValue(ProductoMusical.ESTADO_PENDIENTE);
            cmbEstado.setDisable(true);
        } else {
            lblTituloFormulario.setText("Editar Producto " + productoEditar.getCodigo());
            txtCodigo.setText(productoEditar.getCodigo());
            txtCodigo.setDisable(true);

            cmbTipo.setValue(productoEditar.getTipo());
            cmbTipo.setDisable(true);
            txtTitulo.setText(productoEditar.getTitulo());
            txtArtista.setText(productoEditar.getArtista());
            txtPrecioBase.setText(String.valueOf((int) productoEditar.getPrecioBase()));
            cmbEstado.setValue(productoEditar.getEstado());
            cmbEstado.setDisable(false);

            for (Proveedor p : cmbProveedor.getItems()) {
                if (p.getId() == productoEditar.getProveedor().getId()) {
                    cmbProveedor.setValue(p);
                    break;
                }
            }

            if (productoEditar instanceof CD cd) {
                txtCantidadDiscos.setText(String.valueOf(cd.getCantidadDiscos()));
                txtCantidadCanciones.setText(String.valueOf(cd.getCantidadCanciones()));
            } else if (productoEditar instanceof Vinilo vinilo) {
                txtCantidadDiscos.setText(String.valueOf(vinilo.getCantidadDiscos()));
                cmbVelocidadRpm.setValue(vinilo.getVelocidadRpm());
            }
        }
    }

    private void cargarProveedores() {
        try {
            cmbProveedor.setItems(FXCollections.observableArrayList(repository.obtenerTodosLosProveedores()));
        } catch (PersistenciaException e) {
            lblError.setText("Error al cargar proveedores: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        if (ProductoMusical.TIPO_CD.equals(tipo)) {
            txtCantidadDiscos.setDisable(false);
            txtCantidadCanciones.setDisable(false);
            cmbVelocidadRpm.setDisable(true);
            cmbVelocidadRpm.setValue(null);
        } else if (ProductoMusical.TIPO_VINILO.equals(tipo)) {
            txtCantidadDiscos.setDisable(false);
            txtCantidadCanciones.setDisable(true);
            txtCantidadCanciones.clear();
            cmbVelocidadRpm.setDisable(false);
        } else {
            txtCantidadDiscos.setDisable(true);
            txtCantidadCanciones.setDisable(true);
            cmbVelocidadRpm.setDisable(true);
        }
    }

    @FXML
    private void onGuardar() {
        try {
            Proveedor proveedor = obtenerORegistrarProveedor();
            ProductoMusical producto = construirProductoDesdeFormulario(proveedor);

            if (productoEnEdicion == null) {
                repository.registrarProducto(producto);
                mensajeResultado = "Producto " + producto.getCodigo() + " (" + producto.getTipo() + ") registrado correctamente.";
            } else {
                repository.actualizarProducto(producto);
                mensajeResultado = "Producto " + producto.getCodigo() + " actualizado correctamente.";
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private Proveedor obtenerORegistrarProveedor() {
        if (chkNuevoProveedor.isSelected()) {
            Proveedor nuevoProv = new Proveedor(
                    txtProvNombre.getText(),
                    txtProvCorreo.getText(),
                    txtProvTelefono.getText()
            );
            return repository.registrarProveedor(nuevoProv);
        } else {
            Proveedor seleccionado = cmbProveedor.getValue();
            if (seleccionado == null) {
                throw new IllegalArgumentException("Debe seleccionar un proveedor o registrar uno nuevo.");
            }
            return seleccionado;
        }
    }

    private ProductoMusical construirProductoDesdeFormulario(Proveedor proveedor) {
        String codigo = txtCodigo.getText();
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debe seleccionar CD o Vinilo.");
        }
        String titulo = txtTitulo.getText();
        String artista = txtArtista.getText();
        double precioBase = leerDouble(txtPrecioBase.getText(), "El precio base");
        String estado = cmbEstado.getValue();
        int discos = leerEntero(txtCantidadDiscos.getText(), "La cantidad de discos");

        if (ProductoMusical.TIPO_CD.equals(tipo)) {
            int canciones = leerEntero(txtCantidadCanciones.getText(), "La cantidad de canciones");
            return new CD(codigo, titulo, artista, precioBase, estado, proveedor, discos, canciones);
        } else {
            Integer rpm = cmbVelocidadRpm.getValue();
            if (rpm == null) {
                throw new IllegalArgumentException("Debe seleccionar 33 o 45 RPM.");
            }
            return new Vinilo(codigo, titulo, artista, precioBase, estado, proveedor, discos, rpm);
        }
    }

    private int leerEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " debe ser un número entero.");
        }
    }

    private double leerDouble(String texto, String campo) {
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " debe ser un número válido.");
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }
}
