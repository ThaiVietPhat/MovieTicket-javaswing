package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton quản lý kết nối JDBC đến SQL Server.
 *
 * Mặc định dùng Windows Authentication (integratedSecurity=true).
 * Nếu dùng SQL Server Auth, đổi USE_WINDOWS_AUTH = false
 * và điền SQL_USER / SQL_PASSWORD bên dưới.
 */
public class DBConnection {

    // ----------------------------------------------------------------
    //  Cấu hình kết nối — chỉnh ở đây
    // ----------------------------------------------------------------
    private static final String SERVER   = "localhost";
    private static final int    PORT     = 1433;
    private static final String DATABASE = "TicketMovieDB";

    /** true  = Windows Authentication (không cần user/pass)
     *  false = SQL Server Authentication (điền USER + PASSWORD) */
    private static final boolean USE_WINDOWS_AUTH = false;

    private static final String SQL_USER     = "sa";
    private static final String SQL_PASSWORD = "sapassword";
    // ----------------------------------------------------------------

    private static Connection instance = null;

    /** Trả về Connection duy nhất (tạo mới nếu chưa có hoặc đã đóng). */
    public static Connection getConnection() throws SQLException {
        if (instance == null || instance.isClosed()) {
            instance = createConnection();
        }
        return instance;
    }

    private static Connection createConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Không tìm thấy JDBC driver. Kiểm tra JAR đã được add vào classpath chưa.", e);
        }
        String url = buildUrl();
        System.out.println("[DB] Connecting: " + url);
        Connection conn = DriverManager.getConnection(url);
        System.out.println("[DB] Connected to: " + conn.getCatalog());
        return conn;
    }

    private static String buildUrl() {
        StringBuilder sb = new StringBuilder();
        sb.append("jdbc:sqlserver://").append(SERVER).append(":").append(PORT)
          .append(";databaseName=").append(DATABASE)
          .append(";encrypt=false")
          .append(";trustServerCertificate=true");

        if (USE_WINDOWS_AUTH) {
            sb.append(";integratedSecurity=true");
        } else {
            sb.append(";user=").append(SQL_USER)
              .append(";password=").append(SQL_PASSWORD);
        }
        return sb.toString();
    }

    /** Đóng connection khi tắt ứng dụng. */
    public static void close() {
        if (instance != null) {
            try {
                instance.close();
                System.out.println("[DB] Connection closed.");
            } catch (SQLException e) {
                System.err.println("[DB] Error closing connection: " + e.getMessage());
            }
        }
    }

    // Không cho khởi tạo từ ngoài
    private DBConnection() {}
}
