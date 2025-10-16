package client;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class MailScene {
    private final MainApp app;
    private final String userEmail;
    private final BorderPane view;
    private JSONArray mails;

    public MailScene(MainApp app, String userEmail) {
        this.app = app;
        this.userEmail = userEmail;
        this.view = createView();
    }

    public BorderPane getView() {
        return view;
    }

    private BorderPane createView() {
        // 🔹 Cột 1: Soạn mail
        Label composeLabel = new Label("✉️ Compose Mail");
        composeLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        TextField toField = new TextField();
        toField.setPromptText("To");

        TextField subjectField = new TextField();
        subjectField.setPromptText("Subject");

        TextArea contentArea = new TextArea();
        contentArea.setPromptText("Write your message here...");
        contentArea.setPrefHeight(300);

        Button sendBtn = new Button("Send");
        Label sendMsg = new Label();

        sendBtn.setOnAction(e -> {
            JSONObject res = MailClient.sendMail(
                    userEmail,
                    toField.getText(),
                    subjectField.getText(),
                    contentArea.getText()
            );
            if ("ok".equals(res.optString("status"))) {
                sendMsg.setText("✅ Mail sent successfully!");
                toField.clear(); subjectField.clear(); contentArea.clear();
            } else {
                sendMsg.setText("❌ " + res.optString("message", "Error sending mail"));
            }
        });

        VBox composeBox = new VBox(10, composeLabel, toField, subjectField, contentArea, sendBtn, sendMsg);
        composeBox.setPadding(new Insets(15));
        composeBox.setPrefWidth(300);
        composeBox.setStyle("-fx-background-color: #f9f9f9;");

        // 🔹 Cột 2: Danh sách mail
        Label inboxLabel = new Label("📥 Inbox");
        inboxLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        ListView<String> inboxList = new ListView<>();
        Button refreshBtn = new Button("🔄 Refresh Inbox");

        refreshBtn.setOnAction(e -> {
            JSONObject res = MailClient.getInbox(userEmail);
            inboxList.getItems().clear();

            if ("ok".equals(res.optString("status"))) {
                this.mails = res.optJSONArray("inbox");
                for (int i = 0; i < mails.length(); i++) {
                    JSONObject m = mails.getJSONObject(i);
                    inboxList.getItems().add(m.getString("file"));
                }
            } else {
                inboxList.getItems().add("❌ " + res.optString("message", "Failed to load inbox."));
            }
        });

        VBox inboxBox = new VBox(10, inboxLabel, refreshBtn, inboxList);
        inboxBox.setPadding(new Insets(15));
        inboxBox.setPrefWidth(250);
        inboxBox.setStyle("-fx-background-color: #ffffff;");

        // 🔹 Cột 3: Nội dung mail
        Label detailLabel = new Label("📧 Mail Content");
        detailLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");

        TextArea mailDetail = new TextArea();
        mailDetail.setEditable(false);
        mailDetail.setWrapText(true);
        mailDetail.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px;");
        VBox detailBox = new VBox(10, detailLabel, mailDetail);
        detailBox.setPadding(new Insets(15));
        VBox.setVgrow(mailDetail, Priority.ALWAYS);

        // 🔹 Khi chọn mail trong danh sách
        inboxList.setOnMouseClicked(e -> {
            int idx = inboxList.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && mails != null && idx < mails.length()) {
                JSONObject m = mails.getJSONObject(idx);
                mailDetail.setText(m.getString("content"));
            }
        });

        // 🔹 Dùng SplitPane để chia 3 cột
        SplitPane splitPane = new SplitPane(composeBox, inboxBox, detailBox);
        splitPane.setDividerPositions(0.3, 0.6);

        BorderPane root = new BorderPane(splitPane);
        return root;
    }
}
