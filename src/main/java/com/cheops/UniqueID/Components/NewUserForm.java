package com.cheops.UniqueID.Components;

import com.cheops.UniqueID.Data.User;
import com.cheops.UniqueID.Interfacing.OutputUserDto;
import com.cheops.UniqueID.Service.UserService;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

public class NewUserForm extends GeneralFrom {
    private UserService userService;

    public NewUserForm(UserService userService){
        this.userService = userService;
    }

    @Override
    void addUIControls(GridPane gridPane) {
        createHeader(gridPane, "Add a new user");
        TextField userName = new TextField();
        addLabelAndTextField(gridPane, "User name: ",1, userName);

        Label label = new Label("Password: ");
        gridPane.add(label, 0,2);

        PasswordField passwordField = new PasswordField();
        passwordField.setPrefHeight(40);
        gridPane.add(passwordField, 1,2);

        //Create Employee
        Label lblCanCreateEmployee = new Label("Create Employee: ");
        CheckBox canCreateEmployee = new CheckBox();
        gridPane.add(lblCanCreateEmployee, 0,3);
        gridPane.add(canCreateEmployee, 1 ,3);

        //Search Employee
        Label lblCanSearchEmployee = new Label("Search Employee: ");
        CheckBox canSearchEmployee = new CheckBox();
        gridPane.add(lblCanSearchEmployee, 0,4);
        gridPane.add(canSearchEmployee, 1 ,4);

        //Update Employee
        Label lblCanUpdateEmployee = new Label("Update Employee: ");
        CheckBox canUpdateEmployee = new CheckBox();
        gridPane.add(lblCanUpdateEmployee, 0,5);
        gridPane.add(canUpdateEmployee, 1 ,5);

        //Manage Aliases
        Label lblCanManageAlias = new Label("Manage Aliases: ");
        CheckBox canManageAlias = new CheckBox();
        gridPane.add(lblCanManageAlias, 0,6);
        gridPane.add(canManageAlias, 1 ,6);

        //Create New User
        Label lblCanCreateNewUser = new Label("Create new user: ");
        CheckBox canCreateNewUser = new CheckBox();
        gridPane.add(lblCanCreateNewUser, 0,7);
        gridPane.add(canCreateNewUser, 1 ,7);

        //Create New User
        Label lblCanImportEmployees = new Label("Import employees: ");
        CheckBox canImportEmployees = new CheckBox();
        gridPane.add(lblCanImportEmployees, 0,8);
        gridPane.add(canImportEmployees, 1 ,8);

        Button createUserButton = createButton(gridPane,9, "Create", 2, 0);
        createUserButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                User userDto = new User(userName.getText(),
                                              passwordField.getText(),
                                              canCreateEmployee.isSelected(),
                                              canSearchEmployee.isSelected(),
                                              canUpdateEmployee.isSelected(),
                                              canManageAlias.isSelected(),
                                              canCreateNewUser.isSelected(),
                                              canImportEmployees.isSelected());
                OutputUserDto newUser = userService.createNewUser(userDto);
                if(!newUser.isHasErrors()){
                    Alert alert1 = createAlert(Alert.AlertType.CONFIRMATION, gridPane.getScene().getWindow(),
                            "Creation Successful!", "The following user named " + userName.getText() + " is successfully created");
                    alert1.show();
                    userName.setText("");
                    passwordField.setText("");
                    canCreateEmployee.setSelected(false);
                    canSearchEmployee.setSelected(false);
                    canUpdateEmployee.setSelected(false);
                    canManageAlias.setSelected(false);
                    canCreateNewUser.setSelected(false);
                    canImportEmployees.setSelected(false);
                } else {
                    Alert alert1 = createAlert(Alert.AlertType.ERROR, gridPane.getScene().getWindow(),
                                "Creation failed", newUser.getErrorMessage());
                    alert1.show();
                }
            }
        });
    }
}
