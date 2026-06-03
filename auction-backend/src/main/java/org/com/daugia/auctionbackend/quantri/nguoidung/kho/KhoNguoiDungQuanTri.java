package org.com.daugia.auctionbackend.quantri.nguoidung.kho;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.MucLichSuNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.NguoiDungQuanTriDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.SoDuNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.UyTinNguoiDungQuanTriDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class KhoNguoiDungQuanTri {

    private static final BigDecimal TY_LE_DAT_COC = new BigDecimal("0.30");

    private final JdbcTemplate jdbcTemplate;

    public List<String> layVaiTro() {
        String sql = """
                SELECT TenVaiTro
                FROM VaiTro
                ORDER BY TenVaiTro
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("TenVaiTro"));
    }

    public List<String> layTrangThaiNguoiDung() {
        String sql = """
                SELECT DISTINCT TrangThai
                FROM NguoiDung
                WHERE TrangThai IS NOT NULL
                ORDER BY TrangThai
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("TrangThai"));
    }

    public List<NguoiDungQuanTriDto> timNguoiDung(
            String tuKhoa,
            String vaiTro,
            String trangThai,
            BigDecimal diemUyTinTu,
            BigDecimal soDuTu,
            int trang,
            int kichThuoc
    ) {
        yeuCauBangTonTai("TaiKhoanNguoiDung");
        List<Object> thamSo = new ArrayList<>();
        StringBuilder where = dieuKienNguoiDung(tuKhoa, vaiTro, trangThai, diemUyTinTu, thamSo);
        if (soDuTu != null) {
            where.append(" AND ISNULL(tk.SoDuKhaDung, 0) >= ? ");
            thamSo.add(soDuTu);
        }

        String sql = """
                SELECT nd.MaNguoiDung, nd.HoTen, nd.Email, nd.SoDienThoai, nd.DiemUyTin,
                       nd.NgayTao, nd.TrangThai,
                       %s AS SoDuTaiKhoan,
                       %s AS SoDuDatCoc,
                       ISNULL((
                           SELECT TOP 1 pdg.GiaKhoiDiem * 0.30
                           FROM SanPham sp
                           JOIN PhienDauGia pdg ON sp.MaSanPham = pdg.MaSanPham
                           WHERE sp.MaNguoiBan = nd.MaNguoiDung
                           ORDER BY pdg.NgayTao DESC
                       ), 0) AS DatCocYeuCauGanNhat,
                       STUFF((
                           SELECT ', ' + vt.TenVaiTro
                           FROM PhanQuyenNguoiDung pq
                           JOIN VaiTro vt ON pq.MaVaiTro = vt.MaVaiTro
                           WHERE pq.MaNguoiDung = nd.MaNguoiDung
                           FOR XML PATH(''), TYPE
                       ).value('.', 'nvarchar(max)'), 1, 2, '') AS VaiTro
                FROM NguoiDung nd
                %s
                WHERE %s
                ORDER BY nd.NgayTao DESC
                OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                """.formatted(
                "ISNULL(tk.SoDuKhaDung, 0)",
                "ISNULL(tk.SoDuDatCoc, 0)",
                "LEFT JOIN TaiKhoanNguoiDung tk ON nd.MaNguoiDung = tk.MaNguoiDung",
                where
        );
        thamSo.add(trang * kichThuoc);
        thamSo.add(kichThuoc);
        return jdbcTemplate.query(sql, this::mapNguoiDung, thamSo.toArray());
    }

    public long demNguoiDung(String tuKhoa, String vaiTro, String trangThai, BigDecimal diemUyTinTu, BigDecimal soDuTu) {
        yeuCauBangTonTai("TaiKhoanNguoiDung");
        List<Object> thamSo = new ArrayList<>();
        StringBuilder where = dieuKienNguoiDung(tuKhoa, vaiTro, trangThai, diemUyTinTu, thamSo);
        if (soDuTu != null) {
            where.append(" AND ISNULL(tk.SoDuKhaDung, 0) >= ? ");
            thamSo.add(soDuTu);
        }
        String sql = """
                SELECT COUNT(*)
                FROM NguoiDung nd
                %s
                WHERE %s
                """.formatted("LEFT JOIN TaiKhoanNguoiDung tk ON nd.MaNguoiDung = tk.MaNguoiDung", where);
        return jdbcTemplate.queryForObject(sql, Long.class, thamSo.toArray());
    }

    public NguoiDungQuanTriDto layNguoiDung(Integer id) {
        yeuCauBangTonTai("TaiKhoanNguoiDung");
        String sql = """
                SELECT nd.MaNguoiDung, nd.HoTen, nd.Email, nd.SoDienThoai, nd.DiemUyTin,
                       nd.NgayTao, nd.TrangThai,
                       %s AS SoDuTaiKhoan,
                       %s AS SoDuDatCoc,
                       ISNULL((
                           SELECT TOP 1 pdg.GiaKhoiDiem * 0.30
                           FROM SanPham sp
                           JOIN PhienDauGia pdg ON sp.MaSanPham = pdg.MaSanPham
                           WHERE sp.MaNguoiBan = nd.MaNguoiDung
                           ORDER BY pdg.NgayTao DESC
                       ), 0) AS DatCocYeuCauGanNhat,
                       STUFF((
                           SELECT ', ' + vt.TenVaiTro
                           FROM PhanQuyenNguoiDung pq
                           JOIN VaiTro vt ON pq.MaVaiTro = vt.MaVaiTro
                           WHERE pq.MaNguoiDung = nd.MaNguoiDung
                           FOR XML PATH(''), TYPE
                       ).value('.', 'nvarchar(max)'), 1, 2, '') AS VaiTro
                FROM NguoiDung nd
                %s
                WHERE nd.MaNguoiDung = ? AND nd.DaXoa = 0
                """.formatted(
                "ISNULL(tk.SoDuKhaDung, 0)",
                "ISNULL(tk.SoDuDatCoc, 0)",
                "LEFT JOIN TaiKhoanNguoiDung tk ON nd.MaNguoiDung = tk.MaNguoiDung"
        );
        return jdbcTemplate.query(sql, this::mapNguoiDung, id)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
    }

    public SoDuNguoiDungDto laySoDu(Integer id) {
        yeuCauBangTonTai("TaiKhoanNguoiDung");
        String sql = """
                SELECT nd.MaNguoiDung,
                       %s AS SoDuTaiKhoan,
                       %s AS SoDuDatCoc,
                       ISNULL((SELECT SUM(SoTien) FROM Escrow WHERE (MaNguoiMua = nd.MaNguoiDung OR MaNguoiBan = nd.MaNguoiDung) AND TrangThai IN (N'DangGiu', N'TranhChap')), 0) AS TongDatCocDangGiu,
                       ISNULL((
                           SELECT TOP 1 GiaTri * 0.30
                           FROM (
                               SELECT pdg.GiaKhoiDiem AS GiaTri, pdg.NgayTao AS ThoiGian
                               FROM SanPham sp
                               JOIN PhienDauGia pdg ON sp.MaSanPham = pdg.MaSanPham
                               WHERE sp.MaNguoiBan = nd.MaNguoiDung
                               UNION ALL
                               SELECT lstg.GiaTra, lstg.ThoiGianTraGia
                               FROM LichSuTraGia lstg
                               WHERE lstg.MaNguoiDung = nd.MaNguoiDung
                           ) x
                           ORDER BY ThoiGian DESC
                       ), 0) AS DatCocYeuCauGanNhat
                FROM NguoiDung nd
                %s
                WHERE nd.MaNguoiDung = ? AND nd.DaXoa = 0
                """.formatted(
                "ISNULL(tk.SoDuKhaDung, 0)",
                "ISNULL(tk.SoDuDatCoc, 0)",
                "LEFT JOIN TaiKhoanNguoiDung tk ON nd.MaNguoiDung = tk.MaNguoiDung"
        );
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            BigDecimal soDuTaiKhoan = rs.getBigDecimal("SoDuTaiKhoan");
            BigDecimal datCocYeuCau = rs.getBigDecimal("DatCocYeuCauGanNhat");
            return new SoDuNguoiDungDto(
                    rs.getInt("MaNguoiDung"),
                    macDinhKhong(soDuTaiKhoan),
                    macDinhKhong(rs.getBigDecimal("SoDuDatCoc")),
                    macDinhKhong(rs.getBigDecimal("TongDatCocDangGiu")),
                    TY_LE_DAT_COC,
                    macDinhKhong(datCocYeuCau),
                    macDinhKhong(soDuTaiKhoan).compareTo(macDinhKhong(datCocYeuCau)) < 0
            );
        }, id).stream().findFirst().orElseThrow(() -> new RuntimeException("Không tìm thấy số dư người dùng"));
    }

    public List<MucLichSuNguoiDungDto> layNapRut(Integer id) {
        yeuCauBangTonTai("GiaoDichViNguoiDung");
        String sql = """
                SELECT TOP (30) MaGiaoDichVi AS Id, LoaiGiaoDich AS Loai, LoaiGiaoDich AS TieuDe,
                       NoiDung AS MoTa, SoTien, TrangThai, NgayTao AS ThoiGian
                FROM GiaoDichViNguoiDung
                WHERE MaNguoiDung = ?
                ORDER BY NgayTao DESC
                """;
        return jdbcTemplate.query(sql, this::mapLichSu, id);
    }

    public List<MucLichSuNguoiDungDto> layBid(Integer id) {
        String sql = """
                SELECT TOP (30) lstg.MaLichSuTraGia AS Id, N'Bid' AS Loai,
                       sp.TenSanPham AS TieuDe, CONCAT(N'Phiên #', pdg.MaPhienDauGia, N' - ', lstg.LoaiTraGia) AS MoTa,
                       lstg.GiaTra AS SoTien, CASE WHEN lstg.HopLe = 1 THEN N'HopLe' ELSE N'KhongHopLe' END AS TrangThai,
                       lstg.ThoiGianTraGia AS ThoiGian
                FROM LichSuTraGia lstg
                JOIN PhienDauGia pdg ON lstg.MaPhienDauGia = pdg.MaPhienDauGia
                JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                WHERE lstg.MaNguoiDung = ?
                ORDER BY lstg.ThoiGianTraGia DESC
                """;
        return jdbcTemplate.query(sql, this::mapLichSu, id);
    }

    public List<MucLichSuNguoiDungDto> layGiaoDich(Integer id) {
        String sql = """
                SELECT TOP (30) gdt.MaGiaoDich AS Id, N'ThanhToan' AS Loai,
                       CONCAT(N'Đơn hàng #', dh.MaDonHang) AS TieuDe,
                       gdt.NoiDung AS MoTa, gdt.SoTien, gdt.TrangThai, gdt.ThoiGian
                FROM GiaoDichThanhToan gdt
                JOIN ThanhToan tt ON gdt.MaThanhToan = tt.MaThanhToan
                JOIN DonHang dh ON tt.MaDonHang = dh.MaDonHang
                WHERE dh.MaNguoiMua = ? OR dh.MaNguoiBan = ?
                ORDER BY gdt.ThoiGian DESC
                """;
        return jdbcTemplate.query(sql, this::mapLichSu, id, id);
    }

    public List<MucLichSuNguoiDungDto> layDonHang(Integer id) {
        String sql = """
                SELECT TOP (30) dh.MaDonHang AS Id, N'DonHang' AS Loai,
                       CONCAT(N'Don hang #', dh.MaDonHang) AS TieuDe,
                       CONCAT(N'Mua: ', nm.HoTen, N' - Ban: ', nb.HoTen) AS MoTa,
                       dh.TongTien AS SoTien, dh.TrangThai, dh.NgayDatHang AS ThoiGian
                FROM DonHang dh
                JOIN NguoiDung nm ON dh.MaNguoiMua = nm.MaNguoiDung
                JOIN NguoiDung nb ON dh.MaNguoiBan = nb.MaNguoiDung
                WHERE dh.MaNguoiMua = ? OR dh.MaNguoiBan = ?
                ORDER BY dh.NgayDatHang DESC, dh.MaDonHang DESC
                """;
        return jdbcTemplate.query(sql, this::mapLichSu, id, id);
    }

    public List<MucLichSuNguoiDungDto> layTranhChap(Integer id) {
        String sql = """
                SELECT TOP (30) MaTranhChap AS Id, N'TranhChap' AS Loai,
                       CONCAT(N'Tranh chấp #', MaTranhChap) AS TieuDe,
                       LyDo AS MoTa, CAST(NULL AS decimal(18,2)) AS SoTien, TrangThai, NgayTao AS ThoiGian
                FROM TranhChap
                WHERE MaNguoiKhieuNai = ? OR MaNguoiBiKhieuNai = ? OR MaAdminXuLy = ?
                ORDER BY NgayTao DESC
                """;
        return jdbcTemplate.query(sql, this::mapLichSu, id, id, id);
    }

    public List<MucLichSuNguoiDungDto> layHoatDong(Integer id) {
        String sql = """
                SELECT TOP (40) MaLog AS Id, DoiTuong AS Loai, HanhDong AS TieuDe,
                       NoiDungChiTiet AS MoTa, CAST(NULL AS decimal(18,2)) AS SoTien,
                       DoiTuong AS TrangThai, ThoiGian
                FROM NhatKyHeThong
                WHERE MaNguoiThucHien = ? OR (DoiTuong = N'NguoiDung' AND MaDoiTuong = ?)
                ORDER BY ThoiGian DESC
                """;
        return jdbcTemplate.query(sql, this::mapLichSu, id, id);
    }

    public List<MucLichSuNguoiDungDto> layLichSuDatCoc(Integer id) {
        yeuCauBangTonTai("DatCocNguoiDung");
        String sql = """
                SELECT TOP (30) MaDatCoc AS Id, LoaiDatCoc AS Loai,
                       CONCAT(N'Đặt cọc ', LoaiDatCoc, N' #', MaPhienDauGia) AS TieuDe,
                       GhiChu AS MoTa, SoTienDatCoc AS SoTien, TrangThai, NgayTao AS ThoiGian
                FROM DatCocNguoiDung
                WHERE MaNguoiDung = ?
                ORDER BY NgayTao DESC
                """;
        return jdbcTemplate.query(sql, this::mapLichSu, id);
    }

    public UyTinNguoiDungQuanTriDto layUyTin(Integer id) {
        NguoiDungQuanTriDto nguoiDung = layNguoiDung(id);
        long soLanThang = demLong("SELECT COUNT(*) FROM KetQuaDauGia WHERE MaNguoiThang = ?", id);
        long thanhToanThanhCong = demLong("""
                SELECT COUNT(*)
                FROM ThanhToan tt
                JOIN DonHang dh ON tt.MaDonHang = dh.MaDonHang
                WHERE (dh.MaNguoiMua = ? OR dh.MaNguoiBan = ?)
                  AND tt.TrangThai IN (N'ThanhCong', N'DaThanhToan', N'HoanTat')
                """, id, id);
        long biTranhChap = demLong("SELECT COUNT(*) FROM TranhChap WHERE MaNguoiBiKhieuNai = ?", id);
        long viPhamHuy = demLong("""
                SELECT
                    (SELECT COUNT(*) FROM DonHang WHERE (MaNguoiMua = ? OR MaNguoiBan = ?) AND TrangThai IN (N'DaHuy', N'Huy', N'BiHuy'))
                  + (SELECT COUNT(*) FROM NhatKyHeThong
                     WHERE (MaNguoiThucHien = ? OR (DoiTuong = N'NguoiDung' AND MaDoiTuong = ?))
                       AND (HanhDong LIKE N'%huy%' OR HanhDong LIKE N'%Huy%' OR HanhDong LIKE N'%vi pham%' OR HanhDong LIKE N'%Vi pham%'))
                """, id, id, id, id);
        long soDanhGia = demLong("SELECT COUNT(*) FROM DanhGia WHERE MaNguoiDuocDanhGia = ?", id);
        BigDecimal diemDanhGia = jdbcTemplate.queryForObject(
                "SELECT ISNULL(AVG(CAST(SoSao AS decimal(5,2))), 0) FROM DanhGia WHERE MaNguoiDuocDanhGia = ?",
                BigDecimal.class,
                id
        );
        return new UyTinNguoiDungQuanTriDto(
                id,
                nguoiDung.diemUyTin(),
                diemUyTinTuFunction(id),
                soLanThang,
                thanhToanThanhCong,
                biTranhChap,
                viPhamHuy,
                soDanhGia,
                macDinhKhong(diemDanhGia),
                layHanhViUyTin(id)
        );
    }

    public void khoa(Integer id, String lyDo) {
        int soDong = jdbcTemplate.update("UPDATE NguoiDung SET TrangThai = N'BiKhoa', NgayCapNhat = SYSDATETIME() WHERE MaNguoiDung = ? AND DaXoa = 0", id);
        if (soDong == 0) {
            throw new RuntimeException("Khong tim thay nguoi dung");
        }
        ghiLog("Khoa tai khoan - ly do", id, noiDungCoLyDo("Admin khoa tai khoan nguoi dung", lyDo));
        ghiLog("Khóa tài khoản", id, "Admin khóa tài khoản người dùng");
    }
    public void moKhoa(Integer id) {
        jdbcTemplate.update("UPDATE NguoiDung SET TrangThai = N'HoatDong' WHERE MaNguoiDung = ? AND DaXoa = 0", id);
        ghiLog("Mở khóa tài khoản", id, "Admin mở khóa tài khoản người dùng");
    }

    public void resetMatKhau(Integer id, String matKhauMoi) {
        jdbcTemplate.update("UPDATE NguoiDung SET MatKhau = ? WHERE MaNguoiDung = ? AND DaXoa = 0", matKhauMoi, id);
        ghiLog("Reset mật khẩu", id, "Admin reset mật khẩu người dùng");
    }

    public void xoaMem(Integer id, String lyDo) {
        int soDong = jdbcTemplate.update("UPDATE NguoiDung SET DaXoa = 1, TrangThai = N'BiCam', NgayXoa = SYSDATETIME(), NgayCapNhat = SYSDATETIME() WHERE MaNguoiDung = ? AND DaXoa = 0", id);
        if (soDong == 0) {
            throw new RuntimeException("Khong tim thay nguoi dung");
        }
        ghiLog("Xoa mem tai khoan - ly do", id, noiDungCoLyDo("Admin xoa mem tai khoan nguoi dung", lyDo));
        ghiLog("Xóa mềm tài khoản", id, "Admin xóa mềm tài khoản người dùng");
    }

    private StringBuilder dieuKienNguoiDung(String tuKhoa, String vaiTro, String trangThai, BigDecimal diemUyTinTu, List<Object> thamSo) {
        StringBuilder where = new StringBuilder("nd.DaXoa = 0");
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            where.append(" AND (nd.HoTen LIKE ? OR nd.Email LIKE ? OR nd.SoDienThoai LIKE ?) ");
            String mau = "%" + tuKhoa.trim() + "%";
            thamSo.add(mau);
            thamSo.add(mau);
            thamSo.add(mau);
        }
        if (vaiTro != null && !vaiTro.isBlank()) {
            where.append(" AND EXISTS (SELECT 1 FROM PhanQuyenNguoiDung pq JOIN VaiTro vt ON pq.MaVaiTro = vt.MaVaiTro WHERE pq.MaNguoiDung = nd.MaNguoiDung AND vt.TenVaiTro = ?) ");
            thamSo.add(vaiTro);
        }
        if (trangThai != null && !trangThai.isBlank()) {
            where.append(" AND nd.TrangThai = ? ");
            thamSo.add(trangThai);
        }
        if (diemUyTinTu != null) {
            where.append(" AND nd.DiemUyTin >= ? ");
            thamSo.add(diemUyTinTu);
        }
        return where;
    }

    private NguoiDungQuanTriDto mapNguoiDung(ResultSet rs, int rowNum) throws SQLException {
        BigDecimal soDuTaiKhoan = macDinhKhong(rs.getBigDecimal("SoDuTaiKhoan"));
        BigDecimal soDuDatCoc = macDinhKhong(rs.getBigDecimal("SoDuDatCoc"));
        BigDecimal datCocYeuCau = macDinhKhong(rs.getBigDecimal("DatCocYeuCauGanNhat"));
        String vaiTro = rs.getString("VaiTro");
        return new NguoiDungQuanTriDto(
                rs.getInt("MaNguoiDung"),
                rs.getString("HoTen"),
                rs.getString("Email"),
                rs.getString("SoDienThoai"),
                vaiTro == null || vaiTro.isBlank() ? List.of() : Arrays.stream(vaiTro.split(", ")).toList(),
                macDinhKhong(rs.getBigDecimal("DiemUyTin")),
                soDuTaiKhoan,
                soDuDatCoc,
                datCocYeuCau,
                soDuTaiKhoan.compareTo(datCocYeuCau) < 0,
                toLocalDateTime(rs.getTimestamp("NgayTao")),
                rs.getString("TrangThai")
        );
    }

    private MucLichSuNguoiDungDto mapLichSu(ResultSet rs, int rowNum) throws SQLException {
        return new MucLichSuNguoiDungDto(
                rs.getInt("Id"),
                rs.getString("Loai"),
                rs.getString("TieuDe"),
                rs.getString("MoTa"),
                rs.getBigDecimal("SoTien"),
                rs.getString("TrangThai"),
                toLocalDateTime(rs.getTimestamp("ThoiGian"))
        );
    }

    private boolean tonTaiBang(String tenBang) {
        Integer soLuong = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = ?",
                Integer.class,
                tenBang
        );
        return soLuong != null && soLuong > 0;
    }

    private void yeuCauBangTonTai(String tenBang) {
        if (!tonTaiBang(tenBang)) {
            throw new IllegalStateException("Thieu bang SQL Server bat buoc cho Admin: " + tenBang);
        }
    }

    private boolean tonTaiFunction(String tenFunction) {
        Integer soLuong = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys.objects WHERE name = ? AND type IN ('FN', 'IF', 'TF', 'FS', 'FT')",
                Integer.class,
                tenFunction
        );
        return soLuong != null && soLuong > 0;
    }

    private long demLong(String sql, Object... thamSo) {
        Long giaTri = jdbcTemplate.queryForObject(sql, Long.class, thamSo);
        return giaTri == null ? 0L : giaTri;
    }

    private BigDecimal diemUyTinTuFunction(Integer id) {
        if (!tonTaiFunction("FnTinhDiemUyTinNguoiDung")) {
            return null;
        }
        return jdbcTemplate.queryForObject("SELECT dbo.FnTinhDiemUyTinNguoiDung(?)", BigDecimal.class, id);
    }

    private List<MucLichSuNguoiDungDto> layHanhViUyTin(Integer id) {
        String sql = """
                SELECT TOP (20) *
                FROM (
                    SELECT lstg.MaLichSuTraGia AS Id, N'Bid' AS Loai,
                           sp.TenSanPham AS TieuDe, CONCAT(N'Gia tra ', lstg.GiaTra) AS MoTa,
                           lstg.GiaTra AS SoTien, CASE WHEN lstg.HopLe = 1 THEN N'HopLe' ELSE N'KhongHopLe' END AS TrangThai,
                           lstg.ThoiGianTraGia AS ThoiGian
                    FROM LichSuTraGia lstg
                    JOIN PhienDauGia pdg ON lstg.MaPhienDauGia = pdg.MaPhienDauGia
                    JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                    WHERE lstg.MaNguoiDung = ?
                    UNION ALL
                    SELECT dh.MaDonHang AS Id, N'DonHang' AS Loai,
                           CONCAT(N'Don hang #', dh.MaDonHang) AS TieuDe, dh.TrangThai AS MoTa,
                           dh.TongTien AS SoTien, dh.TrangThai, dh.NgayDatHang AS ThoiGian
                    FROM DonHang dh
                    WHERE dh.MaNguoiMua = ? OR dh.MaNguoiBan = ?
                    UNION ALL
                    SELECT tc.MaTranhChap AS Id, N'TranhChap' AS Loai,
                           CONCAT(N'Tranh chap #', tc.MaTranhChap) AS TieuDe, tc.LyDo AS MoTa,
                           CAST(NULL AS decimal(18,2)) AS SoTien, tc.TrangThai, tc.NgayTao AS ThoiGian
                    FROM TranhChap tc
                    WHERE tc.MaNguoiKhieuNai = ? OR tc.MaNguoiBiKhieuNai = ?
                    UNION ALL
                    SELECT dg.MaDanhGia AS Id, N'DanhGia' AS Loai,
                           CONCAT(N'Danh gia ', dg.SoSao, N' sao') AS TieuDe, dg.BinhLuan AS MoTa,
                           CAST(NULL AS decimal(18,2)) AS SoTien, N'DanhGia' AS TrangThai, dg.NgayTao AS ThoiGian
                    FROM DanhGia dg
                    WHERE dg.MaNguoiDuocDanhGia = ?
                ) lichSu
                ORDER BY ThoiGian DESC
                """;
        return jdbcTemplate.query(sql, this::mapLichSu, id, id, id, id, id, id);
    }

    private String noiDungCoLyDo(String noiDung, String lyDo) {
        return noiDung + " | Ly do: " + lyDo;
    }

    private void ghiLog(String hanhDong, Integer maNguoiDung, String noiDung) {
        jdbcTemplate.update(
                "INSERT INTO NhatKyHeThong (HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, ThoiGian) VALUES (?, N'NguoiDung', ?, ?, SYSDATETIME())",
                hanhDong,
                maNguoiDung,
                noiDung
        );
    }

    private BigDecimal macDinhKhong(BigDecimal giaTri) {
        return giaTri == null ? BigDecimal.ZERO : giaTri;
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}

