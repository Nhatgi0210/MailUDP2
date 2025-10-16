package server;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class MailItem {
    private final StringProperty sender;
    private final StringProperty subject;
    private final StringProperty time;
    private final String content;

    public MailItem(String sender, String subject, String time, String content) {
        this.sender = new SimpleStringProperty(sender);
        this.subject = new SimpleStringProperty(subject);
        this.time = new SimpleStringProperty(time);
        this.content = content;
    }

    public StringProperty senderProperty() { return sender; }
    public StringProperty subjectProperty() { return subject; }
    public StringProperty timeProperty() { return time; }

    public String getContent() {
    	return "From: " + sender +
                "\nSubject: " + subject +
                "\n\n" +content;
    	 
    	}
}
