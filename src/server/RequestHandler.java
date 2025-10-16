package server;

import models.DbHelper;

import org.json.JSONArray;
import org.json.JSONObject;
import java.sql.ResultSet;
import java.util.ArrayList;

public class RequestHandler {

    public static JSONObject handle(JSONObject req) {
        String type = req.optString("type", "");
        JSONObject res = new JSONObject();

        switch (type) {
            case "register":
                String name = req.optString("name");
                String email = req.optString("email");
                String password = req.optString("password");
                boolean added = DbHelper.addUser(name, email, password);
                res.put("status", added ? "ok" : "fail");
                break;

            case "login":
                email = req.optString("email");
                password = req.optString("password");
                boolean valid = DbHelper.validateUser(email, password);
                res.put("status", valid ? "ok" : "fail");
                break;

            case "sendMail":
                String sender = req.optString("sender");
                String receiver = req.optString("receiver");
                String subject = req.optString("subject");
                String content = req.optString("content");
                boolean sent = DbHelper.saveMail(sender, receiver, subject, content);
                res.put("status", sent ? "ok" : "fail");
                break;

            case "getInbox":
                email = req.optString("email");
                JSONArray mails = DbHelper.getInbox(email);
                res.put("status", "ok");
                res.put("inbox", mails);
                break;

            default:
                res.put("status", "error");
                res.put("message", "Unknown request type");
        }

        return res;
    }
}
