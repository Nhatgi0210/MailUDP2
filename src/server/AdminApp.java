package server;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AdminApp extends Application {
    @Override
    public void start(Stage stage) {
        AdminDashboard dashboard = new AdminDashboard();
        Scene scene = new Scene(dashboard.getView(), 800, 500);
        stage.setTitle("Mail Server Admin Panel");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
