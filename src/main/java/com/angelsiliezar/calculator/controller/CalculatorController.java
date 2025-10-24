package com.angelsiliezar.calculator.controller;

import java.net.URL;

import java.util.Arrays;
import java.util.EmptyStackException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.UnaryOperator;
import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import com.angelsiliezar.calculator.utility.Path;
import com.angelsiliezar.calculator.utility.HierarchyOperation;

/**
 *
 * @author Angel SIliezar
 */
public class CalculatorController implements Initializable {

    private double previusX, previusY;
    private boolean isPressedPower;
    private Stage stage;
    private AudioClip mediaBHover;
    private Map<KeyCode, Button> btnMap;
    private Button[] btnSpecialMap;
    private HierarchyOperation hO;

    @FXML
    private AnchorPane root;
    @FXML
    private GridPane gridPButton;
    @FXML
    private Button btnOne, btnTwo, btnThree, btnFour, btnFive, btnSix, btnSeven,
            btnEight, btnNine, btnZero, btnPeriod, btnBackSpace, btnPlus,
            btnSub, btnMultiply, btnDivide, btnLP, btnRP, btnOff, btnEqual,
            btnAC, btnANS, btnPower;
    @FXML
    private TextField txtInput;
    @FXML
    private Label lblResult, lblError;

    @FXML
    private void initChangePosition(MouseEvent event) {
        previusX = event.getSceneX(); //Almacenamos las posiciones actuales
        previusY = event.getSceneY();
    }

    @FXML
    private void endingChangePosition(MouseEvent event) {
        stage.setX(event.getScreenX() - previusX);
        stage.setY(event.getScreenY() - previusY);
    }

    @FXML
    private void playMedia(MouseEvent event) {
        //Reproducir sonido al pasar el mouse por un botón especial.
        mediaBHover.stop();
        mediaBHover.setVolume(0.05);
        mediaBHover.play();
    }

    @FXML
    private void keyPress(KeyEvent event) {
        Button button = btnMap.get(event.getCode()); //obtiene el boton presionado

        if (!event.isAltDown()) {
            if (button != null) {
                button = button.getId().equals("btnEight") && event.isShiftDown() ? btnLP : button;
                button = button.getId().equals("btnNine") && event.isShiftDown() ? btnRP : button;
                button.arm();
                button.fire();
            }
        } else if ((isPressedPower == true) && (event.getCode() == KeyCode.NUMPAD4)) {
            button = btnPower;
            button.arm();
            button.fire();
        }

        if (event.getCode() == KeyCode.NUMPAD9) {
            isPressedPower = true;
        }
    }

    @FXML
    private void keyReleased(KeyEvent event) {
        Button button = btnMap.get(event.getCode()); //obtiene el boton presionado

        if ((isPressedPower == true) && (event.getCode() == KeyCode.NUMPAD4)) {
            isPressedPower = false;
            btnPower.disarm();
        }

        if (!event.isAltDown()) {
            if (button != null) {
                button = button.getId().equals("btnEight") && event.isShiftDown() ? btnLP : button;
                button = button.getId().equals("btnNine") && event.isShiftDown() ? btnRP : button;
                button.disarm();
            }
        }
    }

    @FXML
    private void deleteText(MouseEvent event) {
        String text = txtInput.getText();
        //Elimina texto si no esta vacío y toma ANS como una sola expresión
        if (!text.isEmpty()) {
            if (text.endsWith("ANS")) {
                txtInput.deleteText(text.length() - 3, text.length());
                return;
            }
            txtInput.deleteText(text.length() - 1, text.length());
        }
    }

    @FXML
    private void offCalculator(MouseEvent event) {
        Media media = new Media(getClass().getResource(Path.PATH_SHUTDOWN_AUDIO).toExternalForm());
        MediaPlayer mediaOff = new MediaPlayer(media);
        mediaOff.setVolume(0.5);

        for (Button button : btnSpecialMap) {
            button.setOnMouseEntered(null);
        }
        mediaOff.setOnReady(new Runnable() {
            @Override
            public void run() {
                FadeTransition fD = new FadeTransition(mediaOff.getTotalDuration(), root);
                fD.setFromValue(1);
                fD.setToValue(0);

                mediaOff.setOnEndOfMedia(new Runnable() {
                    @Override
                    public void run() {
                        System.exit(0);
                    }
                });

                fD.play();
                mediaOff.play();
            }
        });
    }

    @FXML
    private void addText(ActionEvent event) {
        //Obtener el botón
        Button button = (Button) event.getSource();
        //Si es el boton x^2 cambiar el texto por ^
        String text = button.getId().equals("btnPower") ? "^" : button.getText();
        text = button.getId().equals("btnSquirt") ? "√" : text;
        text = button.getId().equals("btnF") ? "!" : text;
        text = button.getId().equals("btnABS") ? "abs(" : text;

        int carentP = txtInput.getCaretPosition();
        String textPrevius = txtInput.getText();
        txtInput.setText(textPrevius.substring(0, carentP) + text + textPrevius.substring(carentP));
        txtInput.positionCaret(carentP + text.length());
    }

    @FXML
    private void specialFunction(ActionEvent event) {
        Button button = (Button) event.getSource();

        switch (button.getId()) {
            case "btnNegative":
                lblResult.setText(String.valueOf(hO.changeNegativeAns()));
                break;
            case "btnDO":
                String input = "1÷(" + txtInput.getText() + ")";
                hO.tokenizing(input);
                txtInput.setText(input);
                lblResult.setText(String.valueOf(hO.getAns()));
                break;
            case "btnMC":
                hO.setAns(0);
                lblResult.setText(String.valueOf(hO.getAns()));
                break;
            case "btnMR":
                txtInput.setText(String.valueOf(hO.getAns()));
                break;
            case "btnMPlus":
                hO.tokenizing("(" + txtInput.getText() + ")+" + hO.getAns());
                lblResult.setText(String.valueOf(hO.getAns()));
                break;
            case "btnMSub":
                hO.tokenizing(hO.getAns() + "-(" + txtInput.getText() + ")");
                lblResult.setText(String.valueOf(hO.getAns()));
                break;
        }
    }
    

    private void setupButtonList() {
        btnMap = new HashMap<>();
        btnSpecialMap = new Button[]{btnEqual, btnAC, btnANS, btnBackSpace};

        btnMap.put(KeyCode.DIGIT1, btnOne);
        btnMap.put(KeyCode.NUMPAD1, btnOne);
        btnMap.put(KeyCode.DIGIT2, btnTwo);
        btnMap.put(KeyCode.NUMPAD2, btnTwo);
        btnMap.put(KeyCode.DIGIT3, btnThree);
        btnMap.put(KeyCode.NUMPAD3, btnThree);
        btnMap.put(KeyCode.DIGIT4, btnFour);
        btnMap.put(KeyCode.NUMPAD4, btnFour);
        btnMap.put(KeyCode.DIGIT5, btnFive);
        btnMap.put(KeyCode.NUMPAD5, btnFive);
        btnMap.put(KeyCode.DIGIT6, btnSix);
        btnMap.put(KeyCode.NUMPAD6, btnSix);
        btnMap.put(KeyCode.DIGIT7, btnSeven);
        btnMap.put(KeyCode.NUMPAD7, btnSeven);
        btnMap.put(KeyCode.DIGIT8, btnEight);
        btnMap.put(KeyCode.NUMPAD8, btnEight);
        btnMap.put(KeyCode.DIGIT9, btnNine);
        btnMap.put(KeyCode.NUMPAD9, btnNine);
        btnMap.put(KeyCode.DIGIT0, btnZero);
        btnMap.put(KeyCode.NUMPAD0, btnZero);
        btnMap.put(KeyCode.DECIMAL, btnPeriod);
        btnMap.put(KeyCode.PERIOD, btnPeriod);
        btnMap.put(KeyCode.PERIOD, btnPeriod);
        btnMap.put(KeyCode.BACK_SPACE, btnBackSpace);
        btnMap.put(KeyCode.DIVIDE, btnDivide);
        btnMap.put(KeyCode.MULTIPLY, btnMultiply);
        btnMap.put(KeyCode.PLUS, btnPlus);
        btnMap.put(KeyCode.ADD, btnPlus);
        btnMap.put(KeyCode.SUBTRACT, btnSub);
        btnMap.put(KeyCode.MINUS, btnSub);
        btnMap.put(KeyCode.LEFT_PARENTHESIS, btnLP);
        btnMap.put(KeyCode.MINUS, btnSub);
        btnMap.put(KeyCode.LEFT_PARENTHESIS, btnLP);
        btnMap.put(KeyCode.RIGHT_PARENTHESIS, btnRP);
        btnMap.put(KeyCode.ENTER, btnEqual);
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void setupInput() {
        UnaryOperator<TextFormatter.Change> filter = new UnaryOperator<TextFormatter.Change>() {
            //Establecer filtro para el ingreso de datos.
            @Override
            public TextFormatter.Change apply(TextFormatter.Change event) {
                if (event.getControlNewText().matches("^[0-9-+|×÷!πe√^%()[abs][ANS]]*\\.?[0-9-+π×÷√e[abs]!^%()[ANS]]*$")) {
                    return event;
                }
                return null;
            }
        };
        //Hacer que tome ANS como una sola expresión
        txtInput.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                if (event.getCode() == KeyCode.BACK_SPACE) {
                    String text = txtInput.getText();

                    if (text.endsWith("ANS")) {
                        event.consume();
                        txtInput.deleteText(text.length() - 3, text.length());
                    }

                }
            }
        });
        txtInput.setTextFormatter(new TextFormatter<>(filter));
    }

    private void setupButtonOff() {
        ImageView imageVOff = new ImageView(new Image(getClass().getResourceAsStream(Path.PATH_IMG_OFF)));
        imageVOff.setFitHeight(25);
        imageVOff.setFitWidth(25);
        btnOff.setGraphic(imageVOff);
    }

    @FXML
    private void calculateResult(ActionEvent event) {
        try {
            isPressedPower = false;
            hO.tokenizing(txtInput.getText());
            lblResult.setText(String.valueOf(hO.getAns()));

        } catch (EmptyStackException e) {

            lblError.setText("¡ERROR SINTÁTICO!\n"
                    + "Revisa la entrada de datos 😢");
            lblError.setVisible(true);
            setDisableNodes(true, gridPButton, btnAC, lblError);
        } catch (ArithmeticException e) {

            lblError.setText("¡ERROR MATEMÁTICO!\n"
                    + "Revisa la entrada de datos 😢");
            lblError.setVisible(true);
            setDisableNodes(true, gridPButton, btnAC, lblError);
        }
    }

    private void setDisableNodes(Boolean status, Node... excludeNode) {
        List<Node> excludeNodeList = Arrays.asList(excludeNode);
        //Si l lista de nodos contiene el gridPane de botones desactiva todos los botones excepto el que necesitamos
        if (excludeNodeList.contains(gridPButton)) {
            for (Node node : gridPButton.getChildren()) {
                if (node != btnAC) {
                    node.setDisable(status);
                }
            }
        }

        //Obtenemos todos los nodos de la escena, si encuentra uno excluido se salta la instruccion
        for (Node node : root.getChildren()) {
            if (!excludeNodeList.contains(node)) {
                node.setDisable(status);
            }

        }
    }

    @FXML
    private void allClear(ActionEvent event) {
        txtInput.setText("");
        lblResult.setText("");
        //Si esta visible el mensaje de error ocultarlo y activar los nodos
        if (lblError.isVisible()) {
            setDisableNodes(false, gridPButton);
            lblError.setVisible(false);
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupButtonList();
        setupInput();
        setupButtonOff();

        txtInput.addEventFilter(KeyEvent.KEY_TYPED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                event.consume();
            }
        });
        hO = HierarchyOperation.getInstance();
        mediaBHover = new AudioClip(getClass().getResource(Path.PATH_BUTTON_HOVER).toExternalForm());
    }
}
