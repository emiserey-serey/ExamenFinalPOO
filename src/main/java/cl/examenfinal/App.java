package cl.examenfinal;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        stage.setScene(new Scene(new Label("ExamenFinalPOO funcionando"), 400, 200));
        stage.setTitle("Examen Final POO");
        stage.show();
    }
}
