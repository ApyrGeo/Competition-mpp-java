package comp.client.controllers;

import comp.model.hibernate.Kid;
import comp.model.hibernate.User;
import comp.model.Challenge;
import comp.model.Registration;
import comp.model.AgeGroup;
import comp.model.ChallengeLength;
import comp.services.CompetitionException;
import comp.services.ICompetitionObserver;
import comp.services.ICompetitionService;
import comp.services.exceptions.NoKidFoundException;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class MainMenuController implements Initializable, ICompetitionObserver {
    @FXML
    public ComboBox<Challenge> challengeComboBox;
    @FXML
    public TableView countsTable;
    @FXML
    public TextField nameField;
    @FXML
    public TextField cnpField;
    @FXML
    public TextField searchField;
    @FXML
    public TableView registrationTable;
    public ComboBox ageComboBox;
    public Button logoutBtn;

    private static Logger logger = LogManager.getLogger(MainMenuController.class);
    private final ObservableList<Challenge> challenges = FXCollections.observableArrayList();
    public Label loadingLabel;
    private ICompetitionService server;
    private User user;

    public void initAll() {
        Platform.runLater(() -> {
            initComboBox();
            initCountsTable();
            initRegistrationTable();
            loadingLabel.setText("");
            loadingLabel.setStyle("-fx-font-size: 0;");
        });

        searchField.addEventHandler(javafx.scene.input.KeyEvent.KEY_RELEASED, _ -> {
            refreshRegistrationsTable(null);
        });

        ageComboBox.setOnAction(event -> {
            refreshRegistrationsTable(null);
        });
    }

    private void initComboBox() {
        challenges.setAll(server.getChallenges());
        challengeComboBox.setItems(challenges);

        ageComboBox.getItems().setAll(AgeGroup.values());
        ageComboBox.getItems().add("-");
        ageComboBox.setValue("-");

    }

    private void initCountsTable() {
        TableColumn<Map.Entry<String, Long>, String> nameColumn = new TableColumn<>("Name");
        TableColumn<Map.Entry<String, Long>, Long> countColumn = new TableColumn<>("Number of registrations ");

        nameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getKey()));
        countColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getValue()));

        countsTable.getColumns().setAll(nameColumn, countColumn);

        refreshCountsTable(null);
    }

    private void initRegistrationTable() {
        TableColumn<Registration, String> nameColumn = new TableColumn<>("Kid Name");
        TableColumn<Registration, String> cnpColumn = new TableColumn<>("CNP");
        TableColumn<Registration, Integer> challengeColumn = new TableColumn<>("Challenge");
        TableColumn<Registration, String> ageGroup = new TableColumn<>("Age Group");
        TableColumn<Registration, String> length = new TableColumn<>("Length");

        nameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getKid().getName()));
        cnpColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getKid().getCNP()));
        challengeColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getChallenge().getId()));
        ageGroup.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getChallenge().getAgeGroup().toString()));
        length.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getChallenge().getChallengeLength().toString()));

        registrationTable.getColumns().setAll(nameColumn, cnpColumn, challengeColumn, ageGroup, length);

        refreshRegistrationsTable(null);
    }
    private void refreshCountsTable(Map<String, Long> counts) {
        Map<String, Long> registrationCounts = counts == null ? server.getRegistrationCounts() : counts;
        ObservableList<Map.Entry<String, Long>> items = FXCollections.observableArrayList(registrationCounts.entrySet());
        countsTable.setItems(items);
    }
    private void refreshRegistrationsTable(Registration[] regs) {

        List<Registration> registrations = null;
        if(regs != null){
            registrations = Arrays.stream(regs).toList();
            registrationTable.setItems(FXCollections.observableArrayList(registrations));
            return;
        }

        if(searchField.getText().isEmpty() && ageComboBox.getValue() == "-") {
            registrations = server.getRegistrations("", "");
        }

        else if (ageComboBox.getValue() == "-" && !searchField.getText().isEmpty()) {
            registrations = server.getRegistrations(searchField.getText(), "");
        }

        else if (searchField.getText().isEmpty() && ageComboBox.getValue() != "-") {
            registrations = server.getRegistrations("", ageComboBox.getValue().toString());
        }
        else {
            registrations = server.getRegistrations(searchField.getText(), ageComboBox.getValue().toString());
        }
        registrationTable.setItems(FXCollections.observableArrayList(registrations));
    }

    @FXML
    public void handleAddRegistration(ActionEvent actionEvent) {
        String name = nameField.getText();
        String cnp = cnpField.getText();
        Challenge challenge = challengeComboBox.getValue();

        if(name.isEmpty() || cnp.isEmpty() || challenge == null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("All fields must be filled");
            alert.showAndWait();
            return;
        }

        try {
            Kid k = server.getKid(name, cnp);

            Integer count = server.getNrRegistrations(k);
            if(count >= 2) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Kid already has 2 registrations");
                alert.showAndWait();
                return;
            }

            server.addRegistration(new Registration(challenge, k));
        } catch (CompetitionException e) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText("Kid not found");
            alert.setContentText("Do you want to add a new kid?");

            ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
            ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);

            alert.getButtonTypes().setAll(yesButton, noButton);

            alert.showAndWait().ifPresent(type -> {
                if (type == yesButton) {
                    Kid k = new Kid(cnp, name);
                    k.setId(-1);
                    server.addKid(k);
                    k = server.getKid(name, cnp);
                    server.addRegistration(new Registration(challenge, k));
                }
            });
        }
    }


    public void handleLogOut(ActionEvent actionEvent) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Logout");
        a.setHeaderText(null);
        a.setContentText("Are you sure you want to log out?");

        ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
        ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);
        a.getButtonTypes().setAll(yesButton, noButton);

        a.showAndWait().ifPresent(type -> {
            if (type == yesButton) {
                logout();
                Stage s = (Stage) logoutBtn.getScene().getWindow();
                s.hide();
            }
        });
    }

    public void setServer(ICompetitionService server) {
        this.server = server;
    }

    public void logout() {
        try {
            server.logout(user, this);
        } catch (CompetitionException e) {
            logger.error("Logout error {}", String.valueOf(e));
        }
    }

    public void setUser(User user) {
        this.user = user;
    }

    @Override
    public void addedRegistration(Registration[] registrations, Map<String, Long> counts) {
        Platform.runLater(() -> {
            refreshRegistrationsTable(registrations);
            refreshCountsTable(counts);
        });
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        logger.debug("Initializing");
        logger.debug("END INIT");
    }
}
