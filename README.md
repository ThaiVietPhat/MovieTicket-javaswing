# 🎬 TicketMovieSwing — Hệ thống Quản lý Rạp Chiếu Phim

Ứng dụng desktop quản lý bán vé rạp chiếu phim, xây dựng bằng **Java Swing** thuần, lưu trữ dữ liệu với **Microsoft SQL Server**.

---

## 📋 Mô tả dự án

Hệ thống hỗ trợ nhân viên rạp chiếu phim thực hiện toàn bộ quy trình:
- Quản lý phim, phòng chiếu, suất chiếu
- Bán vé theo sơ đồ ghế trực quan
- Quản lý thông tin khách hàng
- Xem báo cáo doanh thu, thống kê

Phân quyền hai cấp: **Admin** (toàn quyền) và **Staff** (nghiệp vụ cơ bản).

---

## 🗄️ Cơ sở dữ liệu — SQL Server

### Sơ đồ thực thể (ERD)

```
Movie ──1:N── ShowTime ──N:1── Room
                  │
                 1:N
                  │
               Ticket
                  │
                N:1
                  │
              Customer

User (staff/admin — độc lập)
```

### Các bảng chính

#### `Movie` — Phim
| Cột | Kiểu | Ghi chú |
|-----|------|---------|
| movieId | INT (PK) | Auto increment |
| title | NVARCHAR(255) | Tên phim |
| genre | NVARCHAR(100) | Thể loại |
| duration | INT | Thời lượng (phút) |
| status | VARCHAR(10) | `showing` / `ended` |

#### `Room` — Phòng chiếu
| Cột | Kiểu | Ghi chú |
|-----|------|---------|
| roomId | INT (PK) | Auto increment |
| roomName | NVARCHAR(100) | Tên phòng |
| totalSeats | INT | Tổng số ghế |
| seatLayout | VARCHAR(20) | Định dạng `rows×cols` (VD: `8×10`) |

#### `ShowTime` — Suất chiếu
| Cột | Kiểu | Ghi chú |
|-----|------|---------|
| showId | INT (PK) | Auto increment |
| movieId | INT (FK) | Tham chiếu Movie |
| roomId | INT (FK) | Tham chiếu Room |
| showDate | DATE | Ngày chiếu |
| showTime | TIME | Giờ chiếu |

#### `Customer` — Khách hàng
| Cột | Kiểu | Ghi chú |
|-----|------|---------|
| customerId | INT (PK) | Auto increment |
| fullName | NVARCHAR(255) | Họ tên |
| phone | VARCHAR(15) | Số điện thoại |
| email | VARCHAR(255) | Email |

#### `Ticket` — Vé
| Cột | Kiểu | Ghi chú |
|-----|------|---------|
| ticketId | INT (PK) | Auto increment |
| showId | INT (FK) | Tham chiếu ShowTime |
| customerId | INT (FK) | Tham chiếu Customer |
| seatNumber | VARCHAR(10) | Mã ghế (VD: `A5`) |
| price | DECIMAL(10,2) | Giá vé |
| status | VARCHAR(10) | `booked` / `cancelled` |

#### `User` — Tài khoản hệ thống
| Cột | Kiểu | Ghi chú |
|-----|------|---------|
| userId | INT (PK) | Auto increment |
| username | VARCHAR(50) | Tên đăng nhập |
| password | VARCHAR(255) | Mật khẩu (hash) |
| role | VARCHAR(10) | `admin` / `staff` |

### Script tạo database

```sql
CREATE DATABASE TicketMovieDB;
USE TicketMovieDB;

CREATE TABLE Movie (
    movieId   INT PRIMARY KEY IDENTITY,
    title     NVARCHAR(255) NOT NULL,
    genre     NVARCHAR(100),
    duration  INT,
    status    VARCHAR(10) DEFAULT 'showing' CHECK (status IN ('showing','ended'))
);

CREATE TABLE Room (
    roomId      INT PRIMARY KEY IDENTITY,
    roomName    NVARCHAR(100) NOT NULL,
    totalSeats  INT NOT NULL,
    seatLayout  VARCHAR(20)          -- e.g. '8x10'
);

CREATE TABLE ShowTime (
    showId    INT PRIMARY KEY IDENTITY,
    movieId   INT NOT NULL REFERENCES Movie(movieId),
    roomId    INT NOT NULL REFERENCES Room(roomId),
    showDate  DATE NOT NULL,
    showTime  TIME NOT NULL
);

CREATE TABLE Customer (
    customerId  INT PRIMARY KEY IDENTITY,
    fullName    NVARCHAR(255) NOT NULL,
    phone       VARCHAR(15),
    email       VARCHAR(255)
);

CREATE TABLE Ticket (
    ticketId    INT PRIMARY KEY IDENTITY,
    showId      INT NOT NULL REFERENCES ShowTime(showId),
    customerId  INT NOT NULL REFERENCES Customer(customerId),
    seatNumber  VARCHAR(10) NOT NULL,
    price       DECIMAL(10,2),
    status      VARCHAR(10) DEFAULT 'booked' CHECK (status IN ('booked','cancelled'))
);

CREATE TABLE [User] (
    userId    INT PRIMARY KEY IDENTITY,
    username  VARCHAR(50) UNIQUE NOT NULL,
    password  VARCHAR(255) NOT NULL,
    role      VARCHAR(10) DEFAULT 'staff' CHECK (role IN ('admin','staff'))
);

-- Tài khoản admin mặc định (password: admin123)
INSERT INTO [User] (username, password, role) VALUES ('admin', 'admin123', 'admin');
```

---

## 🖥️ Màn hình ứng dụng

```
Đăng nhập
    └── Menu chính
            ├── Quản lý phim        (Thêm / Sửa / Xóa phim)
            ├── Lịch chiếu          (Tạo / Xem suất chiếu)
            ├── Bán vé              (Chọn ghế + thanh toán)
            ├── Quản lý KH          (Thêm / Tra cứu khách hàng)
            ├── Quản lý phòng       (Thêm / Sửa phòng chiếu)
            ├── Xem vé đã đặt       (Tra cứu / Hủy vé)
            ├── Báo cáo             (Doanh thu / Thống kê)
            └── Quản lý tài khoản   (Chỉ Admin)
```

> **Lưu ý phân quyền:** Nhân viên (`staff`) không thấy mục *Quản lý tài khoản*. Tất cả màn hình được kiểm tra quyền khi khởi tạo.

---

## 🎫 Luồng nghiệp vụ chính — Bán vé

```
1. Chọn phim      →  Danh sách phim đang chiếu (status = 'showing')
2. Chọn suất chiếu →  Lọc theo phim đã chọn, hiển thị ngày/giờ/phòng
3. Chọn ghế       →  Sơ đồ phòng dạng lưới (JButton mỗi ghế)
                      Ghế đã đặt → disabled / màu đỏ
                      Ghế trống  → màu xanh, có thể click
4. Nhập thông tin KH → Tìm theo SĐT (nếu đã có) hoặc tạo mới
5. Xác nhận + In vé → Lưu Ticket vào DB, hiển thị dialog / in ra console
```

---

## 📦 Cấu trúc package

```
src/
├── model/
│   ├── Movie.java
│   ├── Room.java
│   ├── ShowTime.java
│   ├── Customer.java
│   ├── Ticket.java
│   └── User.java
│
├── dao/
│   ├── DBConnection.java       ← Singleton kết nối SQL Server
│   ├── MovieDAO.java
│   ├── RoomDAO.java
│   ├── ShowTimeDAO.java
│   ├── CustomerDAO.java
│   ├── TicketDAO.java
│   └── UserDAO.java
│
├── service/
│   ├── AuthService.java        ← Đăng nhập, kiểm tra quyền
│   ├── TicketService.java      ← Logic bán vé, kiểm tra ghế trống
│   └── ReportService.java      ← Thống kê doanh thu
│
├── ui/
│   ├── LoginFrame.java
│   ├── MainFrame.java          ← JFrame chính với JMenuBar / CardLayout
│   ├── MoviePanel.java
│   ├── ShowTimePanel.java
│   ├── SellTicketPanel.java    ← Sơ đồ ghế
│   ├── CustomerPanel.java
│   ├── RoomPanel.java
│   ├── ViewTicketPanel.java
│   ├── ReportPanel.java
│   └── UserManagementPanel.java
│
└── util/
    ├── DateUtil.java
    └── FormatUtil.java
```

---

## ⚙️ Cấu hình kết nối SQL Server

Chỉnh sửa thông tin trong `DBConnection.java`:

```java
private static final String URL =
    "jdbc:sqlserver://localhost:1433;databaseName=TicketMovieDB;encrypt=false";
private static final String USER = "sa";
private static final String PASSWORD = "your_password";
```

Thêm dependency JDBC driver vào project (Maven hoặc thêm JAR thủ công):

```xml
<!-- Maven -->
<dependency>
    <groupId>com.microsoft.sqlserver</groupId>
    <artifactId>mssql-jdbc</artifactId>
    <version>12.4.2.jre11</version>
</dependency>
```

Hoặc tải file `mssql-jdbc-xx.jar` từ [Microsoft JDBC Driver](https://learn.microsoft.com/en-us/sql/connect/jdbc/download-microsoft-jdbc-driver-for-sql-server) và add vào Build Path.

---

## 🚀 Hướng dẫn chạy

1. **Tạo database** — chạy script SQL ở mục trên trong SQL Server Management Studio (SSMS).
2. **Cấu hình kết nối** — cập nhật `DBConnection.java` với thông tin server.
3. **Thêm JDBC driver** — add JAR vào classpath của project.
4. **Chạy ứng dụng** — chạy file `LoginFrame.java` (hoặc class `Main.java` nếu có).
5. **Đăng nhập mặc định** — `admin` / `admin123`.

---

## 🛠️ Công nghệ sử dụng

| Thành phần | Chi tiết |
|-----------|---------|
| Ngôn ngữ | Java 11+ |
| UI Framework | Java Swing (javax.swing) |
| Database | Microsoft SQL Server 2019+ |
| JDBC Driver | mssql-jdbc 12.x |
| IDE gợi ý | IntelliJ IDEA / Eclipse |

---

## 📁 Lưu trữ dữ liệu

Dữ liệu được lưu trực tiếp vào **SQL Server** thông qua JDBC. Không dùng file `.dat` / `.txt`.

> Nếu thầy yêu cầu lưu file thay vì DB, có thể thay thế tầng `dao/` bằng cách serialize object vào file `.dat` (ObjectOutputStream) hoặc dùng delimiter `|` với file `.txt`:
> - `movies.dat` / `movies.txt`
> - `showtimes.dat`
> - `tickets.dat`
> - `customers.dat`
> - `users.dat`

---

## 👥 Phân quyền

| Chức năng | Staff | Admin |
|----------|:-----:|:-----:|
| Quản lý phim | ✅ | ✅ |
| Lịch chiếu | ✅ | ✅ |
| Bán vé | ✅ | ✅ |
| Quản lý KH | ✅ | ✅ |
| Quản lý phòng | ✅ | ✅ |
| Xem vé đã đặt | ✅ | ✅ |
| Báo cáo | ✅ | ✅ |
| Quản lý tài khoản | ❌ | ✅ |

---

## 📌 Ghi chú đồ án

- Toàn bộ UI dùng **Java Swing thuần** (không dùng JavaFX hay thư viện ngoài).
- Sơ đồ ghế được render bằng lưới `JButton` trong `GridLayout`.
- In vé hiển thị qua `JOptionPane` hoặc in ra `System.out` (console).
- Mật khẩu nên được hash (có thể dùng MD5 hoặc SHA-256 đơn giản cho đồ án).
