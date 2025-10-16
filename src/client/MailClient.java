package client;

import org.json.JSONObject;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class MailClient {
    private static final int SERVER_PORT = 5000;
    private static final String SERVER_HOST = "localhost";

    // Gửi request JSON tới server và nhận phản hồi
    public static JSONObject sendRequest(JSONObject req) {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(2000); // Timeout 2s

            InetAddress addr = InetAddress.getByName(SERVER_HOST);
            byte[] data = req.toString().getBytes(StandardCharsets.UTF_8);

            DatagramPacket packet = new DatagramPacket(data, data.length, addr, SERVER_PORT);
            socket.send(packet);

            byte[] buffer = new byte[8192];
            DatagramPacket response = new DatagramPacket(buffer, buffer.length);
            socket.receive(response);

            String resStr = new String(response.getData(), 0, response.getLength(), StandardCharsets.UTF_8);
            return new JSONObject(resStr);

        } catch (SocketTimeoutException e) {
            System.err.println("⏳ Server không phản hồi (timeout).");
            return new JSONObject().put("status", "timeout");
        } catch (Exception e) {
            e.printStackTrace();
            return new JSONObject().put("status", "error");
        }
    }

    // Đăng ký tài khoản
    public static JSONObject register(String name, String email, String password) {
        JSONObject req = new JSONObject();
        req.put("type", "register");
        req.put("name", name);
        req.put("email", email);
        req.put("password", password);
        return sendRequest(req);
    }

    // Đăng nhập
    public static JSONObject login(String email, String password) {
        JSONObject req = new JSONObject();
        req.put("type", "login");
        req.put("email", email);
        req.put("password", password);
        return sendRequest(req);
    }

    // Gửi mail
    public static JSONObject sendMail(String sender, String receiver, String subject, String content) {
        JSONObject req = new JSONObject();
        req.put("type", "sendMail");
        req.put("sender", sender);
        req.put("receiver", receiver);
        req.put("subject", subject);
        req.put("content", content);
        return sendRequest(req);
    }

    // Xem hộp thư đến
    public static JSONObject getInbox(String email) {
        JSONObject req = new JSONObject();
        req.put("type", "getInbox");
        req.put("email", email);
        return sendRequest(req);
    }
}
