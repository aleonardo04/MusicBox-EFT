package cl.duoc.musicbox;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.net.URL;

public class MusicBoxApp extends Application {

    private static final String VISTA_PRINCIPAL = "/cl/duoc/musicbox/view/producto-view.fxml";
    private static final String ESTILOS = "/cl/duoc/musicbox/css/estilos.css";

    @Override
    public void start(Stage stage) throws Exception {
        URL vista = MusicBoxApp.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }
        Parent root = FXMLLoader.load(vista);
        Scene scene = new Scene(root);

        URL css = MusicBoxApp.class.getResource(ESTILOS);
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("MusicBox - Gestión de Inventario");
        stage.setScene(scene);
        URL icono = MusicBoxApp.class.getResource("/cl/duoc/musicbox/img/icono.png");
        if (icono != null) {
            stage.getIcons().add(new Image(icono.toExternalForm()));
        }
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
