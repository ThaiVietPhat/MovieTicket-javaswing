package util;

import dao.DBConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Chạy class này để kiểm tra kết nối DB.
 * Run → DBTest.main()
 */
public class DBTest {

    public static void main(String[] args) {
        System.out.println("=== DBTest bắt đầu ===");

        try (Connection conn = DBConnection.getConnection();
             Statement  stmt = conn.createStatement()) {

            System.out.println("✔ Kết nối thành công!");

            // Kiểm tra số row mỗi bảng
            String[] tables = {"Movie", "Room", "ShowTime", "Customer", "Ticket", "[User]"};
            System.out.println("\n--- Kiểm tra dữ liệu ---");
            for (String table : tables) {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table);
                if (rs.next()) {
                    System.out.printf("  %-12s : %d rows%n", table, rs.getInt(1));
                }
                rs.close();
            }

            System.out.println("\n=== DBTest PASSED ✔ ===");

        } catch (Exception e) {
            System.err.println("✘ Kết nối thất bại: " + e.getMessage());
            System.err.println("\nGợi ý:");
            System.err.println("  1. SQL Server đang chạy chưa? (SQL Server Configuration Manager)");
            System.err.println("  2. TCP/IP port 1433 đã bật chưa?");
            System.err.println("  3. Nếu dùng SQL Auth, đổi USE_WINDOWS_AUTH = false trong DBConnection.java");
            System.err.println("  4. Firewall có block port 1433 không?");
            e.printStackTrace();
        } finally {
            DBConnection.close();
        }
    }
}
