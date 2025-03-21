package mpp.gui.controllers;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import mpp.domain.Challenge;
import mpp.domain.Kid;
import mpp.service.CompetitionService;
import mpp.utils.exceptions.NoKidFoundException;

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
    private CompetitionService competitionService;

    private final ObservableList<Challenge> challenges = FXCollections.observableArrayList();

    public void setServices(Properties properties) {
        competitionService = new CompetitionService(properties);
    }

    public void initAll() {
        initComboBox();
        initCountsTable();
    }

    private void initComboBox() {
        challenges.setAll((List<Challenge>) competitionService.getChallenges());
        challengeComboBox.setItems(challenges);
    }

    private void initCountsTable() {
        TableColumn<Map.Entry<String, Long>, String> nameColumn = new TableColumn<>("Name");
        TableColumn<Map.Entry<String, Long>, Long> countColumn = new TableColumn<>("Count");

        nameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getKey()));
        countColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getValue()));

        countsTable.getColumns().setAll(nameColumn, countColumn);

        Map<String, Long> registrationCounts = competitionService.getRegistrationCounts();
        ObservableList<Map.Entry<String, Long>> items = FXCollections.observableArrayList(registrationCounts.entrySet());
        countsTable.setItems(items);
    }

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
                    competitionService.addRegistration(new Kid(name, cnp), challenge);
                }
            });
        }
        finally {
            initCountsTable();
        }
    }
}
