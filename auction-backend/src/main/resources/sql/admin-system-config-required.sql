IF OBJECT_ID(N'dbo.NoiDungTinh', N'U') IS NULL
BEGIN
    CREATE TABLE NoiDungTinh (
        MaNoiDung INT IDENTITY(1,1) PRIMARY KEY,
        KhoaNoiDung NVARCHAR(100) NOT NULL UNIQUE,
        TieuDe NVARCHAR(255) NOT NULL,
        LoaiNoiDung NVARCHAR(100) NOT NULL,
        NoiDung NVARCHAR(MAX) NOT NULL,
        TrangThai NVARCHAR(30) NOT NULL DEFAULT N'HoatDong',
        NgayTao DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        NgayCapNhat DATETIME2 NULL,
        MaAdminCapNhat INT NULL,
        CONSTRAINT CkNoiDungTinhTrangThai
            CHECK (TrangThai IN (N'HoatDong', N'An', N'DaXoa'))
    );
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'CuaSoChongSnipingGiay')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'CuaSoChongSnipingGiay', N'60', N'Cửa sổ chống sniping tính bằng giây.');
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'ThoiGianGiaHanGiay')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'ThoiGianGiaHanGiay', N'120', N'Thời gian gia hạn phiên đấu giá tính bằng giây.');
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'SoLanGiaHanToiDa')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'SoLanGiaHanToiDa', N'5', N'Số lần gia hạn tối đa cho anti-sniping.');
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'ThoiHanThanhToanGio')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'ThoiHanThanhToanGio', N'24', N'Số giờ người thắng phải thanh toán.');
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'ThoiHanKhieuNaiNgay')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'ThoiHanKhieuNaiNgay', N'3', N'Số ngày người mua có thể khiếu nại.');
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'PhiSanPhanTram')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'PhiSanPhanTram', N'5', N'Phần trăm phí nền tảng.');
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'TyLeDatCoc')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'TyLeDatCoc', N'0.30', N'Tỷ lệ đặt cọc 30%.');
END
ELSE
BEGIN
    UPDATE CauHinhHeThong SET GiaTri = N'0.30', MoTa = N'Tỷ lệ đặt cọc 30%.', NgayCapNhat = SYSDATETIME()
    WHERE Khoa = N'TyLeDatCoc';
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'TyLeBoiThuong')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'TyLeBoiThuong', N'0.20', N'Tỷ lệ bồi thường 20%.');
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'TyLePhiQuanLy')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'TyLePhiQuanLy', N'0.10', N'Tỷ lệ phí quản lý 10%.');
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'BuocGiaMacDinh')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'BuocGiaMacDinh', N'10000', N'Bước giá mặc định khi tạo phiên đấu giá.');
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'BatThongBaoEmail')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'BatThongBaoEmail', N'false', N'Bật/tắt gửi email thông báo.');
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'BatThongBaoHeThong')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'BatThongBaoHeThong', N'true', N'Bật/tắt thông báo trong hệ thống.');
END;

IF NOT EXISTS (SELECT 1 FROM CauHinhHeThong WHERE Khoa = N'BatThongBaoPush')
BEGIN
    INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
    VALUES (N'BatThongBaoPush', N'false', N'Bật/tắt push notification.');
END;

DECLARE @NotificationConfigs TABLE (Khoa NVARCHAR(100), GiaTri NVARCHAR(MAX), MoTa NVARCHAR(500));
INSERT INTO @NotificationConfigs (Khoa, GiaTri, MoTa)
VALUES
    (N'EmailGuiHeThong', N'noreply@daugia.local', N'Email gửi thông báo hệ thống.'),
    (N'TenNguoiGuiEmail', N'HeThongDauGiaTrucTuyen', N'Tên người gửi email.'),
    (N'BatThongBaoKhiCoBidMoi', N'true', N'Thông báo khi có bid mới.'),
    (N'BatThongBaoKhiThangDauGia', N'true', N'Thông báo khi thắng đấu giá.'),
    (N'BatThongBaoKhiDonHangCapNhat', N'true', N'Thông báo khi đơn hàng cập nhật.'),
    (N'BatThongBaoKhiTranhChapCapNhat', N'true', N'Thông báo khi tranh chấp cập nhật.'),
    (N'GuiNguoiMuaTraGiaThanhCong', N'true', N'Gửi cho người mua khi trả giá thành công.'),
    (N'GuiNguoiMuaBiVuotGia', N'true', N'Gửi cho người mua khi bị vượt giá.'),
    (N'GuiNguoiMuaThangDauGia', N'true', N'Gửi cho người mua khi thắng đấu giá.'),
    (N'GuiNguoiMuaDonHangCapNhat', N'true', N'Gửi cho người mua khi đơn hàng cập nhật.'),
    (N'GuiNguoiMuaTranhChapXuLy', N'true', N'Gửi cho người mua khi tranh chấp được xử lý.'),
    (N'GuiNguoiBanSanPhamDuyetTuChoi', N'true', N'Gửi cho người bán khi sản phẩm được duyệt hoặc từ chối.'),
    (N'GuiNguoiBanCoBid', N'true', N'Gửi cho người bán khi có người bid.'),
    (N'GuiNguoiBanDonHangMoi', N'true', N'Gửi cho người bán khi có đơn hàng mới.'),
    (N'GuiNguoiBanCoTranhChap', N'true', N'Gửi cho người bán khi có tranh chấp.'),
    (N'MauEmailDuyetSanPham', N'Sản phẩm của bạn đã được duyệt.', N'Mẫu email duyệt sản phẩm.'),
    (N'MauEmailTuChoiSanPham', N'Sản phẩm của bạn đã bị từ chối. Lý do: {{lyDo}}', N'Mẫu email từ chối sản phẩm.'),
    (N'MauEmailThangDauGia', N'Chúc mừng bạn đã thắng phiên đấu giá {{tenSanPham}}.', N'Mẫu email thắng đấu giá.'),
    (N'MauEmailDonHang', N'Đơn hàng {{maDonHang}} đã được cập nhật.', N'Mẫu email đơn hàng.'),
    (N'MauEmailTranhChap', N'Tranh chấp {{maTranhChap}} đã được cập nhật.', N'Mẫu email tranh chấp.');

INSERT INTO CauHinhHeThong (Khoa, GiaTri, MoTa)
SELECT n.Khoa, n.GiaTri, n.MoTa
FROM @NotificationConfigs n
WHERE NOT EXISTS (SELECT 1 FROM CauHinhHeThong c WHERE c.Khoa = n.Khoa);

DECLARE @StaticContents TABLE (KhoaNoiDung NVARCHAR(100), TieuDe NVARCHAR(255), LoaiNoiDung NVARCHAR(100), NoiDung NVARCHAR(MAX));
INSERT INTO @StaticContents (KhoaNoiDung, TieuDe, LoaiNoiDung, NoiDung)
VALUES
    (N'ChinhSachDauGia', N'Chính sách đấu giá', N'Chính sách', N'Nội dung chính sách đấu giá.'),
    (N'QuyDinhDatCoc', N'Quy định đặt cọc', N'Quy định', N'Nội dung quy định đặt cọc.'),
    (N'QuyDinhXuLyTranhChap', N'Quy định xử lý tranh chấp', N'Quy định', N'Nội dung quy định xử lý tranh chấp.'),
    (N'ChinhSachHoanTien', N'Chính sách hoàn tiền', N'Chính sách', N'Nội dung chính sách hoàn tiền.'),
    (N'DieuKhoanSuDung', N'Điều khoản sử dụng', N'Điều khoản', N'Nội dung điều khoản sử dụng.'),
    (N'ChinhSachBaoMat', N'Chính sách bảo mật', N'Chính sách', N'Nội dung chính sách bảo mật.'),
    (N'HuongDanNguoiBan', N'Hướng dẫn người bán', N'Hướng dẫn', N'Nội dung hướng dẫn người bán.'),
    (N'HuongDanNguoiMua', N'Hướng dẫn người mua', N'Hướng dẫn', N'Nội dung hướng dẫn người mua.');

INSERT INTO NoiDungTinh (KhoaNoiDung, TieuDe, LoaiNoiDung, NoiDung)
SELECT s.KhoaNoiDung, s.TieuDe, s.LoaiNoiDung, s.NoiDung
FROM @StaticContents s
WHERE NOT EXISTS (SELECT 1 FROM NoiDungTinh n WHERE n.KhoaNoiDung = s.KhoaNoiDung);
