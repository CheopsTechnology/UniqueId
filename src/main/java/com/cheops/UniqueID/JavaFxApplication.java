package com.cheops.UniqueID;
import com.cheops.UniqueID.Components.*;
import com.cheops.UniqueID.Data.User;
import com.cheops.UniqueID.Interfacing.UserAuthenticationDto;
import com.cheops.UniqueID.Service.EmployeeService;
import com.cheops.UniqueID.Service.UserService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class JavaFxApplication extends Application {
    private ConfigurableApplicationContext applicationContext;

    @Override
    public void init() {
        String[] args = getParameters().getRaw().toArray(new String[0]);
        this.applicationContext = new SpringApplicationBuilder()
                .sources(UniqueIdApplication.class)
                .run(args);
    }

    @Override
    public void stop() {
        this.applicationContext.close();
        Platform.exit();
    }

    @Override
    public void start(Stage stage) {
        LoginForm loginForm = new LoginForm();
        GridPane loginPane = loginForm.createFormPane();
        Button logInButton = loginForm.getLogInButton();
        EmployeeService employeeRequestService = applicationContext.getBean(EmployeeService.class);
        UserService userRequestService = applicationContext.getBean(UserService.class);
        logInButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                FunctionalityScene functionalityScene = new FunctionalityScene();
                User dto = new User(loginForm.getUserName().getText(), loginForm.getPasswordField().getText(), false, false, false, false, false,false);
                UserAuthenticationDto userAuthenticationDto = userRequestService.authenticateUser(dto);
                if(userAuthenticationDto.getIsAuthenticated()){
                    Scene applicationScene = functionalityScene.createFunctionalityScene(userAuthenticationDto, employeeRequestService, userRequestService);
                    stage.setScene(applicationScene);
                } else {
                    Alert alert = createLogInFailedAlert(loginPane);
                    alert.show();
                    loginForm.getUserName().setText("");
                    loginForm.getPasswordField().setText("");
                }
            }
        });
        BackgroundImage myBI= new BackgroundImage(new Image("/Background2.png",800,700,true,true),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT,
                BackgroundSize.DEFAULT);
        loginPane.setBackground(new Background(myBI));

        Scene logInScene = new Scene(loginPane, 800, 700);
        stage.setScene(logInScene);
        stage.show();
        stage.setTitle("UniqueID");
    }

    private Alert createLogInFailedAlert(GridPane loginPane) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Failed");
        alert.setHeaderText(null);
        alert.setContentText("The username name and password are not valid");
        alert.initOwner(loginPane.getScene().getWindow());
        return alert;
    }
}
