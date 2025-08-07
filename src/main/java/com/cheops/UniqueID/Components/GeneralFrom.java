package com.cheops.UniqueID.Components;

import com.cheops.UniqueID.Interfacing.EmployeeTypeDto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Window;

import java.util.Optional;

public abstract class GeneralFrom {
    public static String FREELANCER = "Freelancer";
    public static String EMPLOYEE = "Employee";
    public static String EMPLOYEE_TEXT = "Bediende/IBO";
    public static String FREELANCER_TEXT = "All Others";

    public GridPane createFormPane() {
        // Instantiate a new Grid Pane
        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(40, 40, 0, 40));
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        //Add ColumnConstraints
        CreateColumns(gridPane);

        addUIControls(gridPane);
        return gridPane;
    }

    public void CreateColumns(GridPane gridPane) {
        ColumnConstraints columnOneConstraints = new ColumnConstraints(160, 160, Double.MAX_VALUE);
        columnOneConstraints.setHalignment(HPos.LEFT);
        ColumnConstraints columnTwoConstrains = new ColumnConstraints(300,300, Double.MAX_VALUE);
        columnTwoConstrains.setHgrow(Priority.NEVER);
        gridPane.getColumnConstraints().addAll(columnOneConstraints, columnTwoConstrains);
    }

    abstract void addUIControls(GridPane gridPane);

    public void createHeader(GridPane gridPane, String headerText){
        Label headerLabel = new Label(headerText);
        headerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        headerLabel.setTextFill(Color.web("#888888", 0.8));
        gridPane.add(headerLabel, 0,0,2,1);
        GridPane.setHalignment(headerLabel, HPos.CENTER);
        GridPane.setMargin(headerLabel, new Insets(20, 0,20,0));
    }

    public Label addLabelAndTextField(GridPane gridPane, String labelText, int rowIndex, TextField textField) {
        Label label = new Label(labelText);
        gridPane.add(label, 0,rowIndex);

        textField.setPrefHeight(30);
        gridPane.add(textField, 1,rowIndex);
        return label;
    }

    public Button createButton(GridPane gridPane, EventHandler<ActionEvent> handler, int rowIndex, String text, int colspan, int columnIndex){
        Button submitButton = new Button(text);
        submitButton.setPrefHeight(40);
        submitButton.setDefaultButton(true);
        submitButton.setPrefWidth(100);
        submitButton.setOnAction(handler);
        gridPane.add(submitButton, columnIndex, rowIndex, colspan, 1);
        GridPane.setHalignment(submitButton, HPos.CENTER);
        GridPane.setMargin(submitButton, new Insets(20, 0,20,0));
        return submitButton;
    }

    public Button createButton(GridPane gridPane, int rowIndex, String text, int colspan, int columnIndex){
        Button submitButton = new Button(text);
        submitButton.setPrefHeight(40);
        submitButton.setDefaultButton(true);
        submitButton.setPrefWidth(100);
        gridPane.add(submitButton, columnIndex, rowIndex, colspan, 1);
        GridPane.setHalignment(submitButton, HPos.CENTER);
        GridPane.setMargin(submitButton, new Insets(20, 0,20,0));
        return submitButton;
    }



    public Alert createAlert(Alert.AlertType alertType, Window owner, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(owner);
        return alert;
    }

    public ObservableList<EmployeeTypeDto> createEmployeeTypeOptions() {
        return FXCollections.observableArrayList(
                new EmployeeTypeDto(EMPLOYEE_TEXT, EMPLOYEE),
                new EmployeeTypeDto(FREELANCER_TEXT, FREELANCER)
        );
    }

    public EmployeeTypeDto getEmployeeTypeOptionBasedByValue(String employeeType) {
        if(EMPLOYEE.equals(employeeType)){
            return new EmployeeTypeDto(EMPLOYEE_TEXT, EMPLOYEE);
        } else {
            return new EmployeeTypeDto(FREELANCER_TEXT, FREELANCER);
        }
    }

    public void createEmployeeTypeEventHandler(TextField companyNameField, ComboBox employeeTypeBox) {
        employeeTypeBox.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                EmployeeTypeDto dto = (EmployeeTypeDto) ((ComboBox) event.getTarget()).getSelectionModel().getSelectedItem();
                if(FREELANCER.equals(dto.getOptionValue())){
                    companyNameField.setDisable(false);
                } else {
                    companyNameField.setText("");
                    companyNameField.setDisable(true);
                }
            }
        });
    }

    public Label addTypeComboBox(GridPane gridPane, String labelText, int rowIndex, ComboBox employeeTypeBox) {
        Label label = new Label(labelText);
        gridPane.add(label, 0,rowIndex);

        employeeTypeBox.setPrefHeight(30);
        employeeTypeBox.setPrefWidth(300);
        gridPane.add(employeeTypeBox, 1,rowIndex);
        return label;
    }

    public Label addLabelAndDatePicker(GridPane gridPane, String labelText, int rowIndex, DatePicker datePicker) {
        Label label = new Label(labelText);
        gridPane.add(label, 0,rowIndex);
        datePicker.setPrefHeight(30);
        datePicker.setPrefWidth(300);
        gridPane.add(datePicker, 1,rowIndex);
        return label;
    }

    public Optional<Alert> validateInputFields(TextField firstNameField,
                                                TextField lastNameField,
                                                GridPane gridPane) {
        Optional<Alert> optional = Optional.empty();
        if(firstNameField.getText().isEmpty()) {
            Alert alert = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                    "Form Error!", "Please enter a valid first name");
            return Optional.of(alert);
        }

        if(lastNameField.getText().isEmpty()) {
            Alert alert = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                    "Form Error!", "Please enter a valid last name");
            return Optional.of(alert);
        }
        return optional;
    }

    public Optional<Alert> validateEmployeeNoInputField(TextField employeeNoField,
                                                         GridPane gridPane) {
        Optional<Alert> optional = Optional.empty();
        if (employeeNoField.getText().isEmpty()) {
            Alert alert = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                    "Form Error!", "Please enter a value for the employee no");
            return Optional.of(alert);
        }
        return optional;
    }
}
