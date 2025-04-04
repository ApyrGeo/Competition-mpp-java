package comp.client;


import comp.persistance.*;
import comp.persistance.DB.*;
import comp.services.CompetitionService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import comp.client.controllers.LoginController;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Properties dbProps = new Properties();
        try {
            dbProps.load(new FileInputStream("../db.properties"));
        } catch (IOException e) {
            System.out.println("Could not load db.properties" + e);
        }

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/comp/client/login.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);

        LoginController loginController = fxmlLoader.getController();
        UserRepository ur = new UserDBRepository(dbProps);
        ChallengeRepository cr = new ChallengeDBRepository(dbProps);
        KidRepository kr = new KidDBRepository(dbProps);
        RegistrationRepository rr = new RegistrationDBRepository(dbProps);
        loginController.setUserService(new CompetitionService(kr, cr, rr, ur));

        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        Application.launch();
    }
}