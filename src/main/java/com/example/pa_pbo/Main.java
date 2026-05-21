package com.example.pa_pbo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/example/pa_pbo/view/login-view.fxml")
        );

        stage.setScene(new Scene(loader.load(),560, 380));
        stage.setTitle("Sistem Penyewaan Alat Camping - Login");
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
