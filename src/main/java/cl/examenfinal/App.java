package cl.examenfinal;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/cl/examenfinal/vista/OrdenEnvioView.fxml"));
        Parent root = loader.load();
        stage.setScene(new Scene(root, 900, 600));
        stage.setTitle("BiciLog");
        stage.show();
    }
}