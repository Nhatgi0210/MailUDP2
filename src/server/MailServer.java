package server;

import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;
import models.DbHelper;

public class MailServer {
    private static final int PORT = 5000;

    public static void main(String[] args) {
        DbHelper.initDatabase();

        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            System.out.println("📡 MailServer is running on port " + PORT + " ...");

            byte[] buffer = new byte[8192];

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String received = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                JSONObject req = new JSONObject(received);

                JSONObject res = RequestHandler.handle(req);

                byte[] replyData = res.toString().getBytes(StandardCharsets.UTF_8);
                DatagramPacket reply = new DatagramPacket(
                        replyData,
                        replyData.length,
                        packet.getAddress(),
                        packet.getPort()
                );

                socket.send(reply);
                System.out.println("✅ Handled request: " + req.getString("type"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
