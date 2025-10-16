
package models;

import java.sql.*;
import java.nio.file.*;
import java.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

public class DbHelper2 {
    private static final String DB_URL = "jdbc:sqlite:mailapp.db";

    // 🔹 Khởi tạo CSDL bằng file init.sql
    public static void initDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            String sql = Files.readString(Paths.get("src/lib/init.sql"));
            stmt.executeUpdate(sql);
            System.out.println("Database initialized successfully.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔹 Mã hóa cơ bản (Base64)
    private static String encodePassword(String password) {
        return Base64.getEncoder().encodeToString(password.getBytes());
    }

    private static boolean matchPassword(String raw, String encoded) {
        return encodePassword(raw).equals(encoded);
    }

    // 🔹 Thêm người dùng mới
    public static boolean addUser(String name, String email, String password) {
        String encoded = encodePassword(password);
        String sql = "INSERT INTO users(name, email, password) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, encoded);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error adding user: " + e.getMessage());
            return false;
        }
    }

    // 🔹 Xác thực người dùng
    public static boolean validateUser(String email, String password) {
        String sql = "SELECT password FROM users WHERE email = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return matchPassword(password, rs.getString("password"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    public static boolean userExists(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // 🔹 Lưu mail
    public static boolean saveMail(String sender, String receiver, String subject, String content) {
    	if (!userExists(receiver)) {
            System.err.println("Receiver does not exist: " + receiver);
            return false;
        }
        String sql = "INSERT INTO mails(sender, receiver, subject, content, timestamp ) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, sender);
            pstmt.setString(2, receiver);
            pstmt.setString(3, subject);
            pstmt.setString(4, content);
            pstmt.setString(5, java.time.LocalDateTime.now().toString());
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

  
 // Lấy toàn bộ danh sách user
    public static JSONArray getAllUsers() {
        JSONArray arr = new JSONArray();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT name, email FROM users")) {
            while (rs.next()) {
                JSONObject obj = new JSONObject();
                obj.put("name", rs.getString("name"));
                obj.put("email", rs.getString("email"));
                arr.put(obj);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return arr;
    }

    // Lấy toàn bộ mail gửi đến 1 user
    public static JSONArray getInbox(String userEmail) {
        JSONArray arr = new JSONArray();
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM mails WHERE receiver=? ORDER BY timestamp DESC")) {
            ps.setString(1, userEmail);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                JSONObject m = new JSONObject();
                m.put("sender", rs.getString("sender"));
                m.put("subject", rs.getString("subject"));
                m.put("content", rs.getString("content"));
                m.put("timestamp", rs.getString("timestamp"));
                arr.put(m);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return arr;
    }
   

}

