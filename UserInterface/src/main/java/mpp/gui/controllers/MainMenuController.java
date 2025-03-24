package mpp.gui.controllers;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import mpp.domain.AgeGroup;
import mpp.domain.Challenge;
import mpp.domain.Kid;
import mpp.domain.Registration;
import mpp.service.CompetitionService;
import mpp.utils.exceptions.NoKidFoundException;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class MainMenuController {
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

    private CompetitionService competitionService;

    private final ObservableList<Challenge> challenges = FXCollections.observableArrayList();

    public void setServices(CompetitionService s) {
        competitionService = s;
    }

    public void initAll() {
        initComboBox();
        initCountsTable();
        initRegistrationTable();

        searchField.addEventHandler(javafx.scene.input.KeyEvent.KEY_RELEASED, _ -> {
            refreshRegistrationsTable();
        });

        ageComboBox.setOnAction(event -> {
            refreshRegistrationsTable();
        });
    }

    private void initComboBox() {
        challenges.setAll((List<Challenge>) competitionService.getChallenges());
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

        refreshCountsTable();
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

        refreshRegistrationsTable();
    }
    private void refreshCountsTable() {
        Map<String, Long> registrationCounts = competitionService.getRegistrationCounts();
        ObservableList<Map.Entry<String, Long>> items = FXCollections.observableArrayList(registrationCounts.entrySet());
        countsTable.setItems(items);
    }
    private void refreshRegistrationsTable() {
        List<Registration> registrations = null;

        if(searchField.getText().isEmpty() && ageComboBox.getValue() == "-") {
            registrations = competitionService.getRegistrations();
        }
        else if (ageComboBox.getValue() == "-" && !searchField.getText().isEmpty()) {
            registrations = competitionService.getRegistrations(searchField.getText());
        }
        else if (searchField.getText().isEmpty() && ageComboBox.getValue() != "-") {
            registrations = competitionService.getRegistrations(AgeGroup.valueOf(ageComboBox.getValue().toString()));
        }
        else {
            registrations = competitionService.getRegistrations(searchField.getText(), AgeGroup.valueOf(ageComboBox.getValue().toString()));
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
            Kid k = competitionService.getKid(name, cnp);

            Integer count = competitionService.getNrRegistrations(k);
            if(count >= 2) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Kid already has 2 registrations");
                alert.showAndWait();
                return;
            }

            competitionService.addRegistration(k, challenge);
        } catch (NoKidFoundException e) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText("Kid not found");
            alert.setContentText("Do you want to add a new kid?");

            ButtonType yesButton = new ButtonType("Yes", ButtonBar.ButtonData.YES);
            ButtonType noButton = new ButtonType("No", ButtonBar.ButtonData.NO);

            alert.getButtonTypes().setAll(yesButton, noButton);

            alert.showAndWait().ifPresent(type -> {
                if (type == yesButton) {
                    competitionService.addKid(name, cnp);
                    Kid k = competitionService.getKid(name, cnp);
                    competitionService.addRegistration(k, challenge);
                }
            });
        }
        refreshCountsTable();
        refreshRegistrationsTable();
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
                Stage s = (Stage) logoutBtn.getScene().getWindow();
                s.close();

            }
        });
    }
}
