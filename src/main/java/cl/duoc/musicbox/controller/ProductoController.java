package cl.duoc.musicbox.controller;

import cl.duoc.musicbox.dao.PersistenciaException;
import cl.duoc.musicbox.model.ProductoMusical;
import cl.duoc.musicbox.repository.MusicBoxRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class ProductoController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<ProductoMusical> tablaProductos;
    @FXML private TableColumn<ProductoMusical, String> colCodigo;
    @FXML private TableColumn<ProductoMusical, String> colTipo;
    @FXML private TableColumn<ProductoMusical, String> colTitulo;
    @FXML private TableColumn<ProductoMusical, String> colArtista;
    @FXML private TableColumn<ProductoMusical, String> colProveedor;
    @FXML private TableColumn<ProductoMusical, String> colEstado;
    @FXML private TableColumn<ProductoMusical, Number> colPrecioFinal;
    @FXML private Label lblMensaje;

    private final MusicBoxRepository repository = new MusicBoxRepository();
    private final ObservableList<ProductoMusical> listaProductos = FXCollections.observableArrayList();
    private FilteredList<ProductoMusical> listaFiltrada;

    @FXML
    private void initialize() {
        configurarTabla();
        configurarBusquedaEnTiempoReal();
        if (recargarTabla()) {
            mostrarMensaje(listaProductos.isEmpty()
                    ? "No hay productos musicales registrados."
                    : listaProductos.size() + " producto(s) cargado(s).");
        }
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colTitulo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitulo()));
        colArtista.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getArtista()));
        colProveedor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProveedor().getNombre()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colPrecioFinal.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().calcularPrecioFinal()));

        NumberFormat formatoPesos = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
        colPrecioFinal.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : "$" + formatoPesos.format(valor.doubleValue()));
            }
        });

        listaFiltrada = new FilteredList<>(listaProductos, p -> true);
        tablaProductos.setItems(listaFiltrada);
    }

    private void configurarBusquedaEnTiempoReal() {
        txtBuscar.textProperty().addListener((obs, anterior, nuevoTexto) -> {
            String filtro = (nuevoTexto == null) ? "" : nuevoTexto.trim().toLowerCase();
            listaFiltrada.setPredicate(producto -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean coincideCodigo = producto.getCodigo().toLowerCase().contains(filtro);
                boolean coincideProveedor = producto.getProveedor().getNombre().toLowerCase().contains(filtro);
                return coincideCodigo || coincideProveedor;
            });
        });
    }

    @FXML
    private void onNuevoProducto() {
        abrirFormularioSecundario(null);
    }

    @FXML
    private void onEditarProducto() {
        ProductoMusical seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un producto de la tabla para editarlo.");
            return;
        }
        abrirFormularioSecundario(seleccionado);
    }

    @FXML
    private void onEliminarProducto() {
        ProductoMusical seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un producto de la tabla para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el producto " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText(seleccionado.getTitulo() + " - " + seleccionado.getArtista());

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarProducto(seleccionado.getCodigo());
                recargarTabla();
                mostrarMensaje("Producto " + seleccionado.getCodigo() + " eliminado.");
            } catch (PersistenciaException e) {
                mostrarMensaje("Error al eliminar: " + e.getMessage());
            }
        }
    }

    private void abrirFormularioSecundario(ProductoMusical productoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/musicbox/view/formulario-producto-view.fxml"));
            Parent root = loader.load();

            FormularioProductoController controllerSecundario = loader.getController();
            controllerSecundario.inicializarDatos(repository, productoEditar);

            Stage stageSecundario = new Stage();
            stageSecundario.setTitle(productoEditar == null ? "Registrar Producto Musical" : "Editar Producto Musical");
            stageSecundario.initModality(Modality.APPLICATION_MODAL);

            Scene scene = new Scene(root);
            URL css = getClass().getResource("/cl/duoc/musicbox/css/estilos.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            stageSecundario.setScene(scene);
            URL icono = getClass().getResource("/cl/duoc/musicbox/img/icono.png");
            if (icono != null) {
                stageSecundario.getIcons().add(new Image(icono.toExternalForm()));
            }
            stageSecundario.showAndWait();

            if (controllerSecundario.isGuardadoExitoso()) {
                recargarTabla();
                mostrarMensaje(controllerSecundario.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private boolean recargarTabla() {
        try {
            listaProductos.setAll(repository.obtenerTodosLosProductos());
            return true;
        } catch (PersistenciaException e) {
            listaProductos.clear();
            mostrarMensaje("Error al leer la información: " + e.getMessage());
            return false;
        }
    }

    private void mostrarMensaje(String texto) {
        lblMensaje.setText(texto);
    }
}
