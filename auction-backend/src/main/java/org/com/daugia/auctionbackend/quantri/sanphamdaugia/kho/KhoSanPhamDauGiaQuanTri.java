package org.com.daugia.auctionbackend.quantri.sanphamdaugia.kho;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.BidSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.ChiTietSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.DanhMucLuaChonDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.DieuKienDatCocDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.NguoiBanLuaChonDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.SanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.YeuCauCapNhatPhienDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.YeuCauCapNhatSanPhamDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class KhoSanPhamDauGiaQuanTri {

    private static final Integer ADMIN_MAC_DINH = 1;
    private static final BigDecimal TY_LE_DAT_COC_MAC_DINH = new BigDecimal("0.30");

    private final JdbcTemplate jdbcTemplate;

    public List<SanPhamDauGiaDto> timKiem(
            String tuKhoa,
            String trangThai,
            Integer maDanhMuc,
            Integer maNguoiBan,
            LocalDateTime dangKyTu,
            LocalDateTime dangKyDen,
            LocalDateTime batDauTu,
            LocalDateTime batDauDen,
            LocalDateTime ketThucTu,
            LocalDateTime ketThucDen,
            int trang,
            int kichThuoc
    ) {
        List<Object> thamSo = new ArrayList<>();
        String where = taoDieuKien(tuKhoa, trangThai, maDanhMuc, maNguoiBan, dangKyTu, dangKyDen, batDauTu, batDauDen, ketThucTu, ketThucDen, thamSo);
        BigDecimal tyLe = tyLeDatCocHienTai();
        String sql = """
                SELECT sp.MaSanPham, pdg.MaPhienDauGia, sp.TenSanPham,
                       anh.DuongDanAnh, anh.LaAnhChinh,
                       nd.MaNguoiDung AS MaNguoiBan, nd.HoTen AS TenNguoiBan, dm.TenDanhMuc,
                       sp.NgayTao, pdg.GiaKhoiDiem, pdg.BuocGia, pdg.GiaHienTai, pdg.GiaMuaNgay,
                       pdg.ThoiGianBatDau, pdg.ThoiGianKetThuc,
                       sp.TrangThai AS TrangThaiSanPham, pdg.TrangThai AS TrangThaiPhien,
                       COALESCE(
                            pdg.TrangThaiDuyet,
                            CASE
                                WHEN sp.TrangThai = N'ChoDuyet' THEN N'ChoDuyet'
                                WHEN sp.TrangThai = N'TuChoi' THEN N'TuChoi'
                                ELSE NULL
                            END
                       ) AS TrangThaiDuyet,
                       ISNULL(dc.SoTienDatCoc, 0) AS SoDuNguoiBan,
                       CASE WHEN pdg.GiaKhoiDiem IS NULL THEN NULL ELSE pdg.GiaKhoiDiem * ? END AS TienDatCocYeuCau,
                       CAST(? AS decimal(8,4)) AS TyLeDatCoc,
                       CASE
                           WHEN pdg.MaPhienDauGia IS NULL OR pdg.GiaKhoiDiem IS NULL THEN NULL
                           WHEN ISNULL(dc.SoTienDatCoc, 0) >= pdg.GiaKhoiDiem * ? THEN CAST(1 AS bit)
                           ELSE CAST(0 AS bit)
                       END AS DuDieuKienDatCoc,
                       ISNULL(thongKe.SoLuotTraGia, 0) AS SoLuotTraGia,
                       ISNULL(thongKe.SoNguoiThamGia, 0) AS SoNguoiThamGia
                FROM SanPham sp
                JOIN DanhMuc dm ON sp.MaDanhMuc = dm.MaDanhMuc
                JOIN NguoiDung nd ON sp.MaNguoiBan = nd.MaNguoiDung
                OUTER APPLY (
                    SELECT TOP 1 p.MaPhienDauGia, p.GiaKhoiDiem, p.BuocGia, p.GiaHienTai, p.GiaMuaNgay,
                           p.ThoiGianBatDau, p.ThoiGianKetThuc, p.TrangThai, p.TrangThaiDuyet
                    FROM PhienDauGia p
                    WHERE p.MaSanPham = sp.MaSanPham
                    ORDER BY p.MaPhienDauGia DESC
                ) pdg
                OUTER APPLY (
                    SELECT SUM(dc.SoTienDatCoc) AS SoTienDatCoc
                    FROM DatCocNguoiDung dc
                    WHERE dc.MaPhienDauGia = pdg.MaPhienDauGia
                      AND dc.MaNguoiDung = nd.MaNguoiDung
                      AND dc.LoaiDatCoc = N'NguoiBanDangSanPham'
                      AND dc.TrangThai = N'DangGiu'
                ) dc
                OUTER APPLY (
                    SELECT TOP 1 i.DuongDanAnh, i.LaAnhChinh
                    FROM HinhAnhSanPham i
                    WHERE i.MaSanPham = sp.MaSanPham
                    ORDER BY ISNULL(i.LaAnhChinh, 0) DESC, ISNULL(i.ThuTuHienThi, 2147483647), i.MaHinhAnh
                ) anh
                OUTER APPLY (
                    SELECT COUNT(*) AS SoLuotTraGia, COUNT(DISTINCT l.MaNguoiDung) AS SoNguoiThamGia
                    FROM LichSuTraGia l
                    WHERE l.MaPhienDauGia = pdg.MaPhienDauGia
                ) thongKe
                WHERE %s
                ORDER BY sp.NgayTao DESC
                OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                """.formatted(where);
        List<Object> queryParams = new ArrayList<>();
        queryParams.add(tyLe);
        queryParams.add(tyLe);
        queryParams.add(tyLe);
        queryParams.addAll(thamSo);
        queryParams.add(trang * kichThuoc);
        queryParams.add(kichThuoc);
        return jdbcTemplate.query(sql, this::mapDong, queryParams.toArray());
    }

    public long dem(
            String tuKhoa,
            String trangThai,
            Integer maDanhMuc,
            Integer maNguoiBan,
            LocalDateTime dangKyTu,
            LocalDateTime dangKyDen,
            LocalDateTime batDauTu,
            LocalDateTime batDauDen,
            LocalDateTime ketThucTu,
            LocalDateTime ketThucDen
    ) {
        List<Object> thamSo = new ArrayList<>();
        String where = taoDieuKien(tuKhoa, trangThai, maDanhMuc, maNguoiBan, dangKyTu, dangKyDen, batDauTu, batDauDen, ketThucTu, ketThucDen, thamSo);
        String sql = """
                SELECT COUNT(*)
                FROM SanPham sp
                JOIN DanhMuc dm ON sp.MaDanhMuc = dm.MaDanhMuc
                JOIN NguoiDung nd ON sp.MaNguoiBan = nd.MaNguoiDung
                OUTER APPLY (
                    SELECT TOP 1 p.MaPhienDauGia, p.ThoiGianBatDau, p.ThoiGianKetThuc, p.TrangThai, p.TrangThaiDuyet
                    FROM PhienDauGia p
                    WHERE p.MaSanPham = sp.MaSanPham
                    ORDER BY p.MaPhienDauGia DESC
                ) pdg
                WHERE %s
                """.formatted(where);
        return jdbcTemplate.queryForObject(sql, Long.class, thamSo.toArray());
    }

    public List<SanPhamDauGiaDto> choDuyet() {
        BigDecimal tyLe = tyLeDatCocHienTai();
        String sql = """
                SELECT v.MaSanPham, v.MaPhienDauGia, v.TenSanPham,
                       anh.DuongDanAnh, anh.LaAnhChinh,
                       v.MaNguoiBan, v.TenNguoiBan, v.TenDanhMuc,
                       v.NgayTao, v.GiaKhoiDiem, v.BuocGia, pdg.GiaHienTai, v.GiaMuaNgay,
                       v.ThoiGianBatDau, v.ThoiGianKetThuc,
                       v.TrangThaiSanPham, pdg.TrangThai AS TrangThaiPhien, v.TrangThaiDuyet,
                       ISNULL(dc.SoTienDatCoc, 0) AS SoDuNguoiBan,
                       CASE WHEN v.GiaKhoiDiem IS NULL THEN NULL ELSE v.GiaKhoiDiem * ? END AS TienDatCocYeuCau,
                       CAST(? AS decimal(8,4)) AS TyLeDatCoc,
                       CASE
                           WHEN v.MaPhienDauGia IS NULL OR v.GiaKhoiDiem IS NULL THEN NULL
                           WHEN ISNULL(dc.SoTienDatCoc, 0) >= v.GiaKhoiDiem * ? THEN CAST(1 AS bit)
                           ELSE CAST(0 AS bit)
                       END AS DuDieuKienDatCoc,
                       0 AS SoLuotTraGia, 0 AS SoNguoiThamGia
                FROM VwAdminSanPhamChoDuyet v
                LEFT JOIN PhienDauGia pdg ON v.MaPhienDauGia = pdg.MaPhienDauGia
                OUTER APPLY (
                    SELECT SUM(dc.SoTienDatCoc) AS SoTienDatCoc
                    FROM DatCocNguoiDung dc
                    WHERE dc.MaPhienDauGia = v.MaPhienDauGia
                      AND dc.MaNguoiDung = v.MaNguoiBan
                      AND dc.LoaiDatCoc = N'NguoiBanDangSanPham'
                      AND dc.TrangThai = N'DangGiu'
                ) dc
                OUTER APPLY (
                    SELECT TOP 1 i.DuongDanAnh, i.LaAnhChinh
                    FROM HinhAnhSanPham i
                    WHERE i.MaSanPham = v.MaSanPham
                    ORDER BY ISNULL(i.LaAnhChinh, 0) DESC, ISNULL(i.ThuTuHienThi, 2147483647), i.MaHinhAnh
                ) anh
                ORDER BY v.NgayTao DESC
                """;
        return jdbcTemplate.query(sql, this::mapDong, tyLe, tyLe, tyLe);
    }

    public ChiTietSanPhamDauGiaDto chiTiet(Integer maSanPham) {
        BigDecimal tyLe = tyLeDatCocHienTai();
        String sql = """
                SELECT sp.MaSanPham, pdg.MaPhienDauGia, sp.TenSanPham, sp.MoTa, sp.TinhTrang,
                       sp.TrangThai AS TrangThaiSanPham, COALESCE(pdg.LyDoTuChoi, sp.LyDoTuChoi) AS LyDoTuChoi, dm.MaDanhMuc, dm.TenDanhMuc,
                       nd.MaNguoiDung AS MaNguoiBan, nd.HoTen AS TenNguoiBan, nd.Email AS EmailNguoiBan,
                       nd.SoDienThoai AS SoDienThoaiNguoiBan, sp.NgayTao,
                       pdg.GiaKhoiDiem, pdg.BuocGia, pdg.GiaHienTai, pdg.GiaMuaNgay,
                       pdg.ThoiGianBatDau, pdg.ThoiGianKetThuc, pdg.TrangThai AS TrangThaiPhien,
                       pdg.TrangThaiDuyet,
                       ISNULL(dc.SoTienDatCoc, 0) AS SoDuNguoiBan,
                       CASE WHEN pdg.GiaKhoiDiem IS NULL THEN NULL ELSE pdg.GiaKhoiDiem * ? END AS TienDatCocYeuCau,
                       CAST(? AS decimal(8,4)) AS TyLeDatCoc,
                       CASE
                           WHEN pdg.MaPhienDauGia IS NULL OR pdg.GiaKhoiDiem IS NULL THEN NULL
                           WHEN ISNULL(dc.SoTienDatCoc, 0) >= pdg.GiaKhoiDiem * ? THEN CAST(1 AS bit)
                           ELSE CAST(0 AS bit)
                       END AS DuDieuKienDatCoc,
                       ISNULL((SELECT COUNT(*) FROM LichSuTraGia WHERE MaPhienDauGia = pdg.MaPhienDauGia), 0) AS SoLuotTraGia,
                       ISNULL((SELECT COUNT(DISTINCT MaNguoiDung) FROM LichSuTraGia WHERE MaPhienDauGia = pdg.MaPhienDauGia), 0) AS SoNguoiThamGia
                FROM SanPham sp
                JOIN DanhMuc dm ON sp.MaDanhMuc = dm.MaDanhMuc
                JOIN NguoiDung nd ON sp.MaNguoiBan = nd.MaNguoiDung
                OUTER APPLY (
                    SELECT TOP 1 p.MaPhienDauGia, p.GiaKhoiDiem, p.BuocGia, p.GiaHienTai, p.GiaMuaNgay,
                           p.ThoiGianBatDau, p.ThoiGianKetThuc, p.TrangThai, p.TrangThaiDuyet, p.LyDoTuChoi
                    FROM PhienDauGia p
                    WHERE p.MaSanPham = sp.MaSanPham
                    ORDER BY p.MaPhienDauGia DESC
                ) pdg
                OUTER APPLY (
                    SELECT SUM(dc.SoTienDatCoc) AS SoTienDatCoc
                    FROM DatCocNguoiDung dc
                    WHERE dc.MaPhienDauGia = pdg.MaPhienDauGia
                      AND dc.MaNguoiDung = nd.MaNguoiDung
                      AND dc.LoaiDatCoc = N'NguoiBanDangSanPham'
                      AND dc.TrangThai = N'DangGiu'
                ) dc
                WHERE sp.MaSanPham = ? AND ISNULL(sp.DaXoa, 0) = 0
                """;
        ChiTietSanPhamDauGiaDto dto = jdbcTemplate.query(sql, this::mapChiTiet, tyLe, tyLe, tyLe, maSanPham)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Khong tim thay san pham"));
        return new ChiTietSanPhamDauGiaDto(
                dto.maSanPham(), dto.maPhienDauGia(), dto.tenSanPham(), dto.moTa(), dto.tinhTrang(),
                dto.trangThaiSanPham(), dto.lyDoTuChoi(), dto.maDanhMuc(), dto.tenDanhMuc(),
                dto.maNguoiBan(), dto.tenNguoiBan(), dto.emailNguoiBan(), dto.soDienThoaiNguoiBan(),
                dto.ngayTao(), dto.giaKhoiDiem(), dto.buocGia(), dto.giaHienTai(), dto.giaMuaNgay(),
                dto.thoiGianBatDau(), dto.thoiGianKetThuc(), dto.trangThaiPhien(), dto.trangThaiDuyet(),
                dto.soDuNguoiBan(), dto.tienDatCocYeuCau(), dto.tyLeDatCoc(), dto.duDieuKienDatCoc(),
                dto.soLuotTraGia(), dto.soNguoiThamGia(), hinhAnh(maSanPham)
        );
    }

    public List<BidSanPhamDauGiaDto> lichSuBid(Integer maSanPham) {
        String sql = """
                SELECT lstg.MaLichSuTraGia, nd.MaNguoiDung, nd.HoTen AS TenNguoiBid, nd.Email AS EmailNguoiBid,
                       lstg.GiaTra, lstg.LoaiTraGia, lstg.ThoiGianTraGia, lstg.DiaChiIp, lstg.ThietBi, lstg.HopLe
                FROM LichSuTraGia lstg
                JOIN NguoiDung nd ON lstg.MaNguoiDung = nd.MaNguoiDung
                JOIN PhienDauGia pdg ON lstg.MaPhienDauGia = pdg.MaPhienDauGia
                WHERE pdg.MaSanPham = ?
                ORDER BY lstg.ThoiGianTraGia DESC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new BidSanPhamDauGiaDto(
                rs.getInt("MaLichSuTraGia"),
                rs.getInt("MaNguoiDung"),
                rs.getString("TenNguoiBid"),
                rs.getString("EmailNguoiBid"),
                rs.getBigDecimal("GiaTra"),
                rs.getString("LoaiTraGia"),
                toLocal(rs.getTimestamp("ThoiGianTraGia")),
                rs.getString("DiaChiIp"),
                rs.getString("ThietBi"),
                rs.getBoolean("HopLe")
        ), maSanPham);
    }

    public DieuKienDatCocDto dieuKienDatCocTheoPhien(Integer maPhienDauGia) {
        BigDecimal tyLe = tyLeDatCocHienTai();
        String sql = """
                SELECT TOP 1 nd.MaNguoiDung, pdg.MaPhienDauGia,
                       ISNULL(dc.SoTienDatCoc, 0) AS SoDuHienCo,
                       ISNULL(pdg.GiaKhoiDiem, 0) AS GiaKhoiDiem
                FROM PhienDauGia pdg
                JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                JOIN NguoiDung nd ON sp.MaNguoiBan = nd.MaNguoiDung
                OUTER APPLY (
                    SELECT SUM(d.SoTienDatCoc) AS SoTienDatCoc
                    FROM DatCocNguoiDung d
                    WHERE d.MaPhienDauGia = pdg.MaPhienDauGia
                      AND d.MaNguoiDung = nd.MaNguoiDung
                      AND d.LoaiDatCoc = N'NguoiBanDangSanPham'
                      AND d.TrangThai = N'DangGiu'
                ) dc
                WHERE pdg.MaPhienDauGia = ?
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            BigDecimal soDu = macDinhKhong(rs.getBigDecimal("SoDuHienCo"));
            BigDecimal yeuCau = macDinhKhong(rs.getBigDecimal("GiaKhoiDiem")).multiply(tyLe).setScale(2, RoundingMode.HALF_UP);
            boolean duDieuKien = soDu.compareTo(yeuCau) >= 0;
            return new DieuKienDatCocDto(
                    rs.getInt("MaNguoiDung"),
                    rs.getInt("MaPhienDauGia"),
                    soDu,
                    yeuCau,
                    tyLe,
                    duDieuKien,
                    "DatCocNguoiDung",
                    duDieuKien ? "Đủ điều kiện đặt cọc 30%." : "Thiếu đặt cọc 30%."
            );
        }, maPhienDauGia).stream().findFirst().orElseThrow(() -> new RuntimeException("Không tìm thấy phiên đấu giá"));
    }

    public void duyet(Integer maPhienDauGia) {
        jdbcTemplate.update("EXEC SpDuyetPhienDauGia ?, ?", ADMIN_MAC_DINH, maPhienDauGia);
        ghiLog("Duyệt phiên đấu giá", "PhienDauGia", maPhienDauGia, "Admin duyệt phiên đấu giá #" + maPhienDauGia);
    }

    public void tuChoi(Integer maPhienDauGia, String lyDo) {
        jdbcTemplate.update("EXEC SpTuChoiPhienDauGia ?, ?, ?", ADMIN_MAC_DINH, maPhienDauGia, lyDo);
        ghiLog("Từ chối phiên đấu giá", "PhienDauGia", maPhienDauGia, "Lý do: " + lyDo);
    }

    public void huyPhien(Integer maPhienDauGia, String lyDo) {
        String trangThai = trangThaiPhien(maPhienDauGia);
        if (!"SapDienRa".equals(trangThai) && !"DangDienRa".equals(trangThai)) {
            throw new RuntimeException("Chỉ được hủy phiên sắp diễn ra hoặc đang diễn ra");
        }
        jdbcTemplate.update("""
                UPDATE PhienDauGia
                SET TrangThai = N'DaHuy', LyDoTuChoi = ?, NgayCapNhat = SYSDATETIME()
                WHERE MaPhienDauGia = ?
                """, lyDo, maPhienDauGia);
        jdbcTemplate.update("""
                INSERT INTO NhatKyHeThong (MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, ThoiGian)
                VALUES (?, N'Hủy phiên đấu giá', N'PhienDauGia', ?, ?, SYSDATETIME())
                """, ADMIN_MAC_DINH, maPhienDauGia, lyDo);
    }

    public void capNhatSanPham(Integer maSanPham, YeuCauCapNhatSanPhamDto yeuCau) {
        int soDong = jdbcTemplate.update("""
                UPDATE SanPham
                SET TenSanPham = COALESCE(NULLIF(?, ''), TenSanPham),
                    MoTa = COALESCE(?, MoTa),
                    TinhTrang = COALESCE(NULLIF(?, ''), TinhTrang),
                    MaDanhMuc = COALESCE(?, MaDanhMuc),
                    NgayCapNhat = SYSDATETIME()
                WHERE MaSanPham = ? AND DaXoa = 0
                """,
                yeuCau.tenSanPham(),
                yeuCau.moTa(),
                yeuCau.tinhTrang(),
                yeuCau.maDanhMuc(),
                maSanPham
        );
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy sản phẩm");
        }
        ghiLog("Cập nhật sản phẩm đấu giá", "SanPham", maSanPham, "Admin cập nhật thông tin an toàn của sản phẩm #" + maSanPham);
    }

    public void capNhatPhien(Integer maPhienDauGia, YeuCauCapNhatPhienDto yeuCau) {
        PhienDangSua phien = layPhienDangSua(maPhienDauGia);
        LocalDateTime hienTai = LocalDateTime.now();
        boolean daKetThuc = "DaKetThuc".equals(phien.trangThai()) || (phien.thoiGianKetThuc() != null && !phien.thoiGianKetThuc().isAfter(hienTai));
        boolean daBatDau = "DangDienRa".equals(phien.trangThai()) || (phien.thoiGianBatDau() != null && !phien.thoiGianBatDau().isAfter(hienTai));
        if (daKetThuc) {
            throw new RuntimeException("Không thể chỉnh sửa phiên đấu giá đã kết thúc");
        }
        if (yeuCau.giaKhoiDiem() != null && daBatDau) {
            throw new RuntimeException("Chỉ được sửa giá khởi điểm khi phiên chưa bắt đầu");
        }
        if (yeuCau.buocGia() != null && yeuCau.buocGia().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Bước giá phải lớn hơn 0");
        }
        if (yeuCau.giaKhoiDiem() != null && yeuCau.giaKhoiDiem().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Giá khởi điểm phải lớn hơn 0");
        }
        if (yeuCau.giaMuaNgay() != null && yeuCau.giaMuaNgay().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Giá mua ngay phải lớn hơn 0");
        }
        LocalDateTime batDauMoi = yeuCau.thoiGianBatDau() == null ? phien.thoiGianBatDau() : yeuCau.thoiGianBatDau();
        LocalDateTime ketThucMoi = yeuCau.thoiGianKetThuc() == null ? phien.thoiGianKetThuc() : yeuCau.thoiGianKetThuc();
        if (batDauMoi != null && ketThucMoi != null && !batDauMoi.isBefore(ketThucMoi)) {
            throw new RuntimeException("Thời gian bắt đầu phải trước thời gian kết thúc");
        }
        BigDecimal giaKhoiDiemMoi = yeuCau.giaKhoiDiem() == null ? phien.giaKhoiDiem() : yeuCau.giaKhoiDiem();
        BigDecimal giaMuaNgayMoi = yeuCau.giaMuaNgay() == null ? phien.giaMuaNgay() : yeuCau.giaMuaNgay();
        if (giaMuaNgayMoi != null && giaKhoiDiemMoi != null && giaMuaNgayMoi.compareTo(giaKhoiDiemMoi) < 0) {
            throw new RuntimeException("Giá mua ngay phải lớn hơn hoặc bằng giá khởi điểm");
        }
        int soDong = jdbcTemplate.update("""
                UPDATE PhienDauGia
                SET GiaKhoiDiem = COALESCE(?, GiaKhoiDiem),
                    BuocGia = COALESCE(?, BuocGia),
                    GiaMuaNgay = COALESCE(?, GiaMuaNgay),
                    ThoiGianBatDau = COALESCE(?, ThoiGianBatDau),
                    ThoiGianKetThuc = COALESCE(?, ThoiGianKetThuc),
                    NgayCapNhat = SYSDATETIME()
                WHERE MaPhienDauGia = ?
                """,
                yeuCau.giaKhoiDiem(),
                yeuCau.buocGia(),
                yeuCau.giaMuaNgay(),
                yeuCau.thoiGianBatDau() == null ? null : Timestamp.valueOf(yeuCau.thoiGianBatDau()),
                yeuCau.thoiGianKetThuc() == null ? null : Timestamp.valueOf(yeuCau.thoiGianKetThuc()),
                maPhienDauGia
        );
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy phiên đấu giá");
        }
        ghiLog("Cập nhật phiên đấu giá", "PhienDauGia", maPhienDauGia, "Admin cập nhật thông tin an toàn của phiên #" + maPhienDauGia);
    }

    public List<SanPhamDauGiaDto> viPham() {
        BigDecimal tyLe = tyLeDatCocHienTai();
        String sql = """
                SELECT TOP (50) sp.MaSanPham, pdg.MaPhienDauGia, sp.TenSanPham,
                       anh.DuongDanAnh, anh.LaAnhChinh,
                       nd.MaNguoiDung AS MaNguoiBan, nd.HoTen AS TenNguoiBan, dm.TenDanhMuc,
                       sp.NgayTao, pdg.GiaKhoiDiem, pdg.BuocGia, pdg.GiaHienTai, pdg.GiaMuaNgay,
                       pdg.ThoiGianBatDau, pdg.ThoiGianKetThuc,
                       sp.TrangThai AS TrangThaiSanPham, pdg.TrangThai AS TrangThaiPhien, pdg.TrangThaiDuyet,
                       ISNULL(dc.SoTienDatCoc, 0) AS SoDuNguoiBan,
                       CASE WHEN pdg.GiaKhoiDiem IS NULL THEN NULL ELSE pdg.GiaKhoiDiem * ? END AS TienDatCocYeuCau,
                       CAST(? AS decimal(8,4)) AS TyLeDatCoc,
                       CASE
                           WHEN pdg.MaPhienDauGia IS NULL OR pdg.GiaKhoiDiem IS NULL THEN NULL
                           WHEN ISNULL(dc.SoTienDatCoc, 0) >= pdg.GiaKhoiDiem * ? THEN CAST(1 AS bit)
                           ELSE CAST(0 AS bit)
                       END AS DuDieuKienDatCoc,
                       ISNULL(thongKe.SoLuotTraGia, 0) AS SoLuotTraGia,
                       ISNULL(thongKe.SoNguoiThamGia, 0) AS SoNguoiThamGia
                FROM SanPham sp
                JOIN DanhMuc dm ON sp.MaDanhMuc = dm.MaDanhMuc
                JOIN NguoiDung nd ON sp.MaNguoiBan = nd.MaNguoiDung
                OUTER APPLY (
                    SELECT TOP 1 p.MaPhienDauGia, p.GiaKhoiDiem, p.BuocGia, p.GiaHienTai, p.GiaMuaNgay,
                           p.ThoiGianBatDau, p.ThoiGianKetThuc, p.TrangThai, p.TrangThaiDuyet
                    FROM PhienDauGia p
                    WHERE p.MaSanPham = sp.MaSanPham
                    ORDER BY p.MaPhienDauGia DESC
                ) pdg
                OUTER APPLY (
                    SELECT SUM(d.SoTienDatCoc) AS SoTienDatCoc
                    FROM DatCocNguoiDung d
                    WHERE d.MaPhienDauGia = pdg.MaPhienDauGia
                      AND d.MaNguoiDung = nd.MaNguoiDung
                      AND d.LoaiDatCoc = N'NguoiBanDangSanPham'
                      AND d.TrangThai = N'DangGiu'
                ) dc
                OUTER APPLY (
                    SELECT TOP 1 i.DuongDanAnh, i.LaAnhChinh
                    FROM HinhAnhSanPham i
                    WHERE i.MaSanPham = sp.MaSanPham
                    ORDER BY ISNULL(i.LaAnhChinh, 0) DESC, ISNULL(i.ThuTuHienThi, 2147483647), i.MaHinhAnh
                ) anh
                OUTER APPLY (
                    SELECT COUNT(*) AS SoLuotTraGia, COUNT(DISTINCT l.MaNguoiDung) AS SoNguoiThamGia
                    FROM LichSuTraGia l
                    WHERE l.MaPhienDauGia = pdg.MaPhienDauGia
                ) thongKe
                WHERE sp.DaXoa = 0
                  AND (
                      sp.TrangThai IN (N'TuChoi', N'DaAn')
                      OR pdg.TrangThaiDuyet = N'TuChoi'
                      OR pdg.TrangThai IN (N'DaHuy', N'ThatBai', N'TuChoi')
                  )
                ORDER BY sp.NgayTao DESC
                """;
        return jdbcTemplate.query(sql, this::mapDong, tyLe, tyLe, tyLe);
    }

    public List<String> trangThai() {
        return List.of("ChoDuyet", "SapDienRa", "DangDienRa", "DaKetThuc", "TuChoi", "DaHuy", "ThatBai");
    }

    public List<DanhMucLuaChonDto> danhMuc() {
        return jdbcTemplate.query(
                "SELECT MaDanhMuc, TenDanhMuc FROM DanhMuc WHERE DaXoa = 0 ORDER BY TenDanhMuc",
                (rs, rowNum) -> new DanhMucLuaChonDto(rs.getInt("MaDanhMuc"), rs.getString("TenDanhMuc"))
        );
    }

    public List<NguoiBanLuaChonDto> nguoiBan() {
        return jdbcTemplate.query("""
                SELECT DISTINCT nd.MaNguoiDung, nd.HoTen
                FROM SanPham sp
                JOIN NguoiDung nd ON sp.MaNguoiBan = nd.MaNguoiDung
                WHERE sp.DaXoa = 0
                ORDER BY nd.HoTen
                """, (rs, rowNum) -> new NguoiBanLuaChonDto(rs.getInt("MaNguoiDung"), rs.getString("HoTen")));
    }

    private String taoDieuKien(
            String tuKhoa,
            String trangThai,
            Integer maDanhMuc,
            Integer maNguoiBan,
            LocalDateTime dangKyTu,
            LocalDateTime dangKyDen,
            LocalDateTime batDauTu,
            LocalDateTime batDauDen,
            LocalDateTime ketThucTu,
            LocalDateTime ketThucDen,
            List<Object> thamSo
    ) {
        StringBuilder where = new StringBuilder("ISNULL(sp.DaXoa, 0) = 0");
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            where.append(" AND (sp.TenSanPham LIKE ? OR nd.HoTen LIKE ? OR dm.TenDanhMuc LIKE ?) ");
            String mau = "%" + tuKhoa.trim() + "%";
            thamSo.add(mau);
            thamSo.add(mau);
            thamSo.add(mau);
        }
        if (maDanhMuc != null) {
            where.append(" AND dm.MaDanhMuc = ? ");
            thamSo.add(maDanhMuc);
        }
        if (maNguoiBan != null) {
            where.append(" AND nd.MaNguoiDung = ? ");
            thamSo.add(maNguoiBan);
        }
        if (trangThai != null && !trangThai.isBlank()) {
            switch (trangThai) {
                case "Pending", "ChoDuyet" -> where.append(" AND (sp.TrangThai = N'ChoDuyet' OR pdg.TrangThaiDuyet = N'ChoDuyet') ");
                case "Upcoming", "SapDienRa" -> where.append(" AND pdg.TrangThai = N'SapDienRa' ");
                case "Active", "DangDienRa" -> where.append(" AND pdg.TrangThai = N'DangDienRa' ");
                case "Ended", "DaKetThuc" -> where.append(" AND pdg.TrangThai = N'DaKetThuc' ");
                case "Rejected", "TuChoi" -> where.append(" AND (sp.TrangThai = N'TuChoi' OR pdg.TrangThaiDuyet = N'TuChoi' OR pdg.TrangThai = N'TuChoi') ");
                case "Cancelled", "DaHuy" -> where.append(" AND pdg.TrangThai = N'DaHuy' ");
                case "ThatBai" -> where.append(" AND pdg.TrangThai = N'ThatBai' ");
                default -> {
                }
            }
        }
        themKhoang(where, thamSo, "sp.NgayTao", dangKyTu, dangKyDen);
        themKhoang(where, thamSo, "pdg.ThoiGianBatDau", batDauTu, batDauDen);
        themKhoang(where, thamSo, "pdg.ThoiGianKetThuc", ketThucTu, ketThucDen);
        return where.toString();
    }

    private void themKhoang(StringBuilder where, List<Object> thamSo, String cot, LocalDateTime tu, LocalDateTime den) {
        if (tu != null) {
            where.append(" AND ").append(cot).append(" >= ? ");
            thamSo.add(Timestamp.valueOf(tu));
        }
        if (den != null) {
            where.append(" AND ").append(cot).append(" <= ? ");
            thamSo.add(Timestamp.valueOf(den));
        }
    }

    private SanPhamDauGiaDto mapDong(ResultSet rs, int rowNum) throws SQLException {
        return new SanPhamDauGiaDto(
                rs.getInt("MaSanPham"),
                layIntNullable(rs, "MaPhienDauGia"),
                rs.getString("TenSanPham"),
                rs.getString("DuongDanAnh"),
                rs.getObject("LaAnhChinh", Boolean.class),
                rs.getInt("MaNguoiBan"),
                rs.getString("TenNguoiBan"),
                rs.getString("TenDanhMuc"),
                toLocal(rs.getTimestamp("NgayTao")),
                rs.getBigDecimal("GiaKhoiDiem"),
                rs.getBigDecimal("BuocGia"),
                rs.getBigDecimal("GiaHienTai"),
                rs.getBigDecimal("GiaMuaNgay"),
                toLocal(rs.getTimestamp("ThoiGianBatDau")),
                toLocal(rs.getTimestamp("ThoiGianKetThuc")),
                rs.getString("TrangThaiSanPham"),
                rs.getString("TrangThaiPhien"),
                rs.getString("TrangThaiDuyet"),
                macDinhKhong(rs.getBigDecimal("SoDuNguoiBan")),
                rs.getBigDecimal("TienDatCocYeuCau"),
                macDinhKhong(rs.getBigDecimal("TyLeDatCoc")),
                rs.getObject("DuDieuKienDatCoc", Boolean.class),
                rs.getInt("SoLuotTraGia"),
                rs.getInt("SoNguoiThamGia")
        );
    }

    private ChiTietSanPhamDauGiaDto mapChiTiet(ResultSet rs, int rowNum) throws SQLException {
        return new ChiTietSanPhamDauGiaDto(
                rs.getInt("MaSanPham"),
                layIntNullable(rs, "MaPhienDauGia"),
                rs.getString("TenSanPham"),
                rs.getString("MoTa"),
                rs.getString("TinhTrang"),
                rs.getString("TrangThaiSanPham"),
                rs.getString("LyDoTuChoi"),
                rs.getInt("MaDanhMuc"),
                rs.getString("TenDanhMuc"),
                rs.getInt("MaNguoiBan"),
                rs.getString("TenNguoiBan"),
                rs.getString("EmailNguoiBan"),
                rs.getString("SoDienThoaiNguoiBan"),
                toLocal(rs.getTimestamp("NgayTao")),
                rs.getBigDecimal("GiaKhoiDiem"),
                rs.getBigDecimal("BuocGia"),
                rs.getBigDecimal("GiaHienTai"),
                rs.getBigDecimal("GiaMuaNgay"),
                toLocal(rs.getTimestamp("ThoiGianBatDau")),
                toLocal(rs.getTimestamp("ThoiGianKetThuc")),
                rs.getString("TrangThaiPhien"),
                rs.getString("TrangThaiDuyet"),
                macDinhKhong(rs.getBigDecimal("SoDuNguoiBan")),
                rs.getBigDecimal("TienDatCocYeuCau"),
                macDinhKhong(rs.getBigDecimal("TyLeDatCoc")),
                rs.getObject("DuDieuKienDatCoc", Boolean.class),
                rs.getInt("SoLuotTraGia"),
                rs.getInt("SoNguoiThamGia"),
                List.of()
        );
    }

    private List<String> hinhAnh(Integer maSanPham) {
        return jdbcTemplate.query(
                "SELECT DuongDanAnh FROM HinhAnhSanPham WHERE MaSanPham = ? ORDER BY LaAnhChinh DESC, ThuTuHienThi ASC",
                (rs, rowNum) -> rs.getString("DuongDanAnh"),
                maSanPham
        );
    }

    private PhienDangSua layPhienDangSua(Integer maPhienDauGia) {
        String sql = """
                SELECT MaPhienDauGia, TrangThai, GiaKhoiDiem, GiaMuaNgay, ThoiGianBatDau, ThoiGianKetThuc
                FROM PhienDauGia
                WHERE MaPhienDauGia = ?
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new PhienDangSua(
                rs.getInt("MaPhienDauGia"),
                rs.getString("TrangThai"),
                rs.getBigDecimal("GiaKhoiDiem"),
                rs.getBigDecimal("GiaMuaNgay"),
                toLocal(rs.getTimestamp("ThoiGianBatDau")),
                toLocal(rs.getTimestamp("ThoiGianKetThuc"))
        ), maPhienDauGia).stream().findFirst().orElseThrow(() -> new RuntimeException("Không tìm thấy phiên đấu giá"));
    }

    private String trangThaiPhien(Integer maPhienDauGia) {
        return jdbcTemplate.query(
                "SELECT TrangThai FROM PhienDauGia WHERE MaPhienDauGia = ?",
                (rs, rowNum) -> rs.getString("TrangThai"),
                maPhienDauGia
        ).stream().findFirst().orElseThrow(() -> new RuntimeException("Không tìm thấy phiên đấu giá"));
    }

    private BigDecimal tyLeDatCocHienTai() {
        try {
            List<String> giaTri = jdbcTemplate.query("""
                    SELECT TOP 1 GiaTri
                    FROM CauHinhHeThong
                    WHERE LOWER(Khoa) LIKE '%datcoc%' OR LOWER(Khoa) LIKE '%deposit%'
                    ORDER BY MaCauHinh DESC
                    """, (rs, rowNum) -> rs.getString("GiaTri"));
            if (!giaTri.isEmpty() && giaTri.getFirst() != null && !giaTri.getFirst().isBlank()) {
                BigDecimal tyLe = new BigDecimal(giaTri.getFirst().replace("%", "").trim());
                return tyLe.compareTo(BigDecimal.ONE) > 0 ? tyLe.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP) : tyLe;
            }
        } catch (RuntimeException ignored) {
            return TY_LE_DAT_COC_MAC_DINH;
        }
        return TY_LE_DAT_COC_MAC_DINH;
    }

    private void ghiLog(String hanhDong, String doiTuong, Integer maDoiTuong, String noiDung) {
        jdbcTemplate.update("""
                INSERT INTO NhatKyHeThong (MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, ThoiGian)
                VALUES (?, ?, ?, ?, ?, SYSDATETIME())
                """, ADMIN_MAC_DINH, hanhDong, doiTuong, maDoiTuong, noiDung);
    }

    private BigDecimal macDinhKhong(BigDecimal giaTri) {
        return giaTri == null ? BigDecimal.ZERO : giaTri;
    }

    private Integer layIntNullable(ResultSet rs, String cot) throws SQLException {
        int value = rs.getInt(cot);
        return rs.wasNull() ? null : value;
    }

    private LocalDateTime toLocal(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private record PhienDangSua(
            Integer maPhienDauGia,
            String trangThai,
            BigDecimal giaKhoiDiem,
            BigDecimal giaMuaNgay,
            LocalDateTime thoiGianBatDau,
            LocalDateTime thoiGianKetThuc
    ) {
    }
}
