package comp.client.controllers;

import comp.services.CompetitionService;
import comp.services.exceptions.NoUserFoundException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import comp.client.HelloApplication;


import java.io.IOException;

public class LoginController {
    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    public Label errorMessage;
    CompetitionService service;

    @FXML
    public void initialize() {
        usernameField.setText("Marian");
        passwordField.setText("1234");
    }
    public void setUserService(CompetitionService userService) {
        this.service = userService;
    }
    public void handleLogin(ActionEvent actionEvent) {
        try{
            service.validateUser(usernameField.getText(), passwordField.getText());
            redirectMainMenu();
        }catch(NoUserFoundException e){
            errorMessage.setText(e.getMessage());
        }
    }

    private void redirectMainMenu() {
        try {
            Stage stage = new Stage();

            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("mainmenu.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 320, 240);

            MainMenuController mainMenuController = fxmlLoader.getController();
            mainMenuController.setServices(this.service);
            mainMenuController.initAll();


            stage.setHeight(600);
            stage.setWidth(1500);
            stage.setTitle("Main Menu");
            stage.setScene(scene);
            stage.show();

            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            currentStage.close();
        }catch(IOException e){
            System.out.println("Could not load mainmenu.fxml" + e);
        }
    }
}
