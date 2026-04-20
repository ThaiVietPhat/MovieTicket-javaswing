# 🎬 TicketMovieSwing — Hệ thống Quản lý Rạp Chiếu Phim

Ứng dụng desktop quản lý bán vé rạp chiếu phim, xây dựng bằng **Java Swing** thuần (Nimbus L&F), lưu trữ dữ liệu với **Microsoft SQL Server**.

---

## 🚀 Hướng dẫn chạy

### Yêu cầu
- JDK 21+
- SQL Server 2019+ (Mixed Mode Authentication bật)
- IntelliJ IDEA

### Các bước

1. **Tạo database** — mở SSMS, chạy toàn bộ file `sql/init.sql`
2. **Mở project** trong IntelliJ
3. **Thêm JDBC driver** — `File → Project Structure → Modules → Dependencies → +` → chọn `jdbc/mssql-jdbc-13.4.0.jre11.jar`
4. **Chạy ứng dụng** — Run `Main.java`
5. **Đăng nhập** bằng tài khoản bên dưới

### Tài khoản mặc định

| Tài khoản | Mật khẩu  | Quyền |
|-----------|-----------|-------|
| admin     | admin123  | Admin |
| staff1    | staff123  | Staff |
| staff2    | staff123  | Staff |

---

## 🗄️ Cấu hình kết nối

Chỉnh trong `src/dao/DBConnection.java`:

```java
private static final String SERVER   = "localhost";
private static final int    PORT     = 1433;
private static final String DATABASE = "TicketMovieDB";

private static final boolean USE_WINDOWS_AUTH = false;
private static final String  SQL_USER         = "sa";
private static final String  SQL_PASSWORD     = "sapassword";
```

---

## 📦 Cấu trúc project

```
TicketMovieSwing/
├── jdbc/
│   └── mssql-jdbc-13.4.0.jre11.jar
├── sql/
│   └── init.sql                    ← Tạo DB + seed data
└── src/
    ├── Main.java                   ← Entry point
    ├── model/
    │   ├── Movie.java
    │   ├── Room.java
    │   ├── ShowTime.java
    │   ├── Customer.java
    │   ├── Ticket.java
    │   └── User.java
    ├── dao/
    │   ├── DBConnection.java       ← Singleton JDBC
    │   ├── MovieDAO.java
    │   ├── RoomDAO.java
    │   ├── ShowTimeDAO.java
    │   ├── CustomerDAO.java
    │   ├── TicketDAO.java
    │   └── UserDAO.java
    ├── service/
    │   ├── AuthService.java        ← Quản lý session đăng nhập
    │   ├── TicketService.java      ← Logic bán vé
    │   └── ReportService.java      ← Thống kê doanh thu
    ├── ui/
    │   ├── LoginFrame.java
    │   ├── MainFrame.java          ← Sidebar + CardLayout
    │   ├── MoviePanel.java
    │   ├── ShowTimePanel.java
    │   ├── SellTicketPanel.java    ← Luồng bán vé 4 bước
    │   ├── CustomerPanel.java
    │   ├── RoomPanel.java
    │   ├── ViewTicketPanel.java
    │   ├── ReportPanel.java
    │   └── UserManagementPanel.java
    └── util/
        ├── UIUtil.java             ← Factory button/table/style
        └── DBTest.java             ← Test kết nối DB
```

---

## 🗄️ Database — TicketMovieDB

### Sơ đồ quan hệ

```
Movie ──1:N── ShowTime ──N:1── Room
                  │
                 1:N
                  │
               Ticket ──N:1── Customer

User (độc lập — quản lý tài khoản staff/admin)
```

### 6 bảng chính

| Bảng      | Các cột chính                                                    |
|-----------|------------------------------------------------------------------|
| Movie     | movieId, title, genre, duration, status (showing/ended)          |
| Room      | roomId, roomName, totalSeats, seatLayout (VD: 8x10)              |
| ShowTime  | showId, movieId (FK), roomId (FK), showDate, showTime            |
| Customer  | customerId, fullName, phone, email                               |
| Ticket    | ticketId, showId (FK), customerId (FK), seatNumber, price, status (booked/cancelled), bookedAt |
| User      | userId, username, password, role (admin/staff)                   |

---

## 🖥️ Màn hình ứng dụng

```
Đăng nhập
    └── Menu chính (sidebar trái)
            ├── 🎥 Quản lý phim         Thêm / Sửa / Xóa phim
            ├── 📅 Lịch chiếu           Tạo / Xóa suất chiếu
            ├── 🎫 Bán vé               Luồng 4 bước (nghiệp vụ chính)
            ├── 👥 Quản lý KH           Thêm / Sửa / Tìm kiếm KH
            ├── 🏠 Quản lý phòng        Thêm / Sửa phòng chiếu
            ├── 🗂️ Vé đã đặt            Tra cứu / Hủy vé
            ├── 📊 Báo cáo              Doanh thu ngày / tháng
            └── ⚙️ Quản lý tài khoản   Chỉ Admin thấy
```

---

## 🎫 Luồng bán vé (nghiệp vụ chính)

```
Bước 1 │ Chọn phim (đang chiếu) → chọn suất chiếu
Bước 2 │ Sơ đồ ghế phòng hiển thị dạng lưới
        │   🟢 Xanh = trống    🔴 Đỏ = đã đặt    🔵 Xanh dương = đang chọn
Bước 3 │ Nhập SĐT → tự động tìm KH có sẵn, hoặc tạo mới
Bước 4 │ Xem phiếu xác nhận → Đặt vé → Lưu DB + hiển thị mã vé
```

---

## 👥 Phân quyền

| Chức năng           | Staff | Admin |
|---------------------|:-----:|:-----:|
| Quản lý phim        | ✅    | ✅    |
| Lịch chiếu          | ✅    | ✅    |
| Bán vé              | ✅    | ✅    |
| Quản lý KH          | ✅    | ✅    |
| Quản lý phòng       | ✅    | ✅    |
| Xem / Hủy vé        | ✅    | ✅    |
| Báo cáo doanh thu   | ✅    | ✅    |
| Quản lý tài khoản   | ❌    | ✅    |

---

## 🛠️ Công nghệ

| Thành phần   | Chi tiết                        |
|--------------|---------------------------------|
| Ngôn ngữ     | Java 21                         |
| UI           | Java Swing — Nimbus L&F         |
| Database     | Microsoft SQL Server 2019+      |
| JDBC Driver  | mssql-jdbc 13.4.0               |
| IDE          | IntelliJ IDEA 2025              |
