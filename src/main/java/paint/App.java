package paint;


import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.Scene;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.input.*;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.stage.Stage;

import java.util.ArrayList;


public final class App extends Application {
    public static final ColorPicker drawColorSelector = new ColorPicker();
    public static final ColorPicker backgroundColorSelector = new ColorPicker();
    public static final ComboBox<String> drawThicknessSelector = new ComboBox<>(
            FXCollections.observableArrayList(
                    "1",
                    "3",
                    "5",
                    "10",
                    "15",
                    "20",
                    "30",
                    "40",
                    "50"
            )
    );
    public static final ComboBox<String> drawModeSelector = new ComboBox<>(
            FXCollections.observableArrayList(
                    "Brush",
                    "Line",
                    "Filled rectangle",
                    "Bordered rectangle",
                    "Filled circle",
                    "Bordered circle",
                    "Eraser",
                    "Filled ellipse",
                    "Bordered ellipse"
            )
    );

    public static final Group canvas = new Group();
    public static final HBox interfaceHBox = new HBox(
            App.drawColorSelector,
            App.backgroundColorSelector,
            App.drawModeSelector,
            App.drawThicknessSelector
    );
    public static final Group interface_ = new Group(App.interfaceHBox);
    public static final Group rootGroup = new Group(App.canvas, App.interface_);
    public static final PerspectiveCamera mainCamera = new PerspectiveCamera();
    public static final Scene mainScene = new Scene(App.rootGroup);

    public static XY mouseLastPressPos;
    public static XY mouseLastDragPos;

    public static Line lastLine = new Line();
    public static Rectangle lastFilledRectangle = new Rectangle();
    public static Rectangle lastBorderedRectangle = new Rectangle();
    public static Circle lastFilledCircle = new Circle();
    public static Circle lastBorderedCircle = new Circle();
    public static Ellipse lastFilledEllipse = new Ellipse();
    public static Ellipse lastBorderedEllipse = new Ellipse();

    public static ArrayList<Line> erasers = new ArrayList<>();

    public static double drawThickness = 5;
    public static Mode drawMode = Mode.BRUSH;
    public static Color drawColor = Color.web("#000");
    public static Color backgroundColor = Color.web("#fff");
    public static double zoomSpeed = 1;
    public static double moveSpeed = 1;


    @Override
    public void start(Stage stage) {
        App.mainScene.setCamera(App.mainCamera);
        App.mainScene.setFill(App.backgroundColor);
        App.interfaceHBox.setSpacing(10);
        App.drawColorSelector.setValue(App.drawColor);
        App.drawColorSelector.setOnAction(event -> App.drawColor = App.drawColorSelector.getValue());
        App.backgroundColorSelector.setValue(App.backgroundColor);
        App.backgroundColorSelector.setOnAction(event -> {
            App.backgroundColor = App.backgroundColorSelector.getValue();
            App.mainScene.setFill(App.backgroundColor);
            App.erasers.forEach(eraser -> eraser.setStroke(App.backgroundColor));
        });
        App.drawThicknessSelector.setValue("5");
        App.drawThicknessSelector.setOnAction(event -> {
            App.drawThickness = Integer.parseInt(App.drawThicknessSelector.getValue());
        });
        App.drawModeSelector.setValue("Brush");
        App.drawModeSelector.setOnAction(event -> {
            if (App.drawModeSelector.getValue().equals("Brush")) {
                App.drawMode = Mode.BRUSH;
            } else if (App.drawModeSelector.getValue().equals("Line")) {
                App.drawMode = Mode.LINE;
            } else if (App.drawModeSelector.getValue().equals("Filled rectangle")) {
                App.drawMode = Mode.FILLED_RECTANGLE;
            } else if (App.drawModeSelector.getValue().equals("Bordered rectangle")) {
                App.drawMode = Mode.BORDERED_RECTANGLE;
            } else if (App.drawModeSelector.getValue().equals("Filled circle")) {
                App.drawMode = Mode.FILLED_CIRCLE;
            } else if (App.drawModeSelector.getValue().equals("Bordered circle")) {
                App.drawMode = Mode.BORDERED_CIRCLE;
            } else if (App.drawModeSelector.getValue().equals("Eraser")) {
                App.drawMode = Mode.ERASER;
            } else if (App.drawModeSelector.getValue().equals("Filled ellipse")) {
                App.drawMode = Mode.FILLED_ELLIPSE;
            } else if (App.drawModeSelector.getValue().equals("Bordered ellipse")) {
                App.drawMode = Mode.BORDERED_ELLIPSE;
            }
        });

        App.mainScene.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode().equals(KeyCode.F11)) {
                stage.setFullScreen(!stage.fullScreenProperty().get());
            }
        });
        App.mainScene.addEventHandler(ScrollEvent.SCROLL, event -> {
            double translate = mainCamera.getTranslateZ()-event.getDeltaY()*App.zoomSpeed;
            App.mainCamera.setTranslateZ(translate);
            App.interface_.getChildren().forEach(node -> node.setTranslateZ(translate));
        });
        App.mainScene.addEventHandler(MouseEvent.MOUSE_PRESSED, event -> {
            App.mouseLastPressPos = new XY(event.getSceneX(), event.getSceneY());
            if (event.getButton().equals(MouseButton.PRIMARY)) {
                if (App.drawMode.isBrush()) {
                    Line line = new Line(
                            event.getSceneX(),
                            event.getSceneY(),
                            event.getSceneX(),
                            event.getSceneY()
                    );
                    line.setStrokeWidth(App.drawThickness);
                    line.setStroke(App.drawColor);
                    line.setStrokeLineCap(StrokeLineCap.ROUND);
                    App.canvas.getChildren().add(line);
                } else if (App.drawMode.isLine()) {
                    App.lastLine = new Line(
                            event.getSceneX(), event.getSceneY(),
                            event.getSceneX(), event.getSceneY()
                    );
                    App.lastLine.setStrokeWidth(App.drawThickness);
                    App.lastLine.setStroke(App.drawColor);
                    App.lastLine.setStrokeLineCap(StrokeLineCap.ROUND);
                    App.canvas.getChildren().add(App.lastLine);
                } else if (App.drawMode.isFilledRectangle()) {
                    App.lastFilledRectangle = new Rectangle();
                    App.lastFilledRectangle.setX(event.getSceneX());
                    App.lastFilledRectangle.setY(event.getSceneY());
                    App.lastFilledRectangle.setFill(App.drawColor);
                    App.canvas.getChildren().add(App.lastFilledRectangle);
                } else if (App.drawMode.isBorderedRectangle()) {
                    App.lastBorderedRectangle = new Rectangle();
                    App.lastBorderedRectangle.setX(event.getSceneX());
                    App.lastBorderedRectangle.setY(event.getSceneY());
                    App.lastBorderedRectangle.setFill(Color.TRANSPARENT);
                    App.lastBorderedRectangle.setStroke(App.drawColor);
                    App.lastBorderedRectangle.setStrokeWidth(App.drawThickness);
                    App.canvas.getChildren().add(App.lastBorderedRectangle);
                } else if (App.drawMode.isFilledCircle()) {
                    App.lastFilledCircle = new Circle();
                    App.lastFilledCircle.setCenterX(event.getSceneX());
                    App.lastFilledCircle.setCenterY(event.getSceneY());
                    App.lastFilledCircle.setFill(App.drawColor);
                    App.canvas.getChildren().add(App.lastFilledCircle);
                } else if (App.drawMode.isBorderedCircle()) {
                    App.lastBorderedCircle = new Circle();
                    App.lastBorderedCircle.setCenterX(event.getSceneX());
                    App.lastBorderedCircle.setCenterY(event.getSceneY());
                    App.lastBorderedCircle.setFill(Color.TRANSPARENT);
                    App.lastBorderedCircle.setStroke(App.drawColor);
                    App.lastBorderedCircle.setStrokeWidth(App.drawThickness);
                    App.canvas.getChildren().add(App.lastBorderedCircle);
                } else if (App.drawMode.isFilledEllipse()) {
                    App.lastFilledEllipse = new Ellipse();
                    App.lastFilledEllipse.setCenterX(event.getSceneX());
                    App.lastFilledEllipse.setCenterY(event.getSceneY());
                    App.lastFilledEllipse.setFill(App.drawColor);
                    App.canvas.getChildren().add(App.lastFilledEllipse);
                } else if (App.drawMode.isBorderedEllipse()) {
                    App.lastBorderedEllipse = new Ellipse();
                    App.lastBorderedEllipse.setCenterX(event.getSceneX());
                    App.lastBorderedEllipse.setCenterY(event.getSceneY());
                    App.lastBorderedEllipse.setFill(Color.TRANSPARENT);
                    App.lastBorderedEllipse.setStroke(App.drawColor);
                    App.lastBorderedEllipse.setStrokeWidth(App.drawThickness);
                    App.canvas.getChildren().add(App.lastBorderedEllipse);
                }
            }
        });
        App.mainScene.addEventHandler(MouseEvent.MOUSE_DRAGGED, event -> {
            if (!event.getButton().equals(MouseButton.SECONDARY)) {return;}
            System.out.println(event.getSceneX() + "   " + App.mainCamera.getTranslateX());
            App.mainCamera.setTranslateX((-event.getSceneX())*App.moveSpeed+App.mainCamera.getTranslateX());
            // App.mainCamera.setTranslateY((App.mouseLastPressPos.y()-event.getSceneY())*Settings.moveSpeed+App.mainCamera.getTranslateY());
        });
        App.mainScene.addEventHandler(MouseEvent.MOUSE_DRAGGED, event -> {
            if (!event.getButton().equals(MouseButton.PRIMARY)) {return;}
            if (App.drawMode.isBrush()) {
                if (App.mouseLastDragPos == null) {
                    App.mouseLastDragPos = new XY(event.getSceneX(), event.getSceneY());
                } else {
                    Line line = new Line(
                            App.mainCamera.getTranslateX() + App.mouseLastDragPos.x(),
                            App.mainCamera.getTranslateY() + App.mouseLastDragPos.y(),
                            App.mainCamera.getTranslateX() + event.getSceneX(),
                            App.mainCamera.getTranslateY() + event.getSceneY()
                    );
                    line.setStrokeWidth(App.drawThickness);
                    line.setStroke(App.drawColor);
                    line.setStrokeLineCap(StrokeLineCap.ROUND);
                    App.canvas.getChildren().add(line);
                }
            } else if (App.drawMode.isLine()) {
                App.lastLine.setEndX(event.getSceneX());
                App.lastLine.setEndY(event.getSceneY());
            } else if (App.drawMode.isFilledRectangle()) {
                if (App.lastFilledRectangle.getX() > event.getSceneX()) {
                    App.lastFilledRectangle.setWidth(App.mouseLastPressPos.x()-event.getSceneX());
                } else {App.lastFilledRectangle.setWidth(event.getSceneX()-App.mouseLastPressPos.x());}
                if (App.lastFilledRectangle.getY() > event.getSceneY()) {
                    App.lastFilledRectangle.setHeight(App.mouseLastPressPos.y()-event.getSceneY());
                } else {App.lastFilledRectangle.setHeight(event.getSceneY()-App.mouseLastPressPos.y());}
            } else if (App.drawMode.isBorderedRectangle()) {
                if (App.lastBorderedRectangle.getX() > event.getSceneX()) {
                    App.lastBorderedRectangle.setWidth(App.mouseLastPressPos.x()-event.getSceneX());
                } else {App.lastBorderedRectangle.setWidth(event.getSceneX()-App.mouseLastPressPos.x());}
                if (App.lastBorderedRectangle.getY() > event.getSceneY()) {
                    App.lastBorderedRectangle.setHeight(App.mouseLastPressPos.y()-event.getSceneY());
                } else {App.lastBorderedRectangle.setHeight(event.getSceneY()-App.mouseLastPressPos.y());}
            } else if (App.drawMode.isFilledCircle()) {
                App.lastFilledCircle.setRadius(Math.abs(Math.sqrt(
                        (
                                event.getSceneX()-App.mouseLastPressPos.x()
                        )*(
                                event.getSceneX()-App.mouseLastPressPos.x()
                        )+(
                                event.getSceneY()-App.mouseLastPressPos.y()
                        )*(
                                event.getSceneY()-App.mouseLastPressPos.y()
                        )
                )));
            } else if (App.drawMode.isBorderedCircle()) {
                App.lastBorderedCircle.setRadius(Math.abs(Math.sqrt(
                        (
                                event.getSceneX()-App.mouseLastPressPos.x()
                        )*(
                                event.getSceneX()-App.mouseLastPressPos.x()
                        )+(
                                event.getSceneY()-App.mouseLastPressPos.y()
                        )*(
                                event.getSceneY()-App.mouseLastPressPos.y()
                        )
                )));
            } else if (App.drawMode.isEraser()) {
                if (App.mouseLastDragPos == null) {
                    App.mouseLastDragPos = new XY(event.getSceneX(), event.getSceneY());
                } else {
                    Line line = new Line(
                            App.mainCamera.getTranslateX() + App.mouseLastDragPos.x(),
                            App.mainCamera.getTranslateY() + App.mouseLastDragPos.y(),
                            App.mainCamera.getTranslateX() + event.getSceneX(),
                            App.mainCamera.getTranslateY() + event.getSceneY()
                    );
                    line.setStrokeWidth(App.drawThickness);
                    line.setStroke(App.backgroundColor);
                    App.erasers.add(line);
                    App.canvas.getChildren().add(line);
                }
            } else if (App.drawMode.isFilledEllipse()) {
                App.lastFilledEllipse.setRadiusX(Math.abs(App.mouseLastPressPos.x()-event.getSceneX()));
                App.lastFilledEllipse.setRadiusY(Math.abs(App.mouseLastPressPos.y()-event.getSceneY()));
            } else if (App.drawMode.isBorderedEllipse()) {
                App.lastBorderedEllipse.setRadiusX(Math.abs(App.mouseLastPressPos.x()-event.getSceneX()));
                App.lastBorderedEllipse.setRadiusY(Math.abs(App.mouseLastPressPos.y()-event.getSceneY()));
            }
            App.mouseLastDragPos = new XY(event.getSceneX(), event.getSceneY());
        });
        App.mainScene.addEventHandler(MouseEvent.MOUSE_RELEASED, event -> {
            App.mouseLastDragPos = null;
        });

        stage.setTitle("Paint");
        stage.setScene(App.mainScene);
        stage.setWidth(700);
        stage.setHeight(500);
        stage.show();
    }
}
