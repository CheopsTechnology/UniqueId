package com.cheops.UniqueID.Components;

import javafx.geometry.HPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

public class LoginForm extends GeneralFrom {
    private Button logInButton;
    private TextField userName;
    private PasswordField passwordField;

    @Override
    void addUIControls(GridPane gridPane) {
        createHeader(gridPane, "Log In");

        userName = new TextField();
        userName.setPromptText("Username");
        userName.setPrefHeight(30);
        gridPane.add(userName, 0,1);

        passwordField = new PasswordField();
        passwordField.setPrefHeight(30);
        passwordField.setPromptText("Password");
        gridPane.add(passwordField, 0,2);

        logInButton = createButton(gridPane,3, "Log in", 1, 0);
    }

    @Override
    public void CreateColumns(GridPane gridPane) {
        ColumnConstraints columnOneConstraints = new ColumnConstraints(200, 200, Double.MAX_VALUE);
        columnOneConstraints.setHalignment(HPos.CENTER);
        gridPane.getColumnConstraints().addAll(columnOneConstraints);
    }

    public Button getLogInButton() {
        return logInButton;
    }

    public TextField getUserName() {
        return userName;
    }

    public PasswordField getPasswordField() {
        return passwordField;
    }
}
