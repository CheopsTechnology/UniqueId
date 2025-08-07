package com.cheops.UniqueID.Components;
import com.cheops.UniqueID.Interfacing.EmployeeTypeDto;
import com.cheops.UniqueID.Interfacing.ErrorType;
import com.cheops.UniqueID.Interfacing.InputEmployeeDto;
import com.cheops.UniqueID.Interfacing.OutputEmployeeDto;
import com.cheops.UniqueID.Service.EmployeeService;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.sql.Date;
import java.util.Optional;

public class NewEmployeeForm extends GeneralFrom {
    private EmployeeService employeeService;

    public NewEmployeeForm(EmployeeService employeeService){
        this.employeeService = employeeService;
    }

    public void addUIControls(GridPane gridPane) {
        super.createHeader(gridPane, "Add a new colleague");

        TextField firstNameField = new TextField();
        TextField lastNameField = new TextField();
        TextField companyNameField = new TextField();
        ObservableList<EmployeeTypeDto> options = createEmployeeTypeOptions();
        ComboBox employeeTypeBox = new ComboBox(options);
        employeeTypeBox.getSelectionModel().selectFirst();
        employeeTypeBox.setConverter(new StringConverter<EmployeeTypeDto>() {
            @Override
            public String toString(EmployeeTypeDto object) {
                return object.getOptionName();
            }

            @Override
            public EmployeeTypeDto fromString(String string) {
                return null;
            }
        });
        createEmployeeTypeEventHandler(companyNameField, employeeTypeBox);
        DatePicker inServiceDatePicker = new DatePicker();
        addTypeComboBox(gridPane, "Type :",  1, employeeTypeBox);
        addLabelAndTextField(gridPane,"First Name : ", 2, firstNameField);
        addLabelAndTextField(gridPane,"Last Name : ", 3, lastNameField);
        addLabelAndTextField(gridPane,"Company Name : ", 4, companyNameField);
        companyNameField.setDisable(true);
        addLabelAndDatePicker(gridPane,"In Service Date : ", 6, inServiceDatePicker);

        createButton(gridPane, new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                Optional<Alert> alert = validateInputFields(firstNameField, lastNameField, gridPane);
                if(alert.isPresent()) {
                    alert.get().show();
                } else {
                    LocalDate localDate = inServiceDatePicker.getValue();
                    Date inServiceDate = null;
                    if(localDate!= null){
                        inServiceDate = java.sql.Date.valueOf(localDate);
                    }
                    EmployeeTypeDto employeeTypeDto = (EmployeeTypeDto) employeeTypeBox.getValue();
                    InputEmployeeDto employee = new InputEmployeeDto(
                            employeeTypeDto.getOptionValue(),
                            firstNameField.getText().trim(),
                            lastNameField.getText().trim(),
                            companyNameField.getText().trim(),
                            inServiceDate);
                    OutputEmployeeDto outputDto = employeeService.handleEmployeeCreation(employee, true);
                    if(!outputDto.isHasError()){
                        Alert alert1 = createAlert(Alert.AlertType.INFORMATION, gridPane.getScene().getWindow(),
                                "Creation Successful!", "Welcome " + outputDto.getName() + " The newly created number is "  + outputDto.getNo());
                        alert1.show();
                        employeeTypeBox.getSelectionModel().selectFirst();
                        firstNameField.setText("");
                        lastNameField.setText("");
                        companyNameField.setText("");
                        inServiceDatePicker.setValue(null);
                    } else {
                        if(ErrorType.DUPLICATE.equals(outputDto.getErrorType())){
                            Alert confirmationAlert = createAlert(Alert.AlertType.CONFIRMATION, gridPane.getScene().getWindow(),
                                    "Creation failed", "An employee already exists with the name " + outputDto.getName() + " . Do you want to create a new employee?");
                            Optional<ButtonType> result = confirmationAlert.showAndWait();
                            if (result.get() == ButtonType.OK){
                                OutputEmployeeDto secondOutputDto = employeeService.handleEmployeeCreation(employee, false);
                                if(secondOutputDto.isHasError()){
                                    Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                                            "Creation Failed!", outputDto.getErrorMessage());
                                    alert1.show();
                                    employeeTypeBox.getSelectionModel().selectFirst();
                                    firstNameField.setText("");
                                    lastNameField.setText("");
                                    companyNameField.setText("");
                                    inServiceDatePicker.setValue(null);
                                } else {
                                    Alert alert1 = createAlert(Alert.AlertType.CONFIRMATION, gridPane.getScene().getWindow(),
                                            "Creation Successful!", "Welcome " + outputDto.getName() + " The newly created number is "  + outputDto.getNo());
                                    alert1.show();
                                    employeeTypeBox.getSelectionModel().selectFirst();
                                    firstNameField.setText("");
                                    lastNameField.setText("");
                                    companyNameField.setText("");
                                    inServiceDatePicker.setValue(null);
                                }
                            } else {
                                confirmationAlert.close();
                                employeeTypeBox.getSelectionModel().selectFirst();
                                firstNameField.setText("");
                                lastNameField.setText("");
                                companyNameField.setText("");
                                inServiceDatePicker.setValue(null);
                            }
                        } else {
                            Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                                    "Creation Failed!", outputDto.getErrorMessage());
                            alert1.show();
                        }
                    }
                }
            }
        },7, "Create", 2,0);
    }
}
