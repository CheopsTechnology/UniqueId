package com.cheops.UniqueID.Components;

import com.cheops.UniqueID.Data.Employee;
import com.cheops.UniqueID.Interfacing.EmployeeTypeDto;
import com.cheops.UniqueID.Interfacing.OutputEmployeeDto;
import com.cheops.UniqueID.Service.EmployeeService;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Optional;

public class UpdateEmployeeForm extends GeneralFrom {
    private EmployeeService employeeService;

    public UpdateEmployeeForm(EmployeeService employeeService){
        this.employeeService = employeeService;
    }

    @Override
    void addUIControls(GridPane gridPane) {
        super.createHeader(gridPane, "Update Employee");

        //Search Field
        TextField employeeNoField = new TextField();
        addLabelAndTextField(gridPane, "Employee No: ",1, employeeNoField);

        //Fields For Update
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
        employeeTypeBox.getSelectionModel().selectFirst();
        createEmployeeTypeEventHandler(companyNameField, employeeTypeBox);
        DatePicker inServiceDatePicker = new DatePicker();

        Label employeeTypeLabel = addTypeComboBox(gridPane, "Type :",  2, employeeTypeBox);
        Label firstNameLabel = addLabelAndTextField(gridPane,"First Name : ", 3, firstNameField);
        Label lastNameLabel = addLabelAndTextField(gridPane,"Last Name : ", 4, lastNameField);
        Label companyNameLabel = addLabelAndTextField(gridPane,"Company Name : ", 5, companyNameField);
        Label inServiceDateLabel = addLabelAndDatePicker(gridPane,"In Service Date : ", 6, inServiceDatePicker);

        firstNameField.setVisible(false);
        lastNameField.setVisible(false);
        companyNameField.setVisible(false);
        employeeTypeBox.setVisible(false);
        inServiceDatePicker.setVisible(false);
        firstNameLabel.setVisible(false);
        lastNameLabel.setVisible(false);
        companyNameLabel.setVisible(false);
        employeeTypeLabel.setVisible(false);
        inServiceDateLabel.setVisible(false);

        Button updateButton = createButton(gridPane,7, "Update", 1, 1);
        Button searchButton = createButton(gridPane,7, "Search", 1, 0);
        Button cancelButton = createButton(gridPane,7, "Cancel", 1, 0);
        cancelButton.setVisible(false);

        updateButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                Optional<Alert> alert = validateInputFields(firstNameField, lastNameField, gridPane);
                if(alert.isPresent()) {
                    alert.get().show();
                } else {
                    LocalDate localDate = inServiceDatePicker.getValue();
                    Date inServiceDate = null;
                    if(localDate != null){
                        inServiceDate = java.sql.Date.valueOf( localDate );
                    }
                    EmployeeTypeDto dto = (EmployeeTypeDto) employeeTypeBox.getValue();
                    Employee employee = new Employee(
                            dto.getOptionValue(),
                            firstNameField.getText(),
                            lastNameField.getText(),
                            companyNameField.getText(),
                            inServiceDate,
                            employeeNoField.getText(),
                            null);
                    OutputEmployeeDto outputEmployeeDto = employeeService.updateEmployee(employee);
                    if(!outputEmployeeDto.isHasError()){
                        Alert alert1 = createAlert(Alert.AlertType.CONFIRMATION, gridPane.getScene().getWindow(),
                                "Update Successfully", "Your Employee is successfully updated");
                        alert1.show();
                        firstNameField.setVisible(false);
                        lastNameField.setVisible(false);
                        companyNameField.setVisible(false);
                        employeeTypeBox.setVisible(false);
                        inServiceDatePicker.setVisible(false);
                        firstNameLabel.setVisible(false);
                        lastNameLabel.setVisible(false);
                        companyNameLabel.setVisible(false);
                        employeeTypeLabel.setVisible(false);
                        inServiceDateLabel.setVisible(false);
                        employeeNoField.setDisable(false);
                        employeeNoField.setText("");
                        updateButton.setVisible(false);
                        searchButton.setVisible(true);
                        cancelButton.setVisible(false);
                    } else {
                        Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                                "Update Error", "An error happened during the update");
                        alert1.show();
                    }

                }
            }
        });
        updateButton.setVisible(false);

        searchButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                    Optional<Alert> alert = validateEmployeeNoInputField(employeeNoField , gridPane);
                    if(alert.isPresent()) {
                        alert.get().show();
                    } else {
                        Optional<Employee> optionalEmployee = employeeService.findEmployeeByNo(employeeNoField.getText());
                        if(optionalEmployee.isPresent()){
                            Employee emp = optionalEmployee.get();
                            firstNameField.setText(emp.getFirstName());
                            firstNameField.setVisible(true);
                            lastNameField.setText(emp.getLastName());
                            lastNameField.setVisible(true);
                            companyNameField.setText(emp.getCompanyName());
                            companyNameField.setVisible(true);
                            employeeTypeBox.setValue(getEmployeeTypeOptionBasedByValue(emp.getEmployeeType()));
                            employeeTypeBox.setVisible(true);
                            if(emp.getInServiceDate() != null){
                                LocalDate convertedDate = (emp.getInServiceDate()).toLocalDate();
                                inServiceDatePicker.setValue(convertedDate);
                            }
                            inServiceDatePicker.setVisible(true);
                            firstNameLabel.setVisible(true);
                            lastNameLabel.setVisible(true);
                            companyNameLabel.setVisible(true);
                            employeeTypeLabel.setVisible(true);
                            inServiceDateLabel.setVisible(true);
                            employeeNoField.setDisable(true);
                            updateButton.setVisible(true);
                            searchButton.setVisible(false);
                            cancelButton.setVisible(true);

                        } else {
                            Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                                    "Not Found", "No employee is found with the no "  + employeeNoField.getText());
                            alert1.show();
                        }
                    }
            }
        });

        cancelButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                firstNameField.setVisible(false);
                lastNameField.setVisible(false);
                companyNameField.setVisible(false);
                employeeTypeBox.setVisible(false);
                inServiceDatePicker.setVisible(false);
                firstNameLabel.setVisible(false);
                lastNameLabel.setVisible(false);
                companyNameLabel.setVisible(false);
                employeeTypeLabel.setVisible(false);
                inServiceDateLabel.setVisible(false);
                employeeNoField.setDisable(false);
                employeeNoField.setText("");
                updateButton.setVisible(false);
                searchButton.setVisible(true);
                cancelButton.setVisible(false);
            }
        });
    }
}
