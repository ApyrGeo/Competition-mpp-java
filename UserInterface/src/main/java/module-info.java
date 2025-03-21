module UserInterface {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires DataManipulation;

    opens mpp.gui.controllers to javafx.fxml;
    exports mpp.gui.controllers;

    opens mpp.gui to javafx.fxml;
    exports mpp.gui;
}