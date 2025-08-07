package com.cheops.UniqueID.Components;

import com.cheops.UniqueID.Data.Employee;
import com.cheops.UniqueID.Interfacing.OutputEmployeeDto;
import com.cheops.UniqueID.Interfacing.SearchEmployeeDto;
import com.cheops.UniqueID.Service.EmployeeService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public class SearchEmployeeForm extends GeneralFrom {
    private EmployeeService employeeService;

    public SearchEmployeeForm(EmployeeService employeeService){
        this.employeeService = employeeService;
    }

    @Override
    void addUIControls(GridPane gridPane) {
        super.createHeader(gridPane, "Search for an Employee");

        TextField firstNameField = new TextField();
        TextField lastNameField = new TextField();
        TextField employeeNoField = new TextField();
        addLabelAndTextField(gridPane, "First Name : ",1, firstNameField);
        addLabelAndTextField(gridPane, "Last Name : ",2, lastNameField);
        addLabelAndTextField(gridPane, "Employee No: ",3, employeeNoField);

        TableView employeeTable = createTable(gridPane);

        createButton(gridPane, new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                Optional<Alert> alert = validateInputFields(firstNameField, lastNameField, employeeNoField , gridPane);
                if(alert.isPresent()) {
                    alert.get().show();
                } else {
                    SearchEmployeeDto searchEmployeeDto = new SearchEmployeeDto(
                            firstNameField.getText().trim(),
                            lastNameField.getText().trim(),
                            employeeNoField.getText().trim());
                    List<Employee> outputDto = employeeService.findEmployees(searchEmployeeDto);
                    ObservableList<Employee> data = FXCollections.observableArrayList(outputDto);
                    employeeTable.setItems(data);
                    employeeTable.setVisible(true);
                }
            }
        },4, "Search", 2,0);
    }

    private TableView createTable(GridPane gridPane) {
        TableView<Employee> table = new TableView<Employee>();
        TableColumn employeeNoCol = new TableColumn("Employee No");
        employeeNoCol.setMinWidth(100);
        employeeNoCol.setCellValueFactory(
                new PropertyValueFactory<Employee, String>("no"));

        TableColumn employeeType = new TableColumn("Type");
        employeeType.setMinWidth(100);
        employeeType.setCellValueFactory(
                new PropertyValueFactory<Employee, String>("employeeType"));

        TableColumn employeeNameCol = new TableColumn("Firstname");
        employeeNameCol.setMinWidth(200);
        employeeNameCol.setCellValueFactory(
                new PropertyValueFactory<Employee, String>("firstName"));

        TableColumn employeeLastNameCol = new TableColumn("Lastname");
        employeeLastNameCol.setMinWidth(200);
        employeeLastNameCol.setCellValueFactory(
                new PropertyValueFactory<Employee, String>("LastName"));

        TableColumn employeeCompanyNameCol = new TableColumn("Company Name");
        employeeCompanyNameCol.setMinWidth(200);
        employeeCompanyNameCol.setCellValueFactory(
                new PropertyValueFactory<Employee, String>("companyName"));

        TableColumn inServiceDateCol = new TableColumn("In Service");
        inServiceDateCol.setMinWidth(100);
        inServiceDateCol.setCellValueFactory(
                new PropertyValueFactory<Employee, java.sql.Date>("inServiceDate"));
        table.getColumns().addAll(employeeNoCol, employeeType, employeeNameCol, employeeLastNameCol, employeeCompanyNameCol, inServiceDateCol);
        gridPane.add(table, 0, 5, 2, 5);
        table.setVisible(false);
        return table;
    }

    private Optional<Alert> validateInputFields(TextField firstNameField,
                                                TextField lastNameField,
                                                TextField employeeNoField,
                                                GridPane gridPane) {
        Optional<Alert> optional = Optional.empty();
        if (firstNameField.getText().isEmpty() && lastNameField.getText().isEmpty() && employeeNoField.getText().isEmpty()) {
            Alert alert = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                    "Form Error!", "Please fill in one of the fields");
            return Optional.of(alert);
        }

        return optional;
    }
}
