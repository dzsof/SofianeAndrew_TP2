package ca.qc.bdeb.sim.sofianeandrew_tp2;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainJavaFx extends Application {
    @Override
    public void start(Stage stage) throws IOException {

        Scene scene = new Scene(, 320, 240);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }
}
