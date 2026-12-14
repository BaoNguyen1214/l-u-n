-- =====================================================
-- PHẦN MỀM QUẢN LÝ SINH VIÊN - SQL Server
-- CẢNH BÁO: script này XOÁ database QLSinhVien cũ rồi tạo lại.
-- =====================================================
USE master;
GO
IF DB_ID('QLSinhVien') IS NOT NULL
BEGIN
    ALTER DATABASE QLSinhVien SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE QLSinhVien;
END
GO
CREATE DATABASE QLSinhVien;
GO
USE QLSinhVien;
GO

-- ---------- Tài khoản đăng nhập ----------
CREATE TABLE TaiKhoan (
    TenDangNhap VARCHAR(50)   PRIMARY KEY,
    MatKhau     VARCHAR(64)   NOT NULL,          -- lưu mã băm SHA-256 (chữ hoa)
    HoTen       NVARCHAR(100) NOT NULL,
    VaiTro      NVARCHAR(20)  NOT NULL DEFAULT N'Nhân viên'  -- Quản trị / Nhân viên
);

-- ---------- Khoa ----------
CREATE TABLE Khoa (
    MaKhoa  VARCHAR(10)   PRIMARY KEY,
    TenKhoa NVARCHAR(100) NOT NULL
);

-- ---------- Lớp (MaKhoa cho phép NULL để lớp nhập tự do vẫn lưu được) ----------
CREATE TABLE Lop (
    MaLop   VARCHAR(10)   PRIMARY KEY,
    TenLop  NVARCHAR(100) NOT NULL,
    MaKhoa  VARCHAR(10)   NULL,
    CONSTRAINT FK_Lop_Khoa FOREIGN KEY (MaKhoa) REFERENCES Khoa(MaKhoa)
);

-- ---------- Sinh viên ----------
CREATE TABLE SinhVien (
    MaSV     VARCHAR(10)   PRIMARY KEY,
    HoTen    NVARCHAR(100) NOT NULL,
    NgaySinh DATE,
    GioiTinh NVARCHAR(10),
    DiaChi   NVARCHAR(200),
    SoDT     VARCHAR(15),
    Email    VARCHAR(100),
    MaLop    VARCHAR(10),
    CONSTRAINT FK_SinhVien_Lop FOREIGN KEY (MaLop) REFERENCES Lop(MaLop)
);

-- ---------- Môn học ----------
CREATE TABLE MonHoc (
    MaMon    VARCHAR(10)   PRIMARY KEY,
    TenMon   NVARCHAR(100) NOT NULL,
    SoTinChi INT           NOT NULL CHECK (SoTinChi > 0)
);

-- ---------- Điểm (điểm TB = 30% quá trình + 70% thi, có thể đổi tỉ lệ) ----------
CREATE TABLE Diem (
    MaSV    VARCHAR(10),
    MaMon   VARCHAR(10),
    DiemQT  FLOAT NOT NULL CHECK (DiemQT  BETWEEN 0 AND 10),
    DiemThi FLOAT NOT NULL CHECK (DiemThi BETWEEN 0 AND 10),
    DiemTB  AS (ROUND(DiemQT * 0.3 + DiemThi * 0.7, 2)),
    PRIMARY KEY (MaSV, MaMon),
    CONSTRAINT FK_Diem_SinhVien FOREIGN KEY (MaSV)  REFERENCES SinhVien(MaSV) ON DELETE CASCADE,
    CONSTRAINT FK_Diem_MonHoc   FOREIGN KEY (MaMon) REFERENCES MonHoc(MaMon)
);

-- ---------- Học phí ----------
CREATE TABLE HocPhi (
    MaHP          INT IDENTITY(1,1) PRIMARY KEY,
    MaSV          VARCHAR(10)   NOT NULL,
    HocKy         NVARCHAR(20)  NOT NULL,            -- ví dụ: Học kỳ 1
    NamHoc        VARCHAR(9)    NOT NULL,            -- ví dụ: 2026-2027
    SoTienPhaiNop DECIMAL(18,0) NOT NULL CHECK (SoTienPhaiNop >= 0),
    SoTienDaNop   DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (SoTienDaNop >= 0),
    NgayNop       DATE          NULL,
    GhiChu        NVARCHAR(200) NULL,
    TrangThai AS (CASE WHEN SoTienDaNop >= SoTienPhaiNop THEN N'Đã nộp đủ'
                       WHEN SoTienDaNop = 0 THEN N'Chưa nộp'
                       ELSE N'Nộp thiếu' END),
    CONSTRAINT FK_HocPhi_SinhVien FOREIGN KEY (MaSV) REFERENCES SinhVien(MaSV) ON DELETE CASCADE,
    CONSTRAINT UQ_HocPhi UNIQUE (MaSV, HocKy, NamHoc)
);
GO

-- =====================================================
-- DỮ LIỆU MẪU
-- =====================================================
-- Tài khoản: admin / admin123  (mật khẩu được băm SHA-256)
INSERT INTO TaiKhoan (TenDangNhap, MatKhau, HoTen, VaiTro) VALUES
('admin', CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', 'admin123'), 2), N'Quản trị viên', N'Quản trị');

INSERT INTO Khoa (MaKhoa, TenKhoa) VALUES
('CNTT', N'Công nghệ thông tin'),
('KT',   N'Kế toán');

INSERT INTO Lop (MaLop, TenLop, MaKhoa) VALUES
('CNTT01', N'Công nghệ thông tin 01', 'CNTT'),
('KT01',   N'Kế toán 01',             'KT');

INSERT INTO SinhVien (MaSV, HoTen, NgaySinh, GioiTinh, DiaChi, SoDT, Email, MaLop) VALUES
('SV001', N'Nguyễn Văn An', '2004-03-15', N'Nam', N'Hà Nội',    '0901234567', 'an@gmail.com',    'CNTT01'),
('SV002', N'Trần Thị Bình', '2004-07-22', N'Nữ',  N'Hải Phòng', '0912345678', 'binh@gmail.com',  'CNTT01'),
('SV003', N'Lê Minh Cường', '2003-11-05', N'Nam', N'Nam Định',  '0923456789', 'cuong@gmail.com', 'KT01');

INSERT INTO MonHoc (MaMon, TenMon, SoTinChi) VALUES
('JAVA01', N'Lập trình Java',   3),
('CSDL01', N'Cơ sở dữ liệu',    3),
('KTCB01', N'Kế toán căn bản',  2);

INSERT INTO Diem (MaSV, MaMon, DiemQT, DiemThi) VALUES
('SV001', 'JAVA01', 8.0, 7.5),
('SV001', 'CSDL01', 9.0, 8.5),
('SV002', 'JAVA01', 7.0, 6.5),
('SV003', 'KTCB01', 8.5, 9.0);

INSERT INTO HocPhi (MaSV, HocKy, NamHoc, SoTienPhaiNop, SoTienDaNop, NgayNop, GhiChu) VALUES
('SV001', N'Học kỳ 1', '2026-2027', 12000000, 12000000, '2026-09-05', NULL),
('SV002', N'Học kỳ 1', '2026-2027', 12000000,  5000000, '2026-09-10', N'Nộp đợt 1'),
('SV003', N'Học kỳ 1', '2026-2027', 10500000,        0, NULL,         NULL);
GO

-- Kiểm tra
SELECT * FROM SinhVien;
SELECT * FROM HocPhi;
SELECT * FROM Diem;