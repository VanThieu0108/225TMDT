package org.com.daugia.auctionbackend.quantri.bangdieukhien.kho;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.DiemBieuDoDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.HoatDongGanDayDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.MucCanhBaoDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.OHeatmapDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.TaiChinhDashboardDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.TrangThaiDauGiaDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class KhoBangDieuKhienQuanTri {

    private final JdbcTemplate jdbcTemplate;

    public Map<String, Object> layTongQuan() {
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM NguoiDung WHERE DaXoa = 0) AS TongNguoiDung,
                    (SELECT COUNT(*) FROM NguoiDung WHERE DaXoa = 0 AND TrangThai = N'HoatDong') AS NguoiDungHoatDong,
                    (SELECT COUNT(DISTINCT pq.MaNguoiDung) FROM PhanQuyenNguoiDung pq JOIN VaiTro vt ON pq.MaVaiTro = vt.MaVaiTro WHERE vt.TenVaiTro = N'NguoiBan') AS NguoiBan,
                    (SELECT COUNT(DISTINCT pq.MaNguoiDung) FROM PhanQuyenNguoiDung pq JOIN VaiTro vt ON pq.MaVaiTro = vt.MaVaiTro WHERE vt.TenVaiTro = N'NguoiMua') AS NguoiMua,
                    (SELECT COUNT(*) FROM NguoiDung WHERE DaXoa = 0 AND CAST(NgayTao AS date) = CAST(SYSDATETIME() AS date)) AS ThanhVienMoiHomNay,
                    (SELECT COUNT(*) FROM PhienDauGia WHERE TrangThai = N'SapDienRa') AS PhienUpcoming,
                    (SELECT COUNT(*) FROM PhienDauGia WHERE TrangThai = N'DangDienRa') AS PhienActive,
                    (SELECT COUNT(*) FROM PhienDauGia WHERE TrangThai = N'DaKetThuc') AS PhienEnded,
                    (SELECT COUNT(*) FROM SanPham WHERE TrangThai = N'ChoDuyet' AND DaXoa = 0) AS SanPhamChoDuyet,
                    (SELECT COUNT(*) FROM DonHang) AS TongDonHang,
                    (SELECT ISNULL(SUM(TongTien), 0) FROM DonHang WHERE TrangThai IN (N'DaThanhToan', N'ChoGiaoHang', N'DangGiaoHang', N'DaGiaoHang', N'HoanTat')) AS Gmv,
                    (SELECT ISNULL(SUM(SoTien) * 0.02, 0) FROM ThanhToan WHERE TrangThai = N'ThanhCong') AS DoanhThuNenTang,
                    (SELECT COUNT(*) FROM LichSuTraGia WHERE CAST(ThoiGianTraGia AS date) = CAST(SYSDATETIME() AS date)) AS BidHomNay,
                    (SELECT COUNT(*) FROM LichSuTraGia WHERE YEAR(ThoiGianTraGia) = YEAR(SYSDATETIME()) AND MONTH(ThoiGianTraGia) = MONTH(SYSDATETIME())) AS BidThangNay,
                    (SELECT COUNT(*) FROM TranhChap WHERE TrangThai IN (N'ChoXuLy', N'DangXuLy')) AS TranhChapChoXuLy,
                    (SELECT CASE WHEN COUNT(*) = 0 THEN 0 ELSE CAST(SUM(CASE WHEN TrangThai IN (N'CoNguoiThang', N'DaTaoDonHang') THEN 1 ELSE 0 END) AS decimal(18,2)) * 100 / COUNT(*) END FROM KetQuaDauGia) AS TyLeThanhCong,
                    (SELECT COUNT(*) FROM NguoiDung WHERE TrangThai IN (N'BiKhoa', N'BiCam') AND DaXoa = 0) AS UserBiKhoa
                """;
        return jdbcTemplate.queryForMap(sql);
    }

    public List<DiemBieuDoDto> layDoanhThu(LocalDateTime tuNgay, boolean theoThang) {
        String cotNhan = theoThang
                ? "FORMAT(ThoiGianThanhToan, 'yyyy-MM')"
                : "CONVERT(varchar(10), CAST(ThoiGianThanhToan AS date), 120)";
        String sql = """
                SELECT %s AS Nhan,
                       ISNULL(SUM(SoTien) * 0.02, 0) AS GiaTri,
                       ISNULL(SUM(SoTien), 0) AS Phu
                FROM ThanhToan
                WHERE TrangThai = N'ThanhCong' AND ThoiGianThanhToan >= ?
                GROUP BY %s
                ORDER BY Nhan
                """.formatted(cotNhan, cotNhan);
        return jdbcTemplate.query(sql, (rs, rowNum) -> new DiemBieuDoDto(
                rs.getString("Nhan"),
                rs.getBigDecimal("GiaTri"),
                rs.getBigDecimal("Phu")
        ), Timestamp.valueOf(tuNgay));
    }

    public TaiChinhDashboardDto layTaiChinh() {
        String sql = """
                SELECT
                    (SELECT ISNULL(SUM(ISNULL(SoDuKhaDung, 0) + ISNULL(SoDuDatCoc, 0) + ISNULL(SoDuDongBang, 0)), 0)
                     FROM TaiKhoanNguoiDung) AS TongSoDuHeThong,
                    (SELECT ISNULL(SUM(SoTien), 0)
                     FROM Escrow
                     WHERE TrangThai IN (N'DangGiu', N'TranhChap', N'ChoGiaiNgan')) AS TongEscrowDangGiu,
                    (SELECT ISNULL(SUM(SoTien) * 0.02, 0)
                     FROM ThanhToan
                     WHERE TrangThai = N'ThanhCong') AS DoanhThuPhiSan,
                    (SELECT ISNULL(SUM(SoTien), 0)
                     FROM ThanhToan
                     WHERE TrangThai = N'ThanhCong') AS TongGiaTriThanhToan,
                    (SELECT COUNT(*)
                     FROM ThanhToan
                     WHERE TrangThai = N'ThanhCong') AS SoThanhToanThanhCong
                """;
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new TaiChinhDashboardDto(
                macDinhKhong(rs.getBigDecimal("TongSoDuHeThong")),
                macDinhKhong(rs.getBigDecimal("TongEscrowDangGiu")),
                macDinhKhong(rs.getBigDecimal("DoanhThuPhiSan")),
                macDinhKhong(rs.getBigDecimal("TongGiaTriThanhToan")),
                rs.getLong("SoThanhToanThanhCong")
        ));
    }

    public List<DiemBieuDoDto> layBidTheoThoiGian(LocalDateTime tuNgay) {
        String sql = """
                SELECT CONVERT(varchar(10), CAST(ThoiGianTraGia AS date), 120) AS Nhan,
                       COUNT(*) AS GiaTri,
                       COUNT(DISTINCT MaNguoiDung) AS Phu
                FROM LichSuTraGia
                WHERE ThoiGianTraGia >= ?
                GROUP BY CAST(ThoiGianTraGia AS date)
                ORDER BY Nhan
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new DiemBieuDoDto(
                rs.getString("Nhan"),
                BigDecimal.valueOf(rs.getLong("GiaTri")),
                BigDecimal.valueOf(rs.getLong("Phu"))
        ), Timestamp.valueOf(tuNgay));
    }

    public List<DiemBieuDoDto> layTopSanPham(LocalDateTime tuNgay) {
        String sql = """
                SELECT TOP (8) sp.TenSanPham AS Nhan,
                       COUNT(lstg.MaLichSuTraGia) AS GiaTri,
                       ISNULL(MAX(lstg.GiaTra), 0) AS Phu
                FROM PhienDauGia pdg
                JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                LEFT JOIN LichSuTraGia lstg ON pdg.MaPhienDauGia = lstg.MaPhienDauGia AND lstg.ThoiGianTraGia >= ?
                GROUP BY sp.TenSanPham
                ORDER BY COUNT(lstg.MaLichSuTraGia) DESC, MAX(lstg.GiaTra) DESC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new DiemBieuDoDto(
                rs.getString("Nhan"),
                BigDecimal.valueOf(rs.getLong("GiaTri")),
                rs.getBigDecimal("Phu")
        ), Timestamp.valueOf(tuNgay));
    }

    public List<TrangThaiDauGiaDto> layTrangThaiDauGia() {
        String sql = """
                SELECT TrangThai, COUNT(*) AS SoLuong
                FROM PhienDauGia
                GROUP BY TrangThai
                ORDER BY SoLuong DESC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new TrangThaiDauGiaDto(
                rs.getString("TrangThai"),
                rs.getLong("SoLuong"),
                mauTrangThai(rs.getString("TrangThai"))
        ));
    }

    public List<DiemBieuDoDto> layTangTruongNguoiDung(LocalDateTime tuNgay) {
        String sql = """
                SELECT CONVERT(varchar(10), CAST(NgayTao AS date), 120) AS Nhan,
                       COUNT(*) AS GiaTri,
                       SUM(CASE WHEN TrangThai = N'HoatDong' THEN 1 ELSE 0 END) AS Phu
                FROM NguoiDung
                WHERE DaXoa = 0 AND NgayTao >= ?
                GROUP BY CAST(NgayTao AS date)
                ORDER BY Nhan
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new DiemBieuDoDto(
                rs.getString("Nhan"),
                BigDecimal.valueOf(rs.getLong("GiaTri")),
                BigDecimal.valueOf(rs.getLong("Phu"))
        ), Timestamp.valueOf(tuNgay));
    }

    public List<OHeatmapDto> layHeatmap(LocalDateTime tuNgay) {
        String sql = """
                SELECT CONVERT(varchar(10), CAST(ThoiGian AS date), 120) AS Ngay,
                       DATEPART(hour, ThoiGian) AS Gio,
                       COUNT(*) AS GiaTri
                FROM (
                    SELECT ThoiGianTraGia AS ThoiGian FROM LichSuTraGia WHERE ThoiGianTraGia >= ?
                    UNION ALL
                    SELECT NgayTao AS ThoiGian FROM NguoiDung WHERE NgayTao >= ?
                    UNION ALL
                    SELECT NgayTao AS ThoiGian FROM SanPham WHERE NgayTao >= ?
                    UNION ALL
                    SELECT NgayDatHang AS ThoiGian FROM DonHang WHERE NgayDatHang >= ?
                ) x
                GROUP BY CAST(ThoiGian AS date), DATEPART(hour, ThoiGian)
                ORDER BY Ngay, Gio
                """;
        Timestamp moc = Timestamp.valueOf(tuNgay);
        return jdbcTemplate.query(sql, (rs, rowNum) -> new OHeatmapDto(
                rs.getString("Ngay"),
                rs.getInt("Gio"),
                rs.getLong("GiaTri")
        ), moc, moc, moc, moc);
    }

    public List<MucCanhBaoDto> laySanPhamChoDuyet() {
        String sql = """
                SELECT TOP (8) MaSanPham AS Id, TenSanPham AS TieuDe,
                       CONCAT(N'Người bán: ', TenNguoiBan, N' - ', TenDanhMuc) AS MoTa,
                       N'SanPham' AS Loai, N'TrungBinh' AS MucDo, TrangThaiSanPham AS TrangThai,
                       GiaKhoiDiem AS GiaTri, NgayTao AS ThoiGian,
                       N'/quantri/sanpham-daugia' AS LienKetXuLy
                FROM VwAdminSanPhamChoDuyet
                ORDER BY NgayTao DESC
                """;
        return jdbcTemplate.query(sql, this::mapMucCanhBao);
    }

    public List<MucCanhBaoDto> layTranhChap() {
        String sql = """
                SELECT TOP (8) tc.MaTranhChap AS Id,
                       CONCAT(N'Tranh chấp #', tc.MaTranhChap) AS TieuDe,
                       CONCAT(N'Đơn hàng #', tc.MaDonHang, N' - ', nk.HoTen) AS MoTa,
                       N'TranhChap' AS Loai, N'Cao' AS MucDo, tc.TrangThai,
                       CAST(NULL AS decimal(18,2)) AS GiaTri, tc.NgayTao AS ThoiGian,
                       N'/quantri/tranhchap' AS LienKetXuLy
                FROM TranhChap tc
                JOIN NguoiDung nk ON tc.MaNguoiKhieuNai = nk.MaNguoiDung
                WHERE tc.TrangThai IN (N'ChoXuLy', N'DangXuLy')
                ORDER BY tc.NgayTao DESC
                """;
        return jdbcTemplate.query(sql, this::mapMucCanhBao);
    }

    public List<MucCanhBaoDto> layPhienSapKetThuc() {
        String sql = """
                SELECT TOP (8) MaPhienDauGia AS Id, TenSanPham AS TieuDe,
                       CONCAT(N'Còn đến ', CONVERT(varchar(16), ThoiGianKetThuc, 120), N' - ', SoLuotTraGia, N' lượt bid') AS MoTa,
                       N'PhienDauGia' AS Loai, N'TrungBinh' AS MucDo, TrangThai,
                       GiaHienTai AS GiaTri, ThoiGianKetThuc AS ThoiGian,
                       N'/quantri/sanpham-daugia' AS LienKetXuLy
                FROM VwAdminPhienDauGia
                WHERE TrangThai = N'DangDienRa' AND ThoiGianKetThuc BETWEEN SYSDATETIME() AND DATEADD(hour, 24, SYSDATETIME())
                ORDER BY ThoiGianKetThuc ASC
                """;
        return jdbcTemplate.query(sql, this::mapMucCanhBao);
    }

    public List<MucCanhBaoDto> layBidBatThuong() {
        String sql = """
                SELECT TOP (8) *
                FROM (
                    SELECT cb.MaCanhBao AS Id,
                           cb.LoaiCanhBao AS TieuDe,
                           CONCAT(cb.NoiDung, COALESCE(CONCAT(N' - Người dùng: ', nd.HoTen), N'')) AS MoTa,
                           N'BidBatThuong' AS Loai, cb.MucDo, cb.TrangThai,
                           CAST(NULL AS decimal(18,2)) AS GiaTri, cb.NgayTao AS ThoiGian,
                           N'/quantri/audit-log' AS LienKetXuLy,
                           CASE cb.MucDo WHEN N'Cao' THEN 1 WHEN N'TrungBinh' THEN 2 ELSE 3 END AS ThuTu
                    FROM CanhBaoGianLan cb
                    LEFT JOIN NguoiDung nd ON cb.MaNguoiDung = nd.MaNguoiDung
                    WHERE cb.TrangThai IN (N'ChoXuLy', N'DangXuLy')
                    UNION ALL
                    SELECT -lstg.MaLichSuTraGia AS Id,
                           N'Trả giá quá nhanh' AS TieuDe,
                           CONCAT(nd.HoTen, N' trả giá liên tiếp trong ', DATEDIFF(second, truoc.ThoiGianTruoc, lstg.ThoiGianTraGia), N' giây') AS MoTa,
                           N'BidBatThuong' AS Loai, N'TrungBinh' AS MucDo, N'CanKiemTra' AS TrangThai,
                           lstg.GiaTra AS GiaTri, lstg.ThoiGianTraGia AS ThoiGian,
                           N'/quantri/audit-log' AS LienKetXuLy,
                           2 AS ThuTu
                    FROM LichSuTraGia lstg
                    JOIN NguoiDung nd ON lstg.MaNguoiDung = nd.MaNguoiDung
                    CROSS APPLY (
                        SELECT TOP (1) l2.ThoiGianTraGia AS ThoiGianTruoc
                        FROM LichSuTraGia l2
                        WHERE l2.MaNguoiDung = lstg.MaNguoiDung
                          AND l2.MaPhienDauGia = lstg.MaPhienDauGia
                          AND l2.ThoiGianTraGia < lstg.ThoiGianTraGia
                        ORDER BY l2.ThoiGianTraGia DESC
                    ) truoc
                    WHERE lstg.ThoiGianTraGia >= DATEADD(day, -7, SYSDATETIME())
                      AND DATEDIFF(second, truoc.ThoiGianTruoc, lstg.ThoiGianTraGia) BETWEEN 0 AND 10
                ) cbx
                ORDER BY ThuTu, ThoiGian DESC
                """;
        return jdbcTemplate.query(sql, this::mapMucCanhBao);
    }

    public List<MucCanhBaoDto> layNguoiDungViPham() {
        String sql = """
                SELECT TOP (8) nd.MaNguoiDung AS Id, nd.HoTen AS TieuDe,
                       CONCAT(nd.Email, N' - Điểm uy tín ', nd.DiemUyTin) AS MoTa,
                       N'NguoiDung' AS Loai, N'Cao' AS MucDo, nd.TrangThai,
                       nd.DiemUyTin AS GiaTri, nd.NgayCapNhat AS ThoiGian,
                       N'/quantri/nguoidung' AS LienKetXuLy
                FROM NguoiDung nd
                WHERE nd.DaXoa = 0 AND (nd.TrangThai IN (N'BiKhoa', N'BiCam') OR nd.DiemUyTin < 2)
                ORDER BY nd.NgayCapNhat DESC, nd.DiemUyTin ASC
                """;
        return jdbcTemplate.query(sql, this::mapMucCanhBao);
    }

    public List<MucCanhBaoDto> layDonHangLoi() {
        String sql = """
                SELECT TOP (8) MaDonHang AS Id,
                       CONCAT(N'Đơn hàng #', MaDonHang) AS TieuDe,
                       CONCAT(N'Thanh toán: ', ISNULL(TrangThaiThanhToan, N'Chưa có'), N' - Vận chuyển: ', ISNULL(TrangThaiVanChuyen, N'Chưa có')) AS MoTa,
                       N'DonHang' AS Loai, N'Cao' AS MucDo, TrangThaiDonHang AS TrangThai,
                       TongTien AS GiaTri, NgayDatHang AS ThoiGian,
                       N'/quantri/donhang' AS LienKetXuLy
                FROM VwAdminDonHang
                WHERE TrangThaiDonHang IN (N'DaHuy', N'TranhChap', N'HoanTien')
                   OR TrangThaiThanhToan = N'ThatBai'
                   OR TrangThaiVanChuyen IN (N'ThatBai', N'HoanHang')
                ORDER BY NgayDatHang DESC
                """;
        return jdbcTemplate.query(sql, this::mapMucCanhBao);
    }

    public List<HoatDongGanDayDto> layHoatDongGanDay() {
        String sql = """
                SELECT TOP (20) *
                FROM (
                    SELECT nd.MaNguoiDung AS Id, N'NguoiDung' AS Loai, N'Người dùng mới' AS TieuDe,
                           nd.Email AS MoTa, nd.HoTen AS NguoiThucHien, nd.AnhDaiDien, nd.NgayTao AS ThoiGian, N'user-plus' AS BieuTuong
                    FROM NguoiDung nd
                    UNION ALL
                    SELECT lstg.MaLichSuTraGia, N'Bid', N'Bid mới',
                           CONCAT(sp.TenSanPham, N' - ', FORMAT(lstg.GiaTra, 'N0')),
                           nd.HoTen, nd.AnhDaiDien, lstg.ThoiGianTraGia, N'gavel'
                    FROM LichSuTraGia lstg
                    JOIN NguoiDung nd ON lstg.MaNguoiDung = nd.MaNguoiDung
                    JOIN PhienDauGia pdg ON lstg.MaPhienDauGia = pdg.MaPhienDauGia
                    JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                    UNION ALL
                    SELECT sp.MaSanPham, N'SanPham', N'Cập nhật sản phẩm',
                           CONCAT(sp.TenSanPham, N' - ', sp.TrangThai),
                           nd.HoTen, nd.AnhDaiDien, ISNULL(sp.NgayCapNhat, sp.NgayTao), N'package-check'
                    FROM SanPham sp
                    JOIN NguoiDung nd ON sp.MaNguoiBan = nd.MaNguoiDung
                    UNION ALL
                    SELECT tc.MaTranhChap, N'TranhChap', N'Cập nhật tranh chấp',
                           CONCAT(N'Đơn hàng #', tc.MaDonHang, N' - ', tc.TrangThai),
                           nd.HoTen, nd.AnhDaiDien, ISNULL(tc.NgayXuLy, tc.NgayTao), N'alert-triangle'
                    FROM TranhChap tc
                    JOIN NguoiDung nd ON tc.MaNguoiKhieuNai = nd.MaNguoiDung
                    UNION ALL
                    SELECT dh.MaDonHang, N'DonHang', N'Cập nhật đơn hàng',
                           CONCAT(N'Tổng tiền ', FORMAT(dh.TongTien, 'N0'), N' - ', dh.TrangThai),
                           nm.HoTen, nm.AnhDaiDien, ISNULL(dh.NgayCapNhat, dh.NgayDatHang), N'receipt'
                    FROM DonHang dh
                    JOIN NguoiDung nm ON dh.MaNguoiMua = nm.MaNguoiDung
                ) hd
                ORDER BY ThoiGian DESC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new HoatDongGanDayDto(
                rs.getInt("Id"),
                rs.getString("Loai"),
                rs.getString("TieuDe"),
                rs.getString("MoTa"),
                rs.getString("NguoiThucHien"),
                rs.getString("AnhDaiDien"),
                rs.getTimestamp("ThoiGian") == null ? null : rs.getTimestamp("ThoiGian").toLocalDateTime(),
                rs.getString("BieuTuong")
        ));
    }

    private MucCanhBaoDto mapMucCanhBao(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        Timestamp thoiGian = rs.getTimestamp("ThoiGian");
        return new MucCanhBaoDto(
                rs.getInt("Id"),
                rs.getString("TieuDe"),
                rs.getString("MoTa"),
                rs.getString("Loai"),
                rs.getString("MucDo"),
                rs.getString("TrangThai"),
                rs.getBigDecimal("GiaTri"),
                thoiGian == null ? null : thoiGian.toLocalDateTime(),
                rs.getString("LienKetXuLy")
        );
    }

    private String mauTrangThai(String trangThai) {
        return switch (trangThai) {
            case "DangDienRa" -> "#2F80ED";
            case "SapDienRa" -> "#8DD7FF";
            case "DaKetThuc" -> "#7C8EA6";
            case "DaHuy", "ThatBai" -> "#FF6B6B";
            default -> "#DCE6F2";
        };
    }

    private BigDecimal macDinhKhong(BigDecimal giaTri) {
        return giaTri == null ? BigDecimal.ZERO : giaTri;
    }
}
