package models;

import java.sql.ResultSet;

public class TestDb {
    public static void main(String[] args) {
        // 1️⃣ Khởi tạo cơ sở dữ liệu
        System.out.println("=== Test 1: Init Database ===");
        DbHelper.initDatabase();

        // 2️⃣ Thêm user mới
        System.out.println("\n=== Test 2: Add User ===");
        boolean added1 = DbHelper.addUser("Admin", "admin@mail.com", "123456");
        boolean added2 = DbHelper.addUser("Alice", "alice@mail.com", "abc123");
        System.out.println("Add Admin: " + added1);
        System.out.println("Add Alice: " + added2);

        // 3️⃣ Kiểm tra đăng nhập
        System.out.println("\n=== Test 3: Validate User ===");
        boolean loginOk = DbHelper.validateUser("admin@mail.com", "123456");
        boolean loginFail = DbHelper.validateUser("admin@mail.com", "wrongpass");
        System.out.println("Login correct password: " + loginOk);
        System.out.println("Login wrong password: " + loginFail);

        // 4️⃣ Gửi mail & đọc inbox
        System.out.println("\n=== Test 4: Send & Get Mails ===");
        DbHelper.saveMail("admin@mail.com", "alice@mail.com", "Hello", "Hi Alice, this is Admin!");
        DbHelper.saveMail("alice@mail.com", "admin@mail.com", "Re: Hello", "Hi Admin, got your message!");

//        System.out.println("Inbox of Alice:");
//        try (ResultSet rs = DbHelper.getInbox("alice@mail.com")) {
//            while (rs.next()) {
//                System.out.printf("- From: %s | Subject: %s | Content: %s | Time: %s%n",
//                        rs.getString("sender"),
//                        rs.getString("subject"),
//                        rs.getString("content"),
//                        rs.getString("timestamp"));
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        System.out.println("\nInbox of Admin:");
//        try (ResultSet rs = DbHelper.getInbox("admin@mail.com")) {
//            while (rs.next()) {
//                System.out.printf("- From: %s | Subject: %s | Content: %s | Time: %s%n",
//                        rs.getString("sender"),
//                        rs.getString("subject"),
//                        rs.getString("content"),
//                        rs.getString("timestamp"));
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }
}
