package client;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.json.JSONObject;

public class LoginScene {
    private final MainApp app;
    private final VBox view;

    public LoginScene(MainApp app) {
        this.app = app;
        this.view = createView();
    }

    public VBox getView() {
        return view;
    }

    private VBox createView() {
        Label title = new Label("📧 Mail Client Login");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField nameField = new TextField();
        nameField.setPromptText("Name (for register)");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password");

        Button loginBtn = new Button("Login");
        Button registerBtn = new Button("Register");
        Label message = new Label();

        // 🔹 Xử lý đăng nhập
        loginBtn.setOnAction(e -> {
            JSONObject res = MailClient.login(emailField.getText(), passField.getText());
            if ("ok".equals(res.optString("status"))) {
                message.setText("✅ Login successful!");
                app.showMailScene(emailField.getText());
            } else {
                message.setText("❌ " + res.optString("message", "Login failed"));
            }
        });

        // 🔹 Xử lý đăng ký
        registerBtn.setOnAction(e -> {
            JSONObject res = MailClient.register(nameField.getText(), emailField.getText(), passField.getText());
            message.setText(res.optString("message", "Registration failed."));
        });

        VBox box = new VBox(10, title, nameField, emailField, passField, new HBox(10, loginBtn, registerBtn), message);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: #fafafa;");
        return box;
    }
}
