package comp.client;

import comp.client.controllers.LoginController;
import comp.client.controllers.MainMenuController;
import comp.network.jsonprotocol.CompetitionServicesJsonProxy;
import comp.network.protobuff.ProtoCompetitionProxy;
import comp.services.ICompetitionService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class StartJsonClient extends Application {
    private Stage primaryStage;

    private static int defaultPort = 55555;
    private static String defaultServer = "localhost";

    private static Logger logger = LogManager.getLogger(StartJsonClient.class);

    public void start(Stage primaryStage) throws Exception {
        logger.debug("In StartJsonClient");
        Properties clientProps = new Properties();
        try{
            clientProps.load(StartJsonClient.class.getResourceAsStream("/competitionclient.properties"));
            logger.info("Client properties loaded {}", clientProps);
            clientProps.list(System.out);
        } catch (IOException e){
            logger.error("Cannot load client properties: {}", e.getMessage());
            logger.debug("Looking for competitionclient.properties in folder {}",(new File(".")).getAbsolutePath());
            return;
        }

        String serverIP = clientProps.getProperty("chat.server.host", defaultServer);
        int serverPort = defaultPort;

        try{
            serverPort = Integer.parseInt(clientProps.getProperty("chat.server.port"));
        }
        catch(NumberFormatException e){
            logger.error("Wrong port number: {}", e.getMessage());
            logger.debug("Using default port {}", serverPort);
        }

        logger.info("Using server IP {}", serverIP);
        logger.info("Using server port {}", serverPort);


        //ICompetitionService server = new CompetitionServicesJsonProxy(serverIP, serverPort);
        ICompetitionService server = new ProtoCompetitionProxy(serverIP, serverPort);

        FXMLLoader loader = new FXMLLoader(
                getClass().getClassLoader().getResource("login.fxml")
        );
        Parent root = loader.load();

        LoginController loginController = loader.getController();
        loginController.setServer(server);

        FXMLLoader mainloader = new FXMLLoader(
                getClass().getClassLoader().getResource("mainmenu.fxml")
        );
        Parent mmroot = mainloader.load();

        MainMenuController mainMenuController = mainloader.getController();
        mainMenuController.setServer(server);

        loginController.setMainMenuController(mainMenuController);
        loginController.setParent(mmroot);

        primaryStage.setTitle("Login");
        primaryStage.setScene(new Scene(root, 300, 300));
        primaryStage.show();
    }
}
