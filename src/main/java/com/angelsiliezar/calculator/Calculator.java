package com.angelsiliezar.calculator;

import javafx.application.Application;
import javafx.stage.Stage;
import com.angelsiliezar.calculator.utility.Path;
import com.angelsiliezar.calculator.utility.StageChange;

/**
 *
 * @author Angel SIliezar
 */
public class Calculator extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        //Crear el primer Stage que se quedará hasta ser remplzado
        StageChange.getInstance().changeStage(Path.PATH_VIEW_CALCULATOR, "Inicio de sesión");
    }
}
