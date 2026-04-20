-- ============================================================
--  TicketMovieSwing — SQL Server Init Script
--  Chạy toàn bộ file này trong SSMS (hoặc sqlcmd)
--  để tạo mới hoàn toàn database.
-- ============================================================

-- ------------------------------------------------------------
-- 0. Tạo database (bỏ qua nếu đã có)
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'TicketMovieDB')
BEGIN
    CREATE DATABASE TicketMovieDB;
END
GO

USE TicketMovieDB;
GO

-- ------------------------------------------------------------
-- 1. Xóa bảng cũ (thứ tự ngược FK để tránh lỗi)
-- ------------------------------------------------------------
IF OBJECT_ID('dbo.Ticket',   'U') IS NOT NULL DROP TABLE dbo.Ticket;
IF OBJECT_ID('dbo.ShowTime', 'U') IS NOT NULL DROP TABLE dbo.ShowTime;
IF OBJECT_ID('dbo.Movie',    'U') IS NOT NULL DROP TABLE dbo.Movie;
IF OBJECT_ID('dbo.Room',     'U') IS NOT NULL DROP TABLE dbo.Room;
IF OBJECT_ID('dbo.Customer', 'U') IS NOT NULL DROP TABLE dbo.Customer;
IF OBJECT_ID('dbo.[User]',   'U') IS NOT NULL DROP TABLE dbo.[User];
GO

-- ------------------------------------------------------------
-- 2. Tạo bảng
-- ------------------------------------------------------------

-- Movie
CREATE TABLE dbo.Movie (
    movieId   INT           IDENTITY(1,1) PRIMARY KEY,
    title     NVARCHAR(255) NOT NULL,
    genre     NVARCHAR(100),
    duration  INT           CHECK (duration > 0),          -- phút
    status    VARCHAR(10)   NOT NULL DEFAULT 'showing'
                            CHECK (status IN ('showing', 'ended'))
);
GO

-- Room
CREATE TABLE dbo.Room (
    roomId      INT           IDENTITY(1,1) PRIMARY KEY,
    roomName    NVARCHAR(100) NOT NULL UNIQUE,
    totalSeats  INT           NOT NULL CHECK (totalSeats > 0),
    seatLayout  VARCHAR(20)   NOT NULL                      -- VD: '8x10'
);
GO

-- ShowTime
CREATE TABLE dbo.ShowTime (
    showId    INT  IDENTITY(1,1) PRIMARY KEY,
    movieId   INT  NOT NULL REFERENCES dbo.Movie(movieId)    ON DELETE CASCADE,
    roomId    INT  NOT NULL REFERENCES dbo.Room(roomId)      ON DELETE CASCADE,
    showDate  DATE NOT NULL,
    showTime  TIME NOT NULL,
    CONSTRAINT UQ_Show UNIQUE (roomId, showDate, showTime)   -- 1 phòng không chiếu 2 suất cùng lúc
);
GO

-- Customer
CREATE TABLE dbo.Customer (
    customerId  INT           IDENTITY(1,1) PRIMARY KEY,
    fullName    NVARCHAR(255) NOT NULL,
    phone       VARCHAR(15)   UNIQUE,
    email       VARCHAR(255)
);
GO

-- Ticket
CREATE TABLE dbo.Ticket (
    ticketId    INT            IDENTITY(1,1) PRIMARY KEY,
    showId      INT            NOT NULL REFERENCES dbo.ShowTime(showId),
    customerId  INT            NOT NULL REFERENCES dbo.Customer(customerId),
    seatNumber  VARCHAR(10)    NOT NULL,
    price       DECIMAL(10,2)  NOT NULL CHECK (price >= 0),
    status      VARCHAR(10)    NOT NULL DEFAULT 'booked'
                               CHECK (status IN ('booked', 'cancelled')),
    bookedAt    DATETIME       NOT NULL DEFAULT GETDATE(),
    CONSTRAINT UQ_Seat UNIQUE (showId, seatNumber)           -- 1 ghế/suất chỉ 1 vé active
);
GO

-- User (staff / admin)
CREATE TABLE dbo.[User] (
    userId    INT          IDENTITY(1,1) PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,                         -- lưu plain text hoặc SHA-256
    role      VARCHAR(10)  NOT NULL DEFAULT 'staff'
                           CHECK (role IN ('admin', 'staff'))
);
GO

-- ------------------------------------------------------------
-- 3. Indexes hay dùng
-- ------------------------------------------------------------
CREATE INDEX IX_ShowTime_MovieId  ON dbo.ShowTime (movieId);
CREATE INDEX IX_ShowTime_ShowDate ON dbo.ShowTime (showDate);
CREATE INDEX IX_Ticket_ShowId     ON dbo.Ticket   (showId);
CREATE INDEX IX_Ticket_CustomerId ON dbo.Ticket   (customerId);
GO

-- ------------------------------------------------------------
-- 4. Seed data — dữ liệu mẫu để test
-- ------------------------------------------------------------

-- Users
INSERT INTO dbo.[User] (username, password, role) VALUES
('admin', 'admin123', 'admin'),
('staff1', 'staff123', 'staff'),
('staff2', 'staff123', 'staff');
GO

-- Rooms
INSERT INTO dbo.Room (roomName, totalSeats, seatLayout) VALUES
(N'Phòng 1', 80, '8x10'),
(N'Phòng 2', 60, '6x10'),
(N'Phòng VIP', 40, '4x10');
GO

-- Movies
INSERT INTO dbo.Movie (title, genre, duration, status) VALUES
(N'Avengers: Endgame',      N'Hành động',      181, 'showing'),
(N'The Dark Knight',        N'Hành động',      152, 'showing'),
(N'Inception',              N'Khoa học viễn tưởng', 148, 'showing'),
(N'Interstellar',           N'Khoa học viễn tưởng', 169, 'showing'),
(N'Parasite',               N'Tâm lý xã hội',  132, 'showing'),
(N'Spider-Man: No Way Home',N'Hành động',      148, 'showing'),
(N'Titanic',                N'Lãng mạn',       195, 'ended');
GO

-- ShowTimes (dùng GETDATE() + offset để luôn có suất trong tương lai)
INSERT INTO dbo.ShowTime (movieId, roomId, showDate, showTime) VALUES
(1, 1, CAST(DATEADD(DAY,  1, GETDATE()) AS DATE), '09:00'),
(1, 1, CAST(DATEADD(DAY,  1, GETDATE()) AS DATE), '13:00'),
(1, 2, CAST(DATEADD(DAY,  1, GETDATE()) AS DATE), '19:30'),
(2, 1, CAST(DATEADD(DAY,  2, GETDATE()) AS DATE), '10:00'),
(2, 3, CAST(DATEADD(DAY,  2, GETDATE()) AS DATE), '15:00'),
(3, 2, CAST(DATEADD(DAY,  1, GETDATE()) AS DATE), '20:00'),
(4, 1, CAST(DATEADD(DAY,  3, GETDATE()) AS DATE), '18:00'),
(5, 3, CAST(DATEADD(DAY,  2, GETDATE()) AS DATE), '21:00'),
(6, 2, CAST(DATEADD(DAY,  1, GETDATE()) AS DATE), '11:00');
GO

-- Customers (mẫu)
INSERT INTO dbo.Customer (fullName, phone, email) VALUES
(N'Nguyễn Văn An',   '0901234567', 'an.nguyen@email.com'),
(N'Trần Thị Bình',   '0912345678', 'binh.tran@email.com'),
(N'Lê Hoàng Cường',  '0923456789', NULL),
(N'Phạm Thị Dung',   '0934567890', 'dung.pham@email.com');
GO

-- Tickets (mẫu — một số ghế đã đặt để test sơ đồ)
INSERT INTO dbo.Ticket (showId, customerId, seatNumber, price, status) VALUES
(1, 1, 'A1', 85000, 'booked'),
(1, 1, 'A2', 85000, 'booked'),
(1, 2, 'B5', 85000, 'booked'),
(1, 3, 'C3', 85000, 'cancelled'),
(2, 4, 'A1', 85000, 'booked'),
(3, 1, 'A1', 120000, 'booked');  -- Phòng VIP giá khác
GO

-- ------------------------------------------------------------
-- 5. Kiểm tra nhanh
-- ------------------------------------------------------------
SELECT 'Movie'    AS [Table], COUNT(*) AS [Rows] FROM dbo.Movie
UNION ALL
SELECT 'Room',     COUNT(*) FROM dbo.Room
UNION ALL
SELECT 'ShowTime', COUNT(*) FROM dbo.ShowTime
UNION ALL
SELECT 'Customer', COUNT(*) FROM dbo.Customer
UNION ALL
SELECT 'Ticket',   COUNT(*) FROM dbo.Ticket
UNION ALL
SELECT 'User',     COUNT(*) FROM dbo.[User];
GO

PRINT '=== TicketMovieDB initialized successfully! ===';
GO


-- 1. Bật Mixed Mode (SQL Server + Windows Auth)
USE master;
EXEC xp_instance_regwrite
    N'HKEY_LOCAL_MACHINE',
    N'Software\Microsoft\MSSQLServer\MSSQLServer',
    N'LoginMode', REG_DWORD, 2;

-- 2. Bật sa và set password
ALTER LOGIN sa ENABLE;
ALTER LOGIN sa WITH PASSWORD = 'sapassword';
GO