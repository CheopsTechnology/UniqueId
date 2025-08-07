package com.cheops.UniqueID.Components;

import com.cheops.UniqueID.Interfacing.UserAuthenticationDto;
import com.cheops.UniqueID.Service.EmployeeService;
import com.cheops.UniqueID.Service.UserService;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.image.Image;
import javafx.scene.layout.*;

public class FunctionalityScene {
    private static String FC_CREATE_EMPLOYEE = "FC_Create_Employee";
    private static String FC_SEARCH_EMPLOYEE = "FC_Search_Employee";
    private static String FC_UPDATE_EMPLOYEE = "FC_Update_Employee";
    private static String FC_MANAGE_ALIAS = "FC_Manage_Alias";
    private static String FC_NEW_USER = "FC_New_User";
    private static String FC_IMPORT_EMPLOYEES = "FC_Import_Employee";

    public Scene createFunctionalityScene (UserAuthenticationDto userAuthenticationDto,
                                           EmployeeService employeeService,
                                           UserService userService){
        TabPane tabpane = new TabPane();

        if(userAuthenticationDto.getFunctionalityCodes().contains(FC_CREATE_EMPLOYEE)){
            Tab newEmployeeTab = new Tab("Create New Employee");
            NewEmployeeForm employeeForm = new NewEmployeeForm(employeeService);
            newEmployeeTab.setContent(employeeForm.createFormPane());
            newEmployeeTab.setClosable(false);
            tabpane.getTabs().add(newEmployeeTab);
        }

        if(userAuthenticationDto.getFunctionalityCodes().contains(FC_SEARCH_EMPLOYEE)){
            Tab SearchEmployeeTab = new Tab("Search Employee");
            SearchEmployeeForm searchEmployeeForm = new SearchEmployeeForm(employeeService);
            SearchEmployeeTab.setContent(searchEmployeeForm.createFormPane());
            SearchEmployeeTab.setClosable(false);
            tabpane.getTabs().add(SearchEmployeeTab);
        }

        if(userAuthenticationDto.getFunctionalityCodes().contains(FC_UPDATE_EMPLOYEE)){
            Tab updateEmployeeTab = new Tab("Update Employee");
            UpdateEmployeeForm updateEmployeeForm = new UpdateEmployeeForm(employeeService);
            updateEmployeeTab.setContent(updateEmployeeForm.createFormPane());
            updateEmployeeTab.setClosable(false);
            tabpane.getTabs().add(updateEmployeeTab);
        }

        if(userAuthenticationDto.getFunctionalityCodes().contains(FC_MANAGE_ALIAS)){
            Tab manageAliasTab = new Tab("Manage Alias");
            ManageAliasForm manageAliasForm = new ManageAliasForm(employeeService);
            manageAliasTab.setContent(manageAliasForm.createFormPane());
            manageAliasTab.setClosable(false);
            tabpane.getTabs().add(manageAliasTab);
        }

        if(userAuthenticationDto.getFunctionalityCodes().contains(FC_NEW_USER)){
            Tab newUserTab = new Tab("New User");
            NewUserForm newUserForm = new NewUserForm(userService);
            newUserTab.setContent(newUserForm.createFormPane());
            newUserTab.setClosable(false);
            tabpane.getTabs().add(newUserTab);
        }

        if(userAuthenticationDto.getFunctionalityCodes().contains(FC_IMPORT_EMPLOYEES)){
            Tab importEmployeesTab = new Tab("Import Employees");
            ImportEmployeesForm importEmployeesForm = new ImportEmployeesForm(employeeService);
            importEmployeesTab.setContent(importEmployeesForm.createFormPane());
            importEmployeesTab.setClosable(false);
            tabpane.getTabs().add(importEmployeesTab);
        }

        GridPane gridPane = createContainerGridPane();
        gridPane.add(tabpane, 0, 0);

        return new Scene(gridPane, 800, 700);
    }

    public GridPane createContainerGridPane() {
        // Instantiate a new Grid Pane
        GridPane gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(60, 40, 40, 40));
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        ColumnConstraints columnOneConstraints = new ColumnConstraints(800, 800, Double.MAX_VALUE);
        gridPane.getColumnConstraints().addAll(columnOneConstraints);

        BackgroundImage myBI= new BackgroundImage(new Image("/BackgroundApp2.png",800,700,true,true),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT,
                BackgroundSize.DEFAULT);
        gridPane.setBackground(new Background(myBI));

        return gridPane;
    }
}
