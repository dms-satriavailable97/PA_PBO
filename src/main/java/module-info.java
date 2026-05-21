module com.example.pa_pbo {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.pa_pbo to javafx.fxml;
    opens com.example.pa_pbo.controller to javafx.fxml;
    opens com.example.pa_pbo.model to javafx.base;
    opens com.example.pa_pbo.session to javafx.base;

    exports com.example.pa_pbo;
}
