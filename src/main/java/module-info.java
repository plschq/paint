module paint {

    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens paint to javafx.fxml;
    exports paint;

}
