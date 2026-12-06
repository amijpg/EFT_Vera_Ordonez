package cl.duoc.arte.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

// Esta clase abre la primera ventana de la aplicación. Extiende Application, que es lo que necesita JavaFX para saber que esto es una app con ventanas.
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource("/style.css").toExternalForm());

        stage.setTitle("ArteMuro | Órdenes de decoración");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}