module com.angelsiliezar.calculator {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    opens com.angelsiliezar.calculator to javafx.fxml;
    exports com.angelsiliezar.calculator;

    opens com.angelsiliezar.calculator.controller to javafx.fxml;
}