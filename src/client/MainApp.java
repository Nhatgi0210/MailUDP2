package client;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        showLoginScene();
    }

    public void showLoginScene() {
        LoginScene loginScene = new LoginScene(this);
        stage.setScene(new Scene(loginScene.getView(), 400, 300));
        stage.setTitle("Mail Client - Login");
        stage.show();
    }

    public void showMailScene(String userEmail) {
        MailScene mailScene = new MailScene(this, userEmail);
        stage.setScene(new Scene(mailScene.getView(), 700, 500));
        stage.setTitle("Mail Client - " + userEmail);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
