package client;

import org.json.JSONObject;

public class TestMailClient {
    public static void main(String[] args) {
//        // 1️⃣ Đăng ký tài khoản
//        System.out.println("=== Register ===");
//        JSONObject res1 = MailClient.register("UserA", "a@mail.com", "1234");
//        System.out.println(res1);
//
//        JSONObject res2 = MailClient.register("UserB", "b@mail.com", "abcd");
//        System.out.println(res2);
//
//        // 2️⃣ Đăng nhập
//        System.out.println("\n=== Login ===");
//        JSONObject res3 = MailClient.login("a@mail.com", "1234");
//        System.out.println(res3);

        // 3️⃣ Gửi mail
        System.out.println("\n=== Send Mail ===");
        JSONObject res4 = MailClient.sendMail("a@mail.com", "b@mail.com", "Chào bạn", "Xin chào từ UserA!");
        System.out.println(res4);

        // 4️⃣ Xem hộp thư đến
        System.out.println("\n=== Get Inbox ===");
        JSONObject res5 = MailClient.getInbox("b@mail.com");
        System.out.println(res5.toString(2)); // In đẹp
    }
}
