package comp.client.controllers;

import comp.model.User;
import comp.services.CompetitionException;
import comp.services.ICompetitionService;
import comp.services.exceptions.NoUserFoundException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoginController {
    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public Label errorMessage;

    private static Logger logger = LogManager.getLogger(LoginController.class);
    private MainMenuController mainMenuController;
    private ICompetitionService server;
    private Parent mainMenuParent;
    private User currentUser;

    @FXML
    public void initialize() {
        usernameField.setText("Marian");
        passwordField.setText("1234");
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
    public void setMainMenuController(MainMenuController mainMenuController) {
        this.mainMenuController = mainMenuController;
    }
    public void setParent(Parent parent) {
        this.mainMenuParent = parent;
    }

    public void handleLogin(ActionEvent actionEvent) {
        String name = usernameField.getText();
        String password = passwordField.getText();
        currentUser = new User(name, password);
        try{
            User u = server.login(currentUser, mainMenuController);
            setCurrentUser(u);
            redirectMainMenu();
        }catch(CompetitionException e){
            errorMessage.setText(e.getMessage());
        }
    }

    private void redirectMainMenu() {
        Stage stage = new Stage();
        stage.setTitle("Main Menu: " + currentUser.getName());
        stage.setScene(new Scene(mainMenuParent));

        stage.setOnCloseRequest(event -> {
            mainMenuController.logout();
            logger.debug("Closing application");
            System.exit(0);
        });
        stage.setWidth(1450);
        stage.setHeight(600);
        stage.show();
        mainMenuController.setUser(currentUser);
        mainMenuController.initAll();

        errorMessage.getScene().getWindow().hide();
    }

    public void setServer(ICompetitionService server) {
        this.server = server;
    }
}
