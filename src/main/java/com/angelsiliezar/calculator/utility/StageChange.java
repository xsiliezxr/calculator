package com.angelsiliezar.calculator.utility;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import com.angelsiliezar.calculator.controller.CalculatorController;

/**
 *
 * @author Angel SIliezar
 */
public class StageChange {
    //Clase para cambiar de ventana

    private static StageChange instance;
    private Stage previousStage;

    private StageChange() {
    }

    public static synchronized StageChange getInstance() {
        instance = instance == null ? new StageChange() : instance;
        return instance;
    }

    public void changeStage(String pathFXML, String tittle) {
        try {
            FXMLLoader load = new FXMLLoader(getClass().getResource(pathFXML));
            Parent parent = load.load();
            Stage stage = new Stage();
            Scene scene = new Scene(parent);
            previousStage = stage;

            if (previousStage != null) {
                previousStage.close();
                //El stage sea transparente
                CalculatorController cC = load.getController();
                scene.setFill(null);
                stage.initStyle(StageStyle.TRANSPARENT);
                cC.setStage(stage);
            }

            stage.setTitle(tittle);
            stage.getIcons().add(new Image(getClass().getResourceAsStream(Path.PATH_IMG_ICON)));
            stage.setScene(scene);
            stage.setMinHeight(550);
            stage.setMinWidth(450);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error al cargar archivo FXML: " + e.getMessage());
        }
    }

}
