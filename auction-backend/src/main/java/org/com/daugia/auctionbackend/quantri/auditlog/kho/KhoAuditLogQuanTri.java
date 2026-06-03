package org.com.daugia.auctionbackend.quantri.auditlog.kho;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.AuditLogQuanTriDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.CanhBaoGianLanQuanTriDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.NguoiThucHienAuditLogDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.ThongKeAuditLogQuanTriDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class KhoAuditLogQuanTri {

    private static final String DIEU_KIEN_QUAN_TRONG = """
            HanhDong LIKE N'%Xóa%' OR HanhDong LIKE N'%Khóa%' OR HanhDong LIKE N'%Hủy%'
            OR HanhDong LIKE N'%Hoàn tiền%' OR HanhDong LIKE N'%Giải ngân%'
            OR HanhDong LIKE N'%Tranh chấp%' OR HanhDong LIKE N'%vi phạm%' OR HanhDong LIKE N'%gian lận%'
            OR HanhDong LIKE N'%thất bại%' OR HanhDong LIKE N'%Từ chối%'
            """;

    private final JdbcTemplate jdbcTemplate;

    public long demLog(
            String tuKhoa,
            String hanhDong,
            String doiTuong,
            String mucDo,
            String maNguoiThucHien,
            LocalDateTime tuNgay,
            LocalDateTime denNgay
    ) {
        List<Object> thamSo = new ArrayList<>();
        String where = taoDieuKienLog(tuKhoa, hanhDong, doiTuong, mucDo, maNguoiThucHien, tuNgay, denNgay, thamSo);
        String sql = """
                SELECT COUNT(*)
                FROM NhatKyHeThong nk
                LEFT JOIN NguoiDung nd ON nk.MaNguoiThucHien = nd.MaNguoiDung
                WHERE %s
                """.formatted(where);
        return jdbcTemplate.queryForObject(sql, Long.class, thamSo.toArray());
    }

    public List<AuditLogQuanTriDto> timLog(
            String tuKhoa,
            String hanhDong,
            String doiTuong,
            String mucDo,
            String maNguoiThucHien,
            LocalDateTime tuNgay,
            LocalDateTime denNgay,
            int trang,
            int kichThuoc
    ) {
        List<Object> thamSo = new ArrayList<>();
        String where = taoDieuKienLog(tuKhoa, hanhDong, doiTuong, mucDo, maNguoiThucHien, tuNgay, denNgay, thamSo);
        String sql = """
                SELECT nk.MaLog, nk.MaNguoiThucHien, nk.HanhDong, nk.DoiTuong, nk.MaDoiTuong,
                       nk.NoiDungChiTiet, nk.DiaChiIp, nk.ThoiGian,
                       nd.HoTen, nd.Email, nd.SoDienThoai, nd.TrangThai AS TrangThaiNguoiDung,
                       CASE WHEN %s THEN 1 ELSE 0 END AS QuanTrong,
                       CASE
                           WHEN nk.HanhDong LIKE N'%%thất bại%%' OR nk.HanhDong LIKE N'%%vi phạm%%'
                             OR nk.HanhDong LIKE N'%%gian lận%%' OR nk.HanhDong LIKE N'%%Phạt%%'
                           THEN N'Nguy hiểm'
                           WHEN %s THEN N'Cảnh báo'
                           ELSE N'Bình thường'
                       END AS MucDo
                FROM NhatKyHeThong nk
                LEFT JOIN NguoiDung nd ON nk.MaNguoiThucHien = nd.MaNguoiDung
                WHERE %s
                ORDER BY nk.ThoiGian DESC, nk.MaLog DESC
                OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                """.formatted(DIEU_KIEN_QUAN_TRONG.replace("HanhDong", "nk.HanhDong"),
                DIEU_KIEN_QUAN_TRONG.replace("HanhDong", "nk.HanhDong"),
                where);
        thamSo.add(trang * kichThuoc);
        thamSo.add(kichThuoc);
        return jdbcTemplate.query(sql, this::mapLog, thamSo.toArray());
    }

    public AuditLogQuanTriDto chiTietLog(Integer maLog) {
        String sql = """
                SELECT nk.MaLog, nk.MaNguoiThucHien, nk.HanhDong, nk.DoiTuong, nk.MaDoiTuong,
                       nk.NoiDungChiTiet, nk.DiaChiIp, nk.ThoiGian,
                       nd.HoTen, nd.Email, nd.SoDienThoai, nd.TrangThai AS TrangThaiNguoiDung,
                       CASE WHEN %s THEN 1 ELSE 0 END AS QuanTrong,
                       CASE
                           WHEN nk.HanhDong LIKE N'%%thất bại%%' OR nk.HanhDong LIKE N'%%vi phạm%%'
                             OR nk.HanhDong LIKE N'%%gian lận%%' OR nk.HanhDong LIKE N'%%Phạt%%'
                           THEN N'Nguy hiểm'
                           WHEN %s THEN N'Cảnh báo'
                           ELSE N'Bình thường'
                       END AS MucDo
                FROM NhatKyHeThong nk
                LEFT JOIN NguoiDung nd ON nk.MaNguoiThucHien = nd.MaNguoiDung
                WHERE nk.MaLog = ?
                  AND ISNULL(nk.HanhDong, N'') NOT LIKE N'Conversion = %%'
                  AND ISNULL(nk.NoiDungChiTiet, N'') NOT LIKE N'Conversion = %%'
                """.formatted(DIEU_KIEN_QUAN_TRONG.replace("HanhDong", "nk.HanhDong"),
                DIEU_KIEN_QUAN_TRONG.replace("HanhDong", "nk.HanhDong"));
        return jdbcTemplate.query(sql, this::mapLog, maLog)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhật ký hệ thống"));
    }

    public ThongKeAuditLogQuanTriDto thongKe() {
        String sql = """
                SELECT
                    COUNT(*) AS TongLog,
                    SUM(CASE WHEN CAST(ThoiGian AS date) = CAST(SYSDATETIME() AS date) THEN 1 ELSE 0 END) AS LogHomNay,
                    SUM(CASE WHEN ThoiGian >= DATEADD(day, -7, SYSDATETIME()) THEN 1 ELSE 0 END) AS LogBayNgay,
                    SUM(CASE WHEN %s THEN 1 ELSE 0 END) AS HanhDongQuanTrong,
                    (SELECT COUNT(*) FROM CanhBaoGianLan) AS CanhBaoGianLan,
                    (SELECT COUNT(*) FROM CanhBaoGianLan WHERE ISNULL(TrangThai, N'ChoXuLy') IN (N'ChoXuLy', N'Moi', N'ChuaXuLy')) AS CanhBaoChoXuLy,
                    (SELECT COUNT(*) FROM CanhBaoGianLan WHERE MucDo IN (N'Cao', N'Nguy hiểm', N'NguyHiem')) AS CanhBaoMucCao,
                    SUM(CASE WHEN HanhDong LIKE N'%%Đăng nhập%%' THEN 1 ELSE 0 END) AS LogDangNhap,
                    SUM(CASE WHEN DoiTuong IN (N'DonHang', N'ThanhToan', N'Escrow', N'GiaoDichThanhToan') THEN 1 ELSE 0 END) AS LogGiaoDich,
                    SUM(CASE WHEN DoiTuong = N'TranhChap' THEN 1 ELSE 0 END) AS LogTranhChap,
                    SUM(CASE WHEN HanhDong LIKE N'%%lỗi%%' OR HanhDong LIKE N'%%thất bại%%' OR NoiDungChiTiet LIKE N'%%cảnh báo%%' THEN 1 ELSE 0 END) AS LogLoiCanhBao
                FROM NhatKyHeThong
                """.formatted(DIEU_KIEN_QUAN_TRONG);
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new ThongKeAuditLogQuanTriDto(
                rs.getLong("TongLog"),
                rs.getLong("LogHomNay"),
                rs.getLong("LogBayNgay"),
                rs.getLong("HanhDongQuanTrong"),
                rs.getLong("CanhBaoGianLan"),
                rs.getLong("CanhBaoChoXuLy"),
                rs.getLong("CanhBaoMucCao"),
                rs.getLong("LogDangNhap"),
                rs.getLong("LogGiaoDich"),
                rs.getLong("LogTranhChap"),
                rs.getLong("LogLoiCanhBao")
        ));
    }

    public List<String> layHanhDong() {
        return jdbcTemplate.query("""
                SELECT DISTINCT HanhDong
                FROM NhatKyHeThong
                WHERE HanhDong IS NOT NULL
                  AND HanhDong NOT LIKE N'Conversion = %'
                ORDER BY HanhDong
                """, (rs, rowNum) -> rs.getString("HanhDong"));
    }

    public long demCanhBao(String tuKhoa, String trangThai, String mucDo, LocalDateTime tuNgay, LocalDateTime denNgay) {
        List<Object> thamSo = new ArrayList<>();
        String where = taoDieuKienCanhBao(tuKhoa, trangThai, mucDo, tuNgay, denNgay, thamSo);
        String sql = """
                SELECT COUNT(*)
                FROM CanhBaoGianLan cb
                LEFT JOIN NguoiDung nd ON cb.MaNguoiDung = nd.MaNguoiDung
                WHERE %s
                """.formatted(where);
        return jdbcTemplate.queryForObject(sql, Long.class, thamSo.toArray());
    }

    public long demCanhBaoChoXuLy() {
        return jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM CanhBaoGianLan
                WHERE ISNULL(TrangThai, N'ChoXuLy') IN (N'ChoXuLy', N'Moi', N'ChuaXuLy')
                """, Long.class);
    }

    public long demCanhBaoMucCao() {
        return jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM CanhBaoGianLan
                WHERE MucDo IN (N'Cao', N'Nguy hiểm', N'NguyHiem')
                """, Long.class);
    }

    public List<CanhBaoGianLanQuanTriDto> timCanhBao(
            String tuKhoa,
            String trangThai,
            String mucDo,
            LocalDateTime tuNgay,
            LocalDateTime denNgay,
            int trang,
            int kichThuoc
    ) {
        List<Object> thamSo = new ArrayList<>();
        String where = taoDieuKienCanhBao(tuKhoa, trangThai, mucDo, tuNgay, denNgay, thamSo);
        String sql = """
                SELECT cb.MaCanhBao, cb.MaNguoiDung, cb.MaPhienDauGia, cb.LoaiCanhBao, cb.MucDo,
                       cb.NoiDung, cb.TrangThai, cb.NgayTao, cb.MaAdminXuLy, cb.NgayXuLy, cb.GhiChuXuLy,
                       nd.HoTen, nd.Email, nd.SoDienThoai, nd.TrangThai AS TrangThaiNguoiDung,
                       adm.HoTen AS HoTenAdmin, adm.Email AS EmailAdmin, adm.SoDienThoai AS SoDienThoaiAdmin,
                       adm.TrangThai AS TrangThaiAdmin,
                       sp.TenSanPham
                FROM CanhBaoGianLan cb
                LEFT JOIN NguoiDung nd ON cb.MaNguoiDung = nd.MaNguoiDung
                LEFT JOIN NguoiDung adm ON cb.MaAdminXuLy = adm.MaNguoiDung
                LEFT JOIN PhienDauGia pdg ON cb.MaPhienDauGia = pdg.MaPhienDauGia
                LEFT JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                WHERE %s
                ORDER BY cb.NgayTao DESC, cb.MaCanhBao DESC
                OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                """.formatted(where);
        thamSo.add(trang * kichThuoc);
        thamSo.add(kichThuoc);
        return jdbcTemplate.query(sql, this::mapCanhBao, thamSo.toArray());
    }

    public String danhDauDaXuLy(Integer maAdmin, Integer maCanhBao) {
        int soDong = jdbcTemplate.update("""
                UPDATE CanhBaoGianLan
                SET TrangThai = CASE
                        WHEN TrangThai IS NULL OR TrangThai IN (N'ChoXuLy', N'Moi', N'ChuaXuLy') THEN N'DaXuLy'
                        ELSE TrangThai
                    END,
                    MaAdminXuLy = COALESCE(MaAdminXuLy, ?),
                    NgayXuLy = COALESCE(NgayXuLy, SYSDATETIME()),
                    GhiChuXuLy = COALESCE(GhiChuXuLy, N'Admin đánh dấu đã xem/xử lý')
                WHERE MaCanhBao = ?
                """, maAdmin, maCanhBao);
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy cảnh báo gian lận");
        }
        ghiLog(maAdmin, "Đánh dấu cảnh báo gian lận đã xử lý", "CanhBaoGianLan", maCanhBao,
                "Admin đánh dấu cảnh báo gian lận đã xem/xử lý");
        return jdbcTemplate.query("""
                        SELECT TrangThai
                        FROM CanhBaoGianLan
                        WHERE MaCanhBao = ?
                        """, (rs, rowNum) -> rs.getString("TrangThai"), maCanhBao)
                .stream()
                .findFirst()
                .orElse("DaXuLy");
    }

    private String taoDieuKienLog(
            String tuKhoa,
            String hanhDong,
            String doiTuong,
            String mucDo,
            String maNguoiThucHien,
            LocalDateTime tuNgay,
            LocalDateTime denNgay,
            List<Object> thamSo
    ) {
        StringBuilder where = new StringBuilder("""
                ISNULL(nk.HanhDong, N'') NOT LIKE N'Conversion = %'
                AND ISNULL(nk.NoiDungChiTiet, N'') NOT LIKE N'Conversion = %'
                """);
        themDieuKienHanhDong(where, thamSo, hanhDong);
        if (doiTuong != null && !doiTuong.isBlank() && !"Khac".equalsIgnoreCase(doiTuong)) {
            where.append(" AND nk.DoiTuong = ? ");
            thamSo.add(doiTuong.trim());
        }
        themDieuKienNguoiThucHien(where, thamSo, maNguoiThucHien);
        themDieuKienMucDo(where, thamSo, mucDo);
        if (tuNgay != null) {
            where.append(" AND nk.ThoiGian >= ? ");
            thamSo.add(Timestamp.valueOf(tuNgay));
        }
        if (denNgay != null) {
            where.append(" AND nk.ThoiGian <= ? ");
            thamSo.add(Timestamp.valueOf(denNgay));
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            where.append("""
                     AND (nk.HanhDong LIKE ? OR nk.NoiDungChiTiet LIKE ? OR nk.DoiTuong LIKE ?
                          OR nk.DiaChiIp LIKE ? OR nd.HoTen LIKE ? OR nd.Email LIKE ?
                    """);
            String mau = "%" + tuKhoa.trim() + "%";
            thamSo.add(mau);
            thamSo.add(mau);
            thamSo.add(mau);
            thamSo.add(mau);
            thamSo.add(mau);
            thamSo.add(mau);
            Integer so = parseInt(tuKhoa);
            if (so != null) {
                where.append(" OR nk.MaLog = ? OR nk.MaDoiTuong = ? OR nk.MaNguoiThucHien = ? ");
                thamSo.add(so);
                thamSo.add(so);
                thamSo.add(so);
            }
            where.append(") ");
        }
        return where.toString();
    }

    private void themDieuKienHanhDong(StringBuilder where, List<Object> thamSo, String hanhDong) {
        if (hanhDong == null || hanhDong.isBlank()) {
            return;
        }
        String value = hanhDong.trim();
        if ("Khác".equalsIgnoreCase(value) || "Khac".equalsIgnoreCase(value)) {
            return;
        }
        String mau = mauHanhDong(value);
        if (mau == null) {
            where.append(" AND nk.HanhDong = ? ");
            thamSo.add(value);
            return;
        }
        where.append(" AND nk.HanhDong LIKE ? ");
        thamSo.add(mau);
    }

    private String mauHanhDong(String value) {
        return switch (value) {
            case "Đăng nhập" -> "%Đăng nhập%";
            case "Trả giá" -> "%Trả giá%";
            case "Duyệt phiên" -> "%Duyệt phiên%";
            case "Từ chối phiên" -> "%Từ chối phiên%";
            case "Hủy phiên" -> "%Hủy phiên%";
            case "Cập nhật đơn hàng" -> "%Cập nhật trạng thái đơn hàng%";
            case "Thanh toán" -> "%Thanh toán%";
            case "Hoàn tiền" -> "%Hoàn tiền%";
            case "Giải ngân" -> "%Giải ngân%";
            case "Tạo tranh chấp" -> "%Tạo tranh chấp%";
            case "Xử lý tranh chấp" -> "%tranh chấp%";
            case "Khóa tài khoản" -> "%Khóa tài khoản%";
            case "Cấu hình hệ thống" -> "%cấu hình%";
            case "Khác" -> null;
            default -> null;
        };
    }

    private void themDieuKienNguoiThucHien(StringBuilder where, List<Object> thamSo, String maNguoiThucHien) {
        if (maNguoiThucHien == null || maNguoiThucHien.isBlank()) {
            return;
        }
        String value = maNguoiThucHien.trim();
        if ("SYSTEM".equalsIgnoreCase(value) || "HeThong".equalsIgnoreCase(value) || "Hệ thống".equalsIgnoreCase(value)) {
            where.append(" AND nk.MaNguoiThucHien IS NULL ");
            return;
        }
        Integer so = parseInt(value);
        if (so != null) {
            where.append(" AND nk.MaNguoiThucHien = ? ");
            thamSo.add(so);
        }
    }

    private void themDieuKienMucDo(StringBuilder where, List<Object> thamSo, String mucDo) {
        if (mucDo == null || mucDo.isBlank()) {
            return;
        }
        String value = mucDo.trim();
        if ("Bình thường".equalsIgnoreCase(value) || "BinhThuong".equalsIgnoreCase(value)) {
            where.append(" AND NOT (").append(DIEU_KIEN_QUAN_TRONG.replace("HanhDong", "nk.HanhDong")).append(") ");
        } else if ("Cảnh báo".equalsIgnoreCase(value) || "CanhBao".equalsIgnoreCase(value)) {
            where.append(" AND (").append(DIEU_KIEN_QUAN_TRONG.replace("HanhDong", "nk.HanhDong")).append(") ");
            where.append(" AND nk.HanhDong NOT LIKE ? ");
            thamSo.add("%thất bại%");
        } else if ("Nguy hiểm".equalsIgnoreCase(value) || "NguyHiem".equalsIgnoreCase(value)) {
            where.append(" AND (nk.HanhDong LIKE ? OR nk.HanhDong LIKE ? OR nk.HanhDong LIKE ? OR nk.HanhDong LIKE ?) ");
            thamSo.add("%thất bại%");
            thamSo.add("%vi phạm%");
            thamSo.add("%gian lận%");
            thamSo.add("%Phạt%");
        }
    }

    private String taoDieuKienCanhBao(
            String tuKhoa,
            String trangThai,
            String mucDo,
            LocalDateTime tuNgay,
            LocalDateTime denNgay,
            List<Object> thamSo
    ) {
        StringBuilder where = new StringBuilder("1 = 1");
        if (trangThai != null && !trangThai.isBlank()) {
            where.append(" AND cb.TrangThai = ? ");
            thamSo.add(trangThai.trim());
        }
        if (mucDo != null && !mucDo.isBlank()) {
            where.append(" AND cb.MucDo = ? ");
            thamSo.add(mucDo.trim());
        }
        if (tuNgay != null) {
            where.append(" AND cb.NgayTao >= ? ");
            thamSo.add(Timestamp.valueOf(tuNgay));
        }
        if (denNgay != null) {
            where.append(" AND cb.NgayTao <= ? ");
            thamSo.add(Timestamp.valueOf(denNgay));
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            where.append(" AND (cb.LoaiCanhBao LIKE ? OR cb.NoiDung LIKE ? OR nd.HoTen LIKE ? OR nd.Email LIKE ? ");
            String mau = "%" + tuKhoa.trim() + "%";
            thamSo.add(mau);
            thamSo.add(mau);
            thamSo.add(mau);
            thamSo.add(mau);
            Integer so = parseInt(tuKhoa);
            if (so != null) {
                where.append(" OR cb.MaCanhBao = ? OR cb.MaPhienDauGia = ? OR cb.MaNguoiDung = ? ");
                thamSo.add(so);
                thamSo.add(so);
                thamSo.add(so);
            }
            where.append(") ");
        }
        return where.toString();
    }

    private AuditLogQuanTriDto mapLog(ResultSet rs, int rowNum) throws SQLException {
        return new AuditLogQuanTriDto(
                rs.getInt("MaLog"),
                nguoiLog(rs),
                rs.getString("HanhDong"),
                rs.getString("DoiTuong"),
                layIntNullable(rs, "MaDoiTuong"),
                rs.getString("NoiDungChiTiet"),
                rs.getString("DiaChiIp"),
                toLocal(rs.getTimestamp("ThoiGian")),
                rs.getBoolean("QuanTrong"),
                rs.getString("MucDo")
        );
    }

    private CanhBaoGianLanQuanTriDto mapCanhBao(ResultSet rs, int rowNum) throws SQLException {
        return new CanhBaoGianLanQuanTriDto(
                rs.getInt("MaCanhBao"),
                nguoiCanhBao(rs, "", "MaNguoiDung"),
                layIntNullable(rs, "MaPhienDauGia"),
                rs.getString("TenSanPham"),
                rs.getString("LoaiCanhBao"),
                rs.getString("MucDo"),
                rs.getString("NoiDung"),
                rs.getString("TrangThai"),
                toLocal(rs.getTimestamp("NgayTao")),
                nguoiCanhBao(rs, "Admin", "MaAdminXuLy"),
                toLocal(rs.getTimestamp("NgayXuLy")),
                rs.getString("GhiChuXuLy")
        );
    }

    private NguoiThucHienAuditLogDto nguoiLog(ResultSet rs) throws SQLException {
        Integer maNguoiDung = layIntNullable(rs, "MaNguoiThucHien");
        if (maNguoiDung == null) {
            return null;
        }
        return new NguoiThucHienAuditLogDto(
                maNguoiDung,
                rs.getString("HoTen"),
                rs.getString("Email"),
                rs.getString("SoDienThoai"),
                rs.getString("TrangThaiNguoiDung")
        );
    }

    private NguoiThucHienAuditLogDto nguoiCanhBao(ResultSet rs, String hauTo, String cotMa) throws SQLException {
        Integer maNguoiDung = layIntNullable(rs, cotMa);
        if (maNguoiDung == null) {
            return null;
        }
        return new NguoiThucHienAuditLogDto(
                maNguoiDung,
                rs.getString("HoTen" + hauTo),
                rs.getString("Email" + hauTo),
                rs.getString("SoDienThoai" + hauTo),
                rs.getString(hauTo.isBlank() ? "TrangThaiNguoiDung" : "TrangThai" + hauTo)
        );
    }

    private void ghiLog(Integer maAdmin, String hanhDong, String doiTuong, Integer maDoiTuong, String noiDung) {
        jdbcTemplate.update("""
                INSERT INTO NhatKyHeThong (MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, ThoiGian)
                VALUES (?, ?, ?, ?, ?, SYSDATETIME())
                """, maAdmin, hanhDong, doiTuong, maDoiTuong, noiDung);
    }

    private Integer parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception ignored) {
            return null;
        }
    }

    private Integer layIntNullable(ResultSet rs, String cot) throws SQLException {
        int value = rs.getInt(cot);
        return rs.wasNull() ? null : value;
    }

    private LocalDateTime toLocal(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
