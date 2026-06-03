package org.com.daugia.auctionbackend.quantri.hoso.kho;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.hoso.dto.HoSoAdminDto;
import org.com.daugia.auctionbackend.quantri.hoso.dto.YeuCauCapNhatHoSoAdminDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class KhoHoSoAdminQuanTri {

    private final JdbcTemplate jdbcTemplate;

    public HoSoAdminDto layHoSo(Integer maAdmin) {
        String sql = """
                SELECT nd.MaNguoiDung, nd.HoTen, nd.Email, nd.SoDienThoai, nd.TrangThai, nd.NgayTao,
                       STUFF((
                           SELECT ', ' + vt.TenVaiTro
                           FROM PhanQuyenNguoiDung pq
                           JOIN VaiTro vt ON pq.MaVaiTro = vt.MaVaiTro
                           WHERE pq.MaNguoiDung = nd.MaNguoiDung
                           FOR XML PATH(''), TYPE
                       ).value('.', 'nvarchar(max)'), 1, 2, '') AS VaiTro
                FROM NguoiDung nd
                WHERE nd.MaNguoiDung = ? AND ISNULL(nd.DaXoa, 0) = 0
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new HoSoAdminDto(
                rs.getInt("MaNguoiDung"),
                rs.getString("HoTen"),
                rs.getString("Email"),
                rs.getString("SoDienThoai"),
                tachVaiTro(rs.getString("VaiTro")),
                rs.getString("TrangThai"),
                toLocal(rs.getTimestamp("NgayTao"))
        ), maAdmin).stream().findFirst().orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ admin"));
    }

    public void capNhatHoSo(Integer maAdmin, YeuCauCapNhatHoSoAdminDto yeuCau) {
        int soDong = jdbcTemplate.update("""
                UPDATE NguoiDung
                SET HoTen = COALESCE(NULLIF(?, ''), HoTen),
                    Email = COALESCE(NULLIF(?, ''), Email),
                    SoDienThoai = COALESCE(NULLIF(?, ''), SoDienThoai),
                    NgayCapNhat = SYSDATETIME()
                WHERE MaNguoiDung = ? AND ISNULL(DaXoa, 0) = 0
                """, yeuCau.hoTen(), yeuCau.email(), yeuCau.soDienThoai(), maAdmin);
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy hồ sơ admin");
        }
        ghiLog(maAdmin, "Cập nhật hồ sơ admin", "NguoiDung", maAdmin, "Admin cập nhật thông tin cá nhân");
    }

    public String layMatKhau(Integer maAdmin) {
        return jdbcTemplate.query("""
                SELECT MatKhau
                FROM NguoiDung
                WHERE MaNguoiDung = ? AND ISNULL(DaXoa, 0) = 0
                """, (rs, rowNum) -> rs.getString("MatKhau"), maAdmin)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ admin"));
    }

    public void capNhatMatKhau(Integer maAdmin, String matKhauMoi) {
        jdbcTemplate.update("""
                UPDATE NguoiDung
                SET MatKhau = ?, NgayCapNhat = SYSDATETIME()
                WHERE MaNguoiDung = ? AND ISNULL(DaXoa, 0) = 0
                """, matKhauMoi, maAdmin);
        ghiLog(maAdmin, "Đổi mật khẩu admin", "NguoiDung", maAdmin, "Admin đổi mật khẩu cá nhân");
    }

    public boolean emailDaDuocDungBoiNguoiKhac(Integer maAdmin, String email) {
        Integer soLuong = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM NguoiDung
                WHERE Email = ? AND MaNguoiDung <> ? AND ISNULL(DaXoa, 0) = 0
                """, Integer.class, email, maAdmin);
        return soLuong != null && soLuong > 0;
    }

    private void ghiLog(Integer maAdmin, String hanhDong, String doiTuong, Integer maDoiTuong, String noiDung) {
        jdbcTemplate.update("""
                INSERT INTO NhatKyHeThong (MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, ThoiGian)
                VALUES (?, ?, ?, ?, ?, SYSDATETIME())
                """, maAdmin, hanhDong, doiTuong, maDoiTuong, noiDung);
    }

    private List<String> tachVaiTro(String vaiTro) {
        if (vaiTro == null || vaiTro.isBlank()) {
            return List.of();
        }
        return Arrays.stream(vaiTro.split(", ")).toList();
    }

    private LocalDateTime toLocal(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
