package models;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

public class DbHelper {
    private static final Path DATA_DIR = Paths.get("mail_data");
    private static final Path USERS_FILE = DATA_DIR.resolve("users.txt");

    // 🔹 Khởi tạo hệ thống thư mục
    public static void initDatabase() {
        try {
            if (!Files.exists(DATA_DIR)) {
                Files.createDirectories(DATA_DIR);
            }
            if (!Files.exists(USERS_FILE)) {
                Files.createFile(USERS_FILE);
            }
            System.out.println("📁 Mail storage initialized successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 🔹 Mã hóa cơ bản mật khẩu
    private static String encodePassword(String password) {
        return Base64.getEncoder().encodeToString(password.getBytes());
    }

    private static boolean matchPassword(String raw, String encoded) {
        return encodePassword(raw).equals(encoded);
    }

    // 🔹 Thêm user mới
    public static synchronized boolean addUser(String name, String email, String password) {
        try {
            if (userExists(email)) return false;

            Files.writeString(USERS_FILE, name + "," + email + "," + encodePassword(password) + "\n",
                    StandardOpenOption.APPEND);

            Path userDir = DATA_DIR.resolve(email);
            Files.createDirectories(userDir);

            System.out.println("👤 User created: " + email);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 🔹 Kiểm tra user tồn tại
    public static boolean userExists(String email) {
        try (BufferedReader br = Files.newBufferedReader(USERS_FILE)) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2 && parts[1].equals(email)) {
                    return true;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 🔹 Xác thực user
    public static boolean validateUser(String email, String password) {
        try (BufferedReader br = Files.newBufferedReader(USERS_FILE)) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3 && parts[1].equals(email)) {
                    return matchPassword(password, parts[2]);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 🔹 Lưu mail vào thư mục người nhận
    public static boolean saveMail(String sender, String receiver, String subject, String content) {
        if (!userExists(receiver)) {
            System.err.println("⚠️ Receiver does not exist: " + receiver);
            return false;
        }

        try {
            Path receiverDir = DATA_DIR.resolve(receiver);
            if (!Files.exists(receiverDir)) {
                Files.createDirectories(receiverDir);
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String safeSubject = subject.replaceAll("[^a-zA-Z0-9_\\- ]", "_");
            Path mailFile = receiverDir.resolve(timestamp + "_" + safeSubject + ".txt");

            String mailData = "From: " + sender + "\n"
                    + "To: " + receiver + "\n"
                    + "Subject: " + subject + "\n"
                    + "Time: " + timestamp + "\n\n"
                    + content;

            Files.writeString(mailFile, mailData);
            System.out.println("📨 Mail saved to " + mailFile);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 🔹 Lấy tất cả người dùng (cho admin)
    public static JSONArray getAllUsers() {
        JSONArray arr = new JSONArray();
        try (BufferedReader br = Files.newBufferedReader(USERS_FILE)) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    arr.put(new JSONObject()
                            .put("name", parts[0])
                            .put("email", parts[1]));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return arr;
    }

    // 🔹 Lấy danh sách mail (dạng JSON) của một user
    public static JSONArray getInbox(String userEmail) {
        JSONArray arr = new JSONArray();
        Path userDir = DATA_DIR.resolve(userEmail);
        if (!Files.exists(userDir)) return arr;

        try {
            Files.list(userDir)
                    .filter(p -> p.toString().endsWith(".txt"))
                    .sorted((a, b) -> b.getFileName().toString().compareTo(a.getFileName().toString()))
                    .forEach(path -> {
                        try {
                            String content = Files.readString(path);
                            JSONObject mail = new JSONObject()
                                    .put("file", path.getFileName().toString())
                                    .put("content", content);
                            arr.put(mail);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }
        return arr;
    }
}
