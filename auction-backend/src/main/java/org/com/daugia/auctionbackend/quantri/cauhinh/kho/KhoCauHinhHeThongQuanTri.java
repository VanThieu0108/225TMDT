package org.com.daugia.auctionbackend.quantri.cauhinh.kho;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.CauHinhHeThongQuanTriDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.DanhMucQuanTriDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.NoiDungTinhQuanTriDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.YeuCauCapNhatCauHinhDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.YeuCauDanhMucDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.YeuCauNoiDungTinhDto;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class KhoCauHinhHeThongQuanTri {

    private final JdbcTemplate jdbcTemplate;

    public List<CauHinhHeThongQuanTriDto> layCauHinh() {
        return jdbcTemplate.query("""
                SELECT MaCauHinh, Khoa, GiaTri, MoTa, NgayCapNhat
                FROM CauHinhHeThong
                ORDER BY Khoa
                """, (rs, rowNum) -> new CauHinhHeThongQuanTriDto(
                rs.getInt("MaCauHinh"),
                rs.getString("Khoa"),
                rs.getString("GiaTri"),
                rs.getString("MoTa"),
                "HoatDong",
                toLocal(rs.getTimestamp("NgayCapNhat"))
        ));
    }

    public CauHinhHeThongQuanTriDto layCauHinhTheoId(Integer id) {
        try {
            return jdbcTemplate.queryForObject("""
                    SELECT MaCauHinh, Khoa, GiaTri, MoTa, NgayCapNhat
                    FROM CauHinhHeThong
                    WHERE MaCauHinh = ?
                    """, (rs, rowNum) -> new CauHinhHeThongQuanTriDto(
                    rs.getInt("MaCauHinh"),
                    rs.getString("Khoa"),
                    rs.getString("GiaTri"),
                    rs.getString("MoTa"),
                    "HoatDong",
                    toLocal(rs.getTimestamp("NgayCapNhat"))
            ), id);
        } catch (EmptyResultDataAccessException ex) {
            throw new RuntimeException("Không tìm thấy cấu hình hệ thống");
        }
    }

    public CauHinhHeThongQuanTriDto layCauHinhTheoKhoa(String khoa) {
        try {
            return jdbcTemplate.queryForObject("""
                    SELECT MaCauHinh, Khoa, GiaTri, MoTa, NgayCapNhat
                    FROM CauHinhHeThong
                    WHERE Khoa = ?
                    """, (rs, rowNum) -> new CauHinhHeThongQuanTriDto(
                    rs.getInt("MaCauHinh"),
                    rs.getString("Khoa"),
                    rs.getString("GiaTri"),
                    rs.getString("MoTa"),
                    "HoatDong",
                    toLocal(rs.getTimestamp("NgayCapNhat"))
            ), khoa);
        } catch (EmptyResultDataAccessException ex) {
            throw new RuntimeException("Không tìm thấy cấu hình hệ thống");
        }
    }

    public void capNhatCauHinh(Integer maAdmin, CauHinhHeThongQuanTriDto cauHinhCu, YeuCauCapNhatCauHinhDto yeuCau) {
        int soDong = jdbcTemplate.update("""
                UPDATE CauHinhHeThong
                SET GiaTri = ?,
                    MoTa = COALESCE(?, MoTa),
                    NgayCapNhat = SYSDATETIME()
                WHERE MaCauHinh = ?
                """, yeuCau.giaTri().trim(), yeuCau.moTa(), cauHinhCu.maCauHinh());
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy cấu hình hệ thống");
        }
        ghiLog(maAdmin, "Cập nhật cấu hình hệ thống", "CauHinhHeThong", cauHinhCu.maCauHinh(),
                "Khóa cấu hình: " + cauHinhCu.khoa()
                        + "; giá trị cũ: " + cauHinhCu.giaTri()
                        + "; giá trị mới: " + yeuCau.giaTri().trim());
    }

    public List<DanhMucQuanTriDto> layDanhMuc() {
        return jdbcTemplate.query("""
                SELECT dm.MaDanhMuc, dm.TenDanhMuc, dm.MoTa, dm.TrangThai, dm.DaXoa,
                       dm.NgayTao, dm.NgayCapNhat,
                       COUNT(sp.MaSanPham) AS SoSanPham
                FROM DanhMuc dm
                LEFT JOIN SanPham sp ON sp.MaDanhMuc = dm.MaDanhMuc AND ISNULL(sp.DaXoa, 0) = 0
                GROUP BY dm.MaDanhMuc, dm.TenDanhMuc, dm.MoTa, dm.TrangThai, dm.DaXoa, dm.NgayTao, dm.NgayCapNhat
                ORDER BY ISNULL(dm.DaXoa, 0), dm.TenDanhMuc
                """, (rs, rowNum) -> new DanhMucQuanTriDto(
                rs.getInt("MaDanhMuc"),
                rs.getString("TenDanhMuc"),
                rs.getString("MoTa"),
                chuanHoaTrangThai(rs.getString("TrangThai"), rs.getBoolean("DaXoa")),
                rs.getObject("DaXoa") == null ? null : rs.getBoolean("DaXoa"),
                rs.getInt("SoSanPham"),
                toLocal(rs.getTimestamp("NgayTao")),
                toLocal(rs.getTimestamp("NgayCapNhat"))
        ));
    }

    public boolean tonTaiDanhMucHoatDongKhacTen(Integer id, String tenDanhMuc) {
        Integer soLuong = jdbcTemplate.queryForObject("""
                SELECT COUNT(1)
                FROM DanhMuc
                WHERE LOWER(LTRIM(RTRIM(TenDanhMuc))) = LOWER(LTRIM(RTRIM(?)))
                  AND ISNULL(DaXoa, 0) = 0
                  AND TrangThai = N'HoatDong'
                  AND (? IS NULL OR MaDanhMuc <> ?)
                """, Integer.class, tenDanhMuc, id, id);
        return soLuong != null && soLuong > 0;
    }

    public Integer themDanhMuc(Integer maAdmin, YeuCauDanhMucDto yeuCau) {
        Integer id = jdbcTemplate.queryForObject("""
                INSERT INTO DanhMuc (TenDanhMuc, MoTa, TrangThai, DaXoa, NgayTao)
                OUTPUT INSERTED.MaDanhMuc
                VALUES (?, ?, COALESCE(NULLIF(?, ''), N'HoatDong'), 0, SYSDATETIME())
                """, Integer.class, yeuCau.tenDanhMuc().trim(), yeuCau.moTa(), trangThaiHopLe(yeuCau.trangThai()));
        ghiLog(maAdmin, "Thêm danh mục", "DanhMuc", id, "Admin thêm danh mục: " + yeuCau.tenDanhMuc().trim());
        return id;
    }

    public void capNhatDanhMuc(Integer maAdmin, Integer id, YeuCauDanhMucDto yeuCau) {
        int soDong = jdbcTemplate.update("""
                UPDATE DanhMuc
                SET TenDanhMuc = ?,
                    MoTa = ?,
                    TrangThai = ?,
                    DaXoa = CASE WHEN ? = N'DaXoa' THEN 1 ELSE ISNULL(DaXoa, 0) END,
                    NgayCapNhat = SYSDATETIME()
                WHERE MaDanhMuc = ? AND ISNULL(DaXoa, 0) = 0
                """, yeuCau.tenDanhMuc().trim(), yeuCau.moTa(), trangThaiHopLe(yeuCau.trangThai()),
                trangThaiHopLe(yeuCau.trangThai()), id);
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy danh mục hoặc danh mục đã bị xóa");
        }
        ghiLog(maAdmin, "Cập nhật danh mục", "DanhMuc", id, "Admin cập nhật danh mục #" + id);
    }

    public void anDanhMuc(Integer maAdmin, Integer id) {
        int soDong = jdbcTemplate.update("""
                UPDATE DanhMuc
                SET TrangThai = N'An',
                    NgayCapNhat = SYSDATETIME()
                WHERE MaDanhMuc = ? AND ISNULL(DaXoa, 0) = 0
                """, id);
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy danh mục hoặc danh mục đã bị xóa");
        }
        ghiLog(maAdmin, "Ẩn danh mục", "DanhMuc", id, "Admin ẩn danh mục #" + id);
    }

    public void hienDanhMuc(Integer maAdmin, Integer id) {
        int soDong = jdbcTemplate.update("""
                UPDATE DanhMuc
                SET TrangThai = N'HoatDong',
                    NgayCapNhat = SYSDATETIME()
                WHERE MaDanhMuc = ? AND ISNULL(DaXoa, 0) = 0
                """, id);
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy danh mục hoặc danh mục đã bị xóa");
        }
        ghiLog(maAdmin, "Hiện danh mục", "DanhMuc", id, "Admin hiện danh mục #" + id);
    }

    public void xoaMemDanhMuc(Integer maAdmin, Integer id) {
        int soSanPham = soSanPhamTheoDanhMuc(id);
        if (soSanPham > 0) {
            anDanhMuc(maAdmin, id);
            return;
        }
        int soDong = jdbcTemplate.update("""
                UPDATE DanhMuc
                SET DaXoa = 1,
                    TrangThai = N'DaXoa',
                    NgayXoa = SYSDATETIME(),
                    NgayCapNhat = SYSDATETIME()
                WHERE MaDanhMuc = ? AND ISNULL(DaXoa, 0) = 0
                """, id);
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy danh mục hoặc danh mục đã bị xóa");
        }
        ghiLog(maAdmin, "Xóa mềm danh mục", "DanhMuc", id, "Admin xóa mềm danh mục #" + id);
    }

    public int soSanPhamTheoDanhMuc(Integer id) {
        Integer soLuong = jdbcTemplate.queryForObject("""
                SELECT COUNT(1)
                FROM SanPham
                WHERE MaDanhMuc = ? AND ISNULL(DaXoa, 0) = 0
                """, Integer.class, id);
        return soLuong == null ? 0 : soLuong;
    }

    public boolean coBangNoiDungTinh() {
        Integer exists = jdbcTemplate.queryForObject("""
                SELECT CASE WHEN OBJECT_ID(N'dbo.NoiDungTinh', N'U') IS NULL THEN 0 ELSE 1 END
                """, Integer.class);
        return exists != null && exists == 1;
    }

    public List<NoiDungTinhQuanTriDto> layNoiDungTinh() {
        if (!coBangNoiDungTinh()) {
            return List.of();
        }
        return jdbcTemplate.query("""
                SELECT MaNoiDung, KhoaNoiDung, TieuDe, LoaiNoiDung, NoiDung, TrangThai,
                       NgayTao, NgayCapNhat, MaAdminCapNhat
                FROM NoiDungTinh
                ORDER BY CASE WHEN TrangThai = N'HoatDong' THEN 0 WHEN TrangThai = N'An' THEN 1 ELSE 2 END,
                         LoaiNoiDung, TieuDe
                """, (rs, rowNum) -> mapNoiDungTinh(rs));
    }

    public NoiDungTinhQuanTriDto layNoiDungTinhTheoId(Integer id) {
        damBaoBangNoiDungTinh();
        try {
            return jdbcTemplate.queryForObject("""
                    SELECT MaNoiDung, KhoaNoiDung, TieuDe, LoaiNoiDung, NoiDung, TrangThai,
                           NgayTao, NgayCapNhat, MaAdminCapNhat
                    FROM NoiDungTinh
                    WHERE MaNoiDung = ?
                    """, (rs, rowNum) -> mapNoiDungTinh(rs), id);
        } catch (EmptyResultDataAccessException ex) {
            throw new RuntimeException("Không tìm thấy nội dung tĩnh");
        }
    }

    public Integer themNoiDungTinh(Integer maAdmin, YeuCauNoiDungTinhDto yeuCau) {
        damBaoBangNoiDungTinh();
        Integer id = jdbcTemplate.queryForObject("""
                INSERT INTO NoiDungTinh (KhoaNoiDung, TieuDe, LoaiNoiDung, NoiDung, TrangThai, NgayTao, MaAdminCapNhat)
                OUTPUT INSERTED.MaNoiDung
                VALUES (?, ?, ?, ?, ?, SYSDATETIME(), ?)
                """, Integer.class, yeuCau.khoaNoiDung().trim(), yeuCau.tieuDe().trim(),
                yeuCau.loaiNoiDung().trim(), yeuCau.noiDung().trim(), trangThaiHopLe(yeuCau.trangThai()), maAdmin);
        ghiLog(maAdmin, "Thêm nội dung tĩnh", "NoiDungTinh", id, "Admin thêm nội dung tĩnh: " + yeuCau.tieuDe().trim());
        return id;
    }

    public void capNhatNoiDungTinh(Integer maAdmin, Integer id, YeuCauNoiDungTinhDto yeuCau) {
        damBaoBangNoiDungTinh();
        int soDong = jdbcTemplate.update("""
                UPDATE NoiDungTinh
                SET KhoaNoiDung = ?,
                    TieuDe = ?,
                    LoaiNoiDung = ?,
                    NoiDung = ?,
                    TrangThai = ?,
                    NgayCapNhat = SYSDATETIME(),
                    MaAdminCapNhat = ?
                WHERE MaNoiDung = ?
                """, yeuCau.khoaNoiDung().trim(), yeuCau.tieuDe().trim(), yeuCau.loaiNoiDung().trim(),
                yeuCau.noiDung().trim(), trangThaiHopLe(yeuCau.trangThai()), maAdmin, id);
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy nội dung tĩnh");
        }
        ghiLog(maAdmin, "Cập nhật nội dung tĩnh", "NoiDungTinh", id, "Admin cập nhật nội dung tĩnh #" + id);
    }

    public void anNoiDungTinh(Integer maAdmin, Integer id) {
        capNhatTrangThaiNoiDungTinh(maAdmin, id, "An", "Ẩn nội dung tĩnh");
    }

    public void hienNoiDungTinh(Integer maAdmin, Integer id) {
        capNhatTrangThaiNoiDungTinh(maAdmin, id, "HoatDong", "Hiện nội dung tĩnh");
    }

    private void capNhatTrangThaiNoiDungTinh(Integer maAdmin, Integer id, String trangThai, String hanhDong) {
        damBaoBangNoiDungTinh();
        int soDong = jdbcTemplate.update("""
                UPDATE NoiDungTinh
                SET TrangThai = ?,
                    NgayCapNhat = SYSDATETIME(),
                    MaAdminCapNhat = ?
                WHERE MaNoiDung = ?
                """, trangThai, maAdmin, id);
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy nội dung tĩnh");
        }
        ghiLog(maAdmin, hanhDong, "NoiDungTinh", id, "Admin cập nhật trạng thái nội dung tĩnh #" + id + " thành " + trangThai);
    }

    private NoiDungTinhQuanTriDto mapNoiDungTinh(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new NoiDungTinhQuanTriDto(
                rs.getInt("MaNoiDung"),
                rs.getString("KhoaNoiDung"),
                rs.getString("TieuDe"),
                rs.getString("LoaiNoiDung"),
                rs.getString("NoiDung"),
                rs.getString("TrangThai"),
                toLocal(rs.getTimestamp("NgayTao")),
                toLocal(rs.getTimestamp("NgayCapNhat")),
                rs.getObject("MaAdminCapNhat") == null ? null : rs.getInt("MaAdminCapNhat")
        );
    }

    private void damBaoBangNoiDungTinh() {
        if (!coBangNoiDungTinh()) {
            throw new RuntimeException("Chưa có bảng NoiDungTinh. Vui lòng chạy script SQL được cung cấp trước khi lưu nội dung tĩnh.");
        }
    }

    private String chuanHoaTrangThai(String trangThai, boolean daXoa) {
        if (daXoa) {
            return "DaXoa";
        }
        if ("TamAn".equalsIgnoreCase(trangThai) || "DaAn".equalsIgnoreCase(trangThai)) {
            return "An";
        }
        return trangThai == null || trangThai.isBlank() ? "HoatDong" : trangThai;
    }

    private String trangThaiHopLe(String trangThai) {
        if (trangThai == null || trangThai.isBlank()) {
            return "HoatDong";
        }
        if ("HoatDong".equals(trangThai) || "An".equals(trangThai) || "DaXoa".equals(trangThai)) {
            return trangThai;
        }
        if ("TamAn".equals(trangThai) || "DaAn".equals(trangThai)) {
            return "An";
        }
        throw new RuntimeException("Trạng thái không hợp lệ");
    }

    private void ghiLog(Integer maAdmin, String hanhDong, String doiTuong, Integer maDoiTuong, String noiDung) {
        jdbcTemplate.update("""
                INSERT INTO NhatKyHeThong (MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, ThoiGian)
                VALUES (?, ?, ?, ?, ?, SYSDATETIME())
                """, maAdmin, hanhDong, doiTuong, maDoiTuong, noiDung);
    }

    private LocalDateTime toLocal(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
