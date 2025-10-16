package server;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import models.DbHelper;
import org.json.JSONArray;
import org.json.JSONObject;

public class AdminDashboard {
    private final BorderPane view;
    private final ListView<String> userList;
    private final ListView<String> mailList;
    private final TextArea mailContentArea;

    public AdminDashboard() {
        view = new BorderPane();
        userList = new ListView<>();
        mailList = new ListView<>();
        mailContentArea = new TextArea();
        setupUI();
        loadUsers();
    }

    public BorderPane getView() {
        return view;
    }

    private void setupUI() {
        // 🔹 Cột bên trái: danh sách người dùng
        Label usersLabel = new Label("👥 Users");
        usersLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        VBox leftPanel = new VBox(10, usersLabel, userList);
        leftPanel.setPadding(new Insets(10));
        leftPanel.setPrefWidth(200);
        leftPanel.setStyle("-fx-background-color: #f5f5f5;");

        // 🔹 Cột giữa: danh sách mail (file)
        Label mailsLabel = new Label("📁 Mail Files");
        mailsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        VBox midPanel = new VBox(10, mailsLabel, mailList);
        midPanel.setPadding(new Insets(10));
        midPanel.setPrefWidth(250);
        midPanel.setStyle("-fx-background-color: #fafafa;");

        // 🔹 Cột phải: hiển thị nội dung mail
        Label contentLabel = new Label("✉️ Mail Content");
        contentLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        mailContentArea.setEditable(false);
        mailContentArea.setWrapText(true);
        mailContentArea.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px;");
        VBox rightPanel = new VBox(10, contentLabel, mailContentArea);
        rightPanel.setPadding(new Insets(10));
        VBox.setVgrow(mailContentArea, Priority.ALWAYS);

        // 🔹 Bố trí 3 phần
        HBox mainLayout = new HBox(leftPanel, midPanel, rightPanel);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);
        view.setCenter(mainLayout);

        // 🔹 Khi chọn user → tải danh sách mail
        userList.setOnMouseClicked(e -> {
            String selectedUser = userList.getSelectionModel().getSelectedItem();
            if (selectedUser != null) {
                loadMailFiles(selectedUser);
            }
        });

        // 🔹 Khi chọn mail file → hiển thị nội dung
        mailList.setOnMouseClicked(e -> {
            String selectedUser = userList.getSelectionModel().getSelectedItem();
            String selectedFile = mailList.getSelectionModel().getSelectedItem();
            if (selectedUser != null && selectedFile != null) {
                showMailContent(selectedUser, selectedFile);
            }
        });
    }

    private void loadUsers() {
        JSONArray users = DbHelper.getAllUsers();
        userList.getItems().clear();
        for (int i = 0; i < users.length(); i++) {
            userList.getItems().add(users.getJSONObject(i).getString("email"));
        }
    }

    private void loadMailFiles(String userEmail) {
        JSONArray mails = DbHelper.getInbox(userEmail);
        mailList.getItems().clear();

        for (int i = 0; i < mails.length(); i++) {
            JSONObject m = mails.getJSONObject(i);
            mailList.getItems().add(m.getString("file"));
        }

        mailContentArea.clear();
    }

    private void showMailContent(String userEmail, String fileName) {
        JSONArray mails = DbHelper.getInbox(userEmail);
        for (int i = 0; i < mails.length(); i++) {
            JSONObject m = mails.getJSONObject(i);
            if (m.getString("file").equals(fileName)) {
                mailContentArea.setText(m.getString("content"));
                break;
            }
        }
    }
}
