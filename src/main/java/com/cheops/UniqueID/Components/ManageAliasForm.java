package com.cheops.UniqueID.Components;

import com.cheops.UniqueID.Data.Employee;
import com.cheops.UniqueID.Data.EmployeeAlias;
import com.cheops.UniqueID.Interfacing.OutputEmployeeDto;
import com.cheops.UniqueID.Service.EmployeeService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

public class ManageAliasForm extends GeneralFrom {
    private EmployeeService employeeService;

    public ManageAliasForm(EmployeeService employeeService){
        this.employeeService = employeeService;
    }

    @Override
    void addUIControls(GridPane gridPane) {
        super.createHeader(gridPane, "Manage Alias");

        //Search Field
        TextField employeeNoField = new TextField();
        addLabelAndTextField(gridPane, "Employee No: ",1, employeeNoField);

        Button searchButton = createButton(gridPane,2, "Search", 2, 0);

        TableView aliasTable = createAliasTable(gridPane);
        TextField aliasField = new TextField();
        gridPane.add(aliasField, 0, 2, 1, 1);
        Button addAliasButton = createButton(gridPane,2, "Add", 1, 1);
        Button addCancelButton = createButton(gridPane,2, "Cancel", 1, 2);
        aliasTable.setVisible(false);
        aliasField.setVisible(false);
        addAliasButton.setVisible(false);
        addCancelButton.setVisible(false);

        searchButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                Optional<Alert> alert = validateEmployeeNoInputField(employeeNoField , gridPane);
                if(alert.isPresent()) {
                    alert.get().show();
                } else {
                    Optional<Employee> optionalEmployee = employeeService.findEmployeeByNo(employeeNoField.getText());
                    if (optionalEmployee.isPresent()) {
                        List<EmployeeAlias> aliases = employeeService.findEmployeeAliases(employeeNoField.getText());
                        ObservableList<EmployeeAlias> data = FXCollections.observableArrayList(aliases);
                        employeeNoField.setDisable(true);
                        searchButton.setVisible(false);
                        aliasTable.setVisible(true);
                        aliasField.setVisible(true);
                        addAliasButton.setVisible(true);
                        addCancelButton.setVisible(true);
                        aliasTable.setItems(data);
                    } else {
                        Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                                "Not Found", "No employee is found with the no " + employeeNoField.getText());
                        alert1.show();
                    }
                }
            }
        });

        addAliasButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if(!StringUtils.isEmpty(aliasField.getText() )){
                    EmployeeAlias employeeAlias = new EmployeeAlias(employeeNoField.getText(), aliasField.getText().trim());
                    OutputEmployeeDto newAliasForEmployee = employeeService.createNewAlias(employeeAlias);
                    if(newAliasForEmployee.isHasError()){
                        Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                                "Error occurred", "Error while adding alias ");
                        alert1.show();
                    } else {
                        aliasTable.getItems().add(employeeAlias);
                        aliasField.setText("");
                    }
                } else {
                    Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                            "Alias not filled", "Please provide an alias");
                    alert1.show();
                }

            }
        });

        addCancelButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                employeeNoField.setText("");
                employeeNoField.setDisable(false);
                searchButton.setVisible(true);
                aliasTable.setVisible(false);
                aliasField.setVisible(false);
                addAliasButton.setVisible(false);
                addCancelButton.setVisible(false);
            }
        });
    }

    private TableView createAliasTable(GridPane gridPane){
        TableView<String> table = new TableView<String>();
        TableColumn aliasCol = new TableColumn("Alias");
        aliasCol.setMinWidth(100);
        aliasCol.setCellValueFactory(
                new PropertyValueFactory<String, String>("alias"));
        table.getColumns().addAll(aliasCol);
        gridPane.add(table, 0, 3, 2, 10);
        return table;
    }
}
