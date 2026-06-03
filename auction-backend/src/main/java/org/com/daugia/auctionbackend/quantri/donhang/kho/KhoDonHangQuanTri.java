package org.com.daugia.auctionbackend.quantri.donhang.kho;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.donhang.dto.ChiTietDonHangItemDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.ChiTietDonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.DonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.EscrowDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.GiaoDichThanhToanDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.GiaoDichViNguoiDungDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.NguoiDungDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.NhatKyDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.KyQuyDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.SanPhamPhienDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.ThanhToanDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.ThongKeDonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.ThongTinDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.TranhChapDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.VanChuyenDonHangDto;
import org.springframework.dao.DataAccessException;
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
import java.util.Locale;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class KhoDonHangQuanTri {

    private static final BigDecimal TY_LE_DAT_COC_MONG_MUON = new BigDecimal("30");
    private static final BigDecimal TY_LE_BOI_THUONG = new BigDecimal("20");
    private static final BigDecimal TY_LE_PHI_QUAN_LY = new BigDecimal("10");

    private static final List<String> TRANG_THAI_DON_HANG_MAC_DINH = List.of(
            "ChoThanhToan", "DaThanhToan", "ChoGiaoHang", "DangGiaoHang",
            "DaGiaoHang", "HoanTat", "TranhChap", "HoanTien", "DaHuy"
    );

    private final JdbcTemplate jdbcTemplate;

    public long dem(String tuKhoa, String trangThaiDonHang, String trangThaiThanhToan, LocalDateTime tuNgay, LocalDateTime denNgay) {
        List<Object> thamSo = new ArrayList<>();
        String where = taoDieuKien(tuKhoa, trangThaiDonHang, trangThaiThanhToan, tuNgay, denNgay, thamSo);
        String sql = """
                SELECT COUNT(*)
                FROM DonHang dh
                JOIN NguoiDung nm ON dh.MaNguoiMua = nm.MaNguoiDung
                JOIN NguoiDung nb ON dh.MaNguoiBan = nb.MaNguoiDung
                WHERE %s
                """.formatted(where);
        return jdbcTemplate.queryForObject(sql, Long.class, thamSo.toArray());
    }

    public List<DonHangQuanTriDto> timKiem(
            String tuKhoa,
            String trangThaiDonHang,
            String trangThaiThanhToan,
            LocalDateTime tuNgay,
            LocalDateTime denNgay,
            int trang,
            int kichThuoc
    ) {
        List<Object> thamSo = new ArrayList<>();
        String where = taoDieuKien(tuKhoa, trangThaiDonHang, trangThaiThanhToan, tuNgay, denNgay, thamSo);
        String sql = """
                SELECT dh.MaDonHang,
                       nm.MaNguoiDung AS MaNguoiMua, nm.HoTen AS TenNguoiMua, nm.Email AS EmailNguoiMua,
                       nm.SoDienThoai AS SdtNguoiMua, nm.TrangThai AS TrangThaiNguoiMua, nm.DiemUyTin AS DiemNguoiMua,
                       nb.MaNguoiDung AS MaNguoiBan, nb.HoTen AS TenNguoiBan, nb.Email AS EmailNguoiBan,
                       nb.SoDienThoai AS SdtNguoiBan, nb.TrangThai AS TrangThaiNguoiBan, nb.DiemUyTin AS DiemNguoiBan,
                       spx.TenSanPham AS SanPham,
                       dh.TongTien, dh.TrangThai AS TrangThaiDonHang,
                       ttx.TrangThai AS TrangThaiThanhToan,
                       ex.TrangThai AS TrangThaiEscrow,
                       vcx.TrangThai AS TrangThaiVanChuyen,
                       dh.NgayDatHang, dh.NgayCapNhat
                FROM DonHang dh
                JOIN NguoiDung nm ON dh.MaNguoiMua = nm.MaNguoiDung
                JOIN NguoiDung nb ON dh.MaNguoiBan = nb.MaNguoiDung
                OUTER APPLY (
                    SELECT TOP (1) sp.TenSanPham
                    FROM ChiTietDonHang ctdh
                    JOIN PhienDauGia pdg ON ctdh.MaPhienDauGia = pdg.MaPhienDauGia
                    JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                    WHERE ctdh.MaDonHang = dh.MaDonHang
                    ORDER BY ctdh.MaChiTiet
                ) spx
                OUTER APPLY (
                    SELECT TOP (1) TrangThai
                    FROM ThanhToan
                    WHERE MaDonHang = dh.MaDonHang
                    ORDER BY ISNULL(NgayCapNhat, NgayTao) DESC, MaThanhToan DESC
                ) ttx
                OUTER APPLY (
                    SELECT TOP (1) TrangThai
                    FROM Escrow
                    WHERE MaDonHang = dh.MaDonHang
                    ORDER BY MaEscrow DESC
                ) ex
                OUTER APPLY (
                    SELECT TOP (1) TrangThai
                    FROM VanChuyen
                    WHERE MaDonHang = dh.MaDonHang
                    ORDER BY ISNULL(NgayCapNhat, NgayTao) DESC, MaVanChuyen DESC
                ) vcx
                WHERE %s
                ORDER BY dh.NgayDatHang DESC, dh.MaDonHang DESC
                OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                """.formatted(where);
        thamSo.add(trang * kichThuoc);
        thamSo.add(kichThuoc);
        return jdbcTemplate.query(sql, this::mapDanhSach, thamSo.toArray());
    }

    public ChiTietDonHangQuanTriDto chiTiet(Integer maDonHang) {
        String sql = """
                SELECT dh.MaDonHang, dh.TenNguoiNhan, dh.SoDienThoai, dh.DiaChi,
                       dh.TrangThai, dh.TongTien, dh.NgayDatHang, dh.NgayCapNhat,
                       nm.MaNguoiDung AS MaNguoiMua, nm.HoTen AS TenNguoiMua, nm.Email AS EmailNguoiMua,
                       nm.SoDienThoai AS SdtNguoiMua, nm.TrangThai AS TrangThaiNguoiMua, nm.DiemUyTin AS DiemNguoiMua,
                       nb.MaNguoiDung AS MaNguoiBan, nb.HoTen AS TenNguoiBan, nb.Email AS EmailNguoiBan,
                       nb.SoDienThoai AS SdtNguoiBan, nb.TrangThai AS TrangThaiNguoiBan, nb.DiemUyTin AS DiemNguoiBan
                FROM DonHang dh
                JOIN NguoiDung nm ON dh.MaNguoiMua = nm.MaNguoiDung
                JOIN NguoiDung nb ON dh.MaNguoiBan = nb.MaNguoiDung
                WHERE dh.MaDonHang = ?
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapChiTietChinh(rs), maDonHang)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));
    }

    public ThongKeDonHangQuanTriDto thongKe() {
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM DonHang) AS TongDonHang,
                    (SELECT COUNT(*) FROM DonHang WHERE TrangThai IN (N'ChoThanhToan', N'ChoThanhToanOnline', N'ChoXuLyThanhToan')) AS ChoThanhToan,
                    (SELECT COUNT(*) FROM DonHang WHERE TrangThai IN (N'DaThanhToan', N'ChoGiaoHang', N'DangGiaoHang', N'DaGiaoHang', N'HoanTat')) AS DaThanhToan,
                    (SELECT COUNT(*) FROM DonHang WHERE TrangThai IN (N'DangGiaoHang', N'DangGiao')) AS DangGiao,
                    (SELECT COUNT(*) FROM DonHang WHERE TrangThai IN (N'HoanTat', N'DaHoanThanh')) AS HoanThanh,
                    (SELECT COUNT(DISTINCT MaDonHang) FROM TranhChap) AS CoTranhChap,
                    (SELECT ISNULL(SUM(TongTien), 0) FROM DonHang WHERE TrangThai IN (N'DaThanhToan', N'ChoGiaoHang', N'DangGiaoHang', N'DaGiaoHang', N'HoanTat')) AS TongGmv,
                    (SELECT ISNULL(SUM(SoTien) * 0.02, 0) FROM ThanhToan WHERE TrangThai = N'ThanhCong') AS DoanhThuPhiNenTang,
                    (SELECT ISNULL(SUM(SoTien), 0) FROM Escrow WHERE TrangThai IN (N'DangGiu', N'TranhChap', N'ChoGiaiNgan')) AS EscrowDangGiu
                """;
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new ThongKeDonHangQuanTriDto(
                rs.getLong("TongDonHang"),
                rs.getLong("ChoThanhToan"),
                rs.getLong("DaThanhToan"),
                rs.getLong("DangGiao"),
                rs.getLong("HoanThanh"),
                rs.getLong("CoTranhChap"),
                macDinhKhong(rs.getBigDecimal("TongGmv")),
                macDinhKhong(rs.getBigDecimal("DoanhThuPhiNenTang")),
                macDinhKhong(rs.getBigDecimal("EscrowDangGiu"))
        ));
    }

    public List<String> layTrangThaiDonHang() {
        List<String> trangThai = jdbcTemplate.query("""
                SELECT DISTINCT TrangThai
                FROM DonHang
                WHERE TrangThai IS NOT NULL
                ORDER BY TrangThai
                """, (rs, rowNum) -> rs.getString("TrangThai"));
        return trangThai.isEmpty() ? TRANG_THAI_DON_HANG_MAC_DINH : trangThai;
    }

    public List<String> layTrangThaiThanhToan() {
        return layTrangThaiBang("ThanhToan");
    }

    public List<String> layTrangThaiEscrow() {
        return layTrangThaiBang("Escrow");
    }

    public List<String> layTrangThaiVanChuyen() {
        return layTrangThaiBang("VanChuyen");
    }

    public String layTrangThaiHienTai(Integer maDonHang) {
        return jdbcTemplate.query("""
                        SELECT TrangThai
                        FROM DonHang
                        WHERE MaDonHang = ?
                        """, (rs, rowNum) -> rs.getString("TrangThai"), maDonHang)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));
    }

    public void capNhatTrangThai(Integer maAdmin, Integer maDonHang, String trangThaiMoi, String lyDo, String ghiChuNoiBo) {
        int soDong = jdbcTemplate.update("""
                UPDATE DonHang
                SET TrangThai = ?, NgayCapNhat = SYSDATETIME()
                WHERE MaDonHang = ?
                """, trangThaiMoi, maDonHang);
        if (soDong == 0) {
            throw new RuntimeException("Không tìm thấy đơn hàng");
        }
        ghiLog(maAdmin, "Cập nhật trạng thái đơn hàng", "DonHang", maDonHang,
                noiDungLog("Admin cập nhật trạng thái đơn hàng sang " + trangThaiMoi, lyDo, ghiChuNoiBo));
    }

    public boolean hoanTienBangProcedure(Integer maAdmin, Integer maDonHang, BigDecimal soTienHoan, String lyDo, String ghiChuNoiBo) {
        DuLieuProcedure duLieu = duLieuProcedure(maAdmin, maDonHang, soTienHoan, lyDo, ghiChuNoiBo);
        boolean daGoi = goiProcedureNeuPhuHop("SpHoanTienEscrow", duLieu);
        if (daGoi) {
            ghiLog(maAdmin, "Hoàn tiền escrow", "DonHang", maDonHang, noiDungLog("Admin hoàn tiền escrow " + soTienHoan, lyDo, ghiChuNoiBo));
        }
        return daGoi;
    }

    public boolean giaiNganBangProcedure(Integer maAdmin, Integer maDonHang, String lyDo, String ghiChuNoiBo) {
        DuLieuProcedure duLieu = duLieuProcedure(maAdmin, maDonHang, null, lyDo, ghiChuNoiBo);
        boolean daGoi = goiProcedureNeuPhuHop("SpGiaiNganEscrow", duLieu);
        if (daGoi) {
            ghiLog(maAdmin, "Giải ngân escrow", "DonHang", maDonHang, noiDungLog("Admin giải ngân escrow", lyDo, ghiChuNoiBo));
        }
        return daGoi;
    }

    public void ghiLogThaoTacTaiChinhKhongGoiProcedure(Integer maAdmin, Integer maDonHang, String hanhDong, String lyDo, String ghiChuNoiBo) {
        ghiLog(maAdmin, hanhDong, "DonHang", maDonHang, noiDungLog("Không tìm thấy procedure phù hợp để tự động xử lý tài chính", lyDo, ghiChuNoiBo));
    }

    public void hoanTienThuCong(Integer maAdmin, Integer maDonHang, BigDecimal soTienHoan, String lyDo, String ghiChuNoiBo) {
        jdbcTemplate.update("""
                UPDATE ThanhToan
                SET TrangThai = N'HoanTien', NgayCapNhat = SYSDATETIME()
                WHERE MaDonHang = ?
                """, maDonHang);
        jdbcTemplate.update("""
                UPDATE Escrow
                SET TrangThai = N'DaHoanTien', NgayHoanTien = COALESCE(NgayHoanTien, SYSDATETIME())
                WHERE MaDonHang = ? AND TrangThai IN (N'DangGiu', N'ChoHoanTien', N'TranhChap')
                """, maDonHang);
        jdbcTemplate.update("""
                UPDATE DonHang
                SET TrangThai = N'HoanTien', NgayCapNhat = SYSDATETIME()
                WHERE MaDonHang = ?
                """, maDonHang);
        ghiGiaoDichViHoanTien(maDonHang, soTienHoan, lyDo);
        ghiLog(maAdmin, "Hoàn tiền đơn hàng", "DonHang", maDonHang,
                noiDungLog("Admin hoàn tiền đơn hàng " + soTienHoan, lyDo, ghiChuNoiBo));
    }

    public void huyDon(Integer maAdmin, Integer maDonHang, String lyDo, String ghiChuNoiBo) {
        int soDong = jdbcTemplate.update("""
                UPDATE DonHang
                SET TrangThai = N'DaHuy', NgayCapNhat = SYSDATETIME()
                WHERE MaDonHang = ? AND TrangThai NOT IN (N'HoanTat', N'HoanThanh', N'DaHoanThanh')
                """, maDonHang);
        if (soDong == 0) {
            throw new RuntimeException("Không thể hủy đơn hàng ở trạng thái hiện tại");
        }
        ghiLog(maAdmin, "Hủy đơn hàng", "DonHang", maDonHang,
                noiDungLog("Admin hủy đơn hàng", lyDo, ghiChuNoiBo));
    }

    public void capNhatVanChuyen(
            Integer maAdmin,
            Integer maDonHang,
            String donViVanChuyen,
            String maVanDon,
            String trangThai,
            LocalDateTime ngayGui,
            LocalDateTime ngayGiaoDuKien,
            LocalDateTime ngayGiaoThanhCong,
            String ghiChuNoiBo
    ) {
        Integer maVanChuyen = jdbcTemplate.query("""
                        SELECT TOP (1) MaVanChuyen
                        FROM VanChuyen
                        WHERE MaDonHang = ?
                        ORDER BY ISNULL(NgayCapNhat, NgayTao) DESC, MaVanChuyen DESC
                        """, (rs, rowNum) -> rs.getInt("MaVanChuyen"), maDonHang)
                .stream()
                .findFirst()
                .orElse(null);
        if (maVanChuyen == null) {
            jdbcTemplate.update("""
                    INSERT INTO VanChuyen (MaDonHang, DonViVanChuyen, MaVanDon, TrangThai, NgayGui, NgayGiaoDuKien, NgayGiaoThanhCong, NgayTao, NgayCapNhat)
                    VALUES (?, ?, ?, ?, ?, ?, ?, SYSDATETIME(), SYSDATETIME())
                    """, maDonHang, donViVanChuyen, maVanDon, trangThai, toTimestamp(ngayGui), toTimestamp(ngayGiaoDuKien), toTimestamp(ngayGiaoThanhCong));
            maVanChuyen = jdbcTemplate.queryForObject("SELECT MAX(MaVanChuyen) FROM VanChuyen WHERE MaDonHang = ?", Integer.class, maDonHang);
        } else {
            jdbcTemplate.update("""
                    UPDATE VanChuyen
                    SET DonViVanChuyen = ?, MaVanDon = ?, TrangThai = ?,
                        NgayGui = ?, NgayGiaoDuKien = ?, NgayGiaoThanhCong = ?, NgayCapNhat = SYSDATETIME()
                    WHERE MaVanChuyen = ?
                    """, donViVanChuyen, maVanDon, trangThai, toTimestamp(ngayGui), toTimestamp(ngayGiaoDuKien), toTimestamp(ngayGiaoThanhCong), maVanChuyen);
        }
        if ("DangGiaoHang".equals(trangThai) || "DangVanChuyen".equals(trangThai)) {
            capNhatTrangThai(maAdmin, maDonHang, "DangGiaoHang", "Cập nhật vận chuyển", ghiChuNoiBo);
        } else if ("DaGiaoHang".equals(trangThai) || "DaGiao".equals(trangThai)) {
            capNhatTrangThai(maAdmin, maDonHang, "DaGiaoHang", "Cập nhật vận chuyển", ghiChuNoiBo);
        }
        ghiLog(maAdmin, "Cập nhật vận chuyển", "VanChuyen", maVanChuyen,
                noiDungLog("Admin cập nhật vận chuyển sang " + trangThai, null, ghiChuNoiBo));
    }

    public void giaiNganThuCong(Integer maAdmin, Integer maDonHang, String lyDo, String ghiChuNoiBo) {
        jdbcTemplate.update("""
                UPDATE Escrow
                SET TrangThai = N'DaGiaiNgan', NgayGiaiNgan = COALESCE(NgayGiaiNgan, SYSDATETIME())
                WHERE MaDonHang = ? AND TrangThai IN (N'DangGiu', N'ChoGiaiNgan')
                """, maDonHang);
        String trangThai = layTrangThaiHienTai(maDonHang);
        if ("DaGiaoHang".equals(trangThai) || "DaGiao".equals(trangThai)) {
            jdbcTemplate.update("""
                    UPDATE DonHang
                    SET TrangThai = N'HoanTat', NgayCapNhat = SYSDATETIME()
                    WHERE MaDonHang = ?
                    """, maDonHang);
        }
        ghiLog(maAdmin, "Giải ngân escrow", "DonHang", maDonHang,
                noiDungLog("Admin giải ngân escrow", lyDo, ghiChuNoiBo));
    }

    public KyQuyDonHangDto kyQuyDonHang(Integer maDonHang) {
        return kyQuy(maDonHang);
    }

    public TomTatEscrowDonHang layTomTatEscrow(Integer maDonHang) {
        EscrowTong escrowTong = tongEscrow(maDonHang);
        return new TomTatEscrowDonHang(escrowTong.soTien(), escrowTong.trangThai());
    }

    public String layTrangThaiThanhToanGanNhat(Integer maDonHang) {
        return jdbcTemplate.query("""
                        SELECT TOP (1) TrangThai
                        FROM ThanhToan
                        WHERE MaDonHang = ?
                        ORDER BY ISNULL(NgayCapNhat, NgayTao) DESC, MaThanhToan DESC
                        """, (rs, rowNum) -> rs.getString("TrangThai"), maDonHang)
                .stream()
                .findFirst()
                .orElse(null);
    }

    private ChiTietDonHangQuanTriDto mapChiTietChinh(ResultSet rs) throws SQLException {
        Integer maDonHang = rs.getInt("MaDonHang");
        return new ChiTietDonHangQuanTriDto(
                new ThongTinDonHangDto(
                        maDonHang,
                        rs.getString("TenNguoiNhan"),
                        rs.getString("SoDienThoai"),
                        rs.getString("DiaChi"),
                        rs.getString("TrangThai"),
                        rs.getBigDecimal("TongTien"),
                        toLocal(rs.getTimestamp("NgayDatHang")),
                        toLocal(rs.getTimestamp("NgayCapNhat"))
                ),
                chiTietDonHang(maDonHang),
                nguoiDung(rs, "NguoiMua"),
                nguoiDung(rs, "NguoiBan"),
                sanPhamPhien(maDonHang),
                thanhToan(maDonHang),
                giaoDichThanhToan(maDonHang),
                giaoDichViNguoiDung(maDonHang),
                escrow(maDonHang),
                vanChuyen(maDonHang),
                tranhChap(maDonHang),
                nhatKy(maDonHang),
                kyQuy(maDonHang)
        );
    }

    private List<ChiTietDonHangItemDto> chiTietDonHang(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT ctdh.MaChiTiet, ctdh.MaPhienDauGia, sp.MaSanPham, sp.TenSanPham,
                       ctdh.DonGia, ctdh.SoLuong
                FROM ChiTietDonHang ctdh
                JOIN PhienDauGia pdg ON ctdh.MaPhienDauGia = pdg.MaPhienDauGia
                JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                WHERE ctdh.MaDonHang = ?
                ORDER BY ctdh.MaChiTiet
                """, (rs, rowNum) -> new ChiTietDonHangItemDto(
                rs.getInt("MaChiTiet"),
                rs.getInt("MaPhienDauGia"),
                rs.getInt("MaSanPham"),
                rs.getString("TenSanPham"),
                rs.getBigDecimal("DonGia"),
                rs.getInt("SoLuong")
        ), maDonHang);
    }

    private List<SanPhamPhienDonHangDto> sanPhamPhien(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT ctdh.MaChiTiet, ctdh.SoLuong, ctdh.DonGia,
                       sp.MaSanPham, sp.TenSanPham, sp.TrangThai AS TrangThaiSanPham,
                       pdg.MaPhienDauGia, pdg.GiaKhoiDiem, pdg.GiaHienTai, pdg.TrangThai AS TrangThaiPhien,
                       pdg.ThoiGianBatDau, pdg.ThoiGianKetThuc,
                       kq.MaKetQua, kq.GiaKetThuc, kq.TrangThai AS TrangThaiKetQua, kq.NgayKetThuc,
                       nd.HoTen AS NguoiThangDauGia,
                       anh.DuongDanAnh AS AnhSanPham
                FROM ChiTietDonHang ctdh
                JOIN PhienDauGia pdg ON ctdh.MaPhienDauGia = pdg.MaPhienDauGia
                JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                LEFT JOIN KetQuaDauGia kq ON kq.MaPhienDauGia = pdg.MaPhienDauGia
                LEFT JOIN NguoiDung nd ON nd.MaNguoiDung = kq.MaNguoiThang
                OUTER APPLY (
                    SELECT TOP (1) DuongDanAnh
                    FROM HinhAnhSanPham
                    WHERE MaSanPham = sp.MaSanPham
                    ORDER BY ISNULL(LaAnhChinh, 0) DESC, ISNULL(ThuTuHienThi, 9999), MaHinhAnh
                ) anh
                WHERE ctdh.MaDonHang = ?
                ORDER BY ctdh.MaChiTiet
                """, (rs, rowNum) -> new SanPhamPhienDonHangDto(
                rs.getInt("MaChiTiet"),
                rs.getInt("MaSanPham"),
                rs.getString("TenSanPham"),
                rs.getString("AnhSanPham"),
                rs.getString("TrangThaiSanPham"),
                rs.getInt("MaPhienDauGia"),
                rs.getBigDecimal("GiaKhoiDiem"),
                rs.getBigDecimal("GiaHienTai"),
                rs.getString("TrangThaiPhien"),
                toLocal(rs.getTimestamp("ThoiGianBatDau")),
                toLocal(rs.getTimestamp("ThoiGianKetThuc")),
                layIntNullable(rs, "MaKetQua"),
                rs.getBigDecimal("GiaKetThuc"),
                rs.getString("TrangThaiKetQua"),
                toLocal(rs.getTimestamp("NgayKetThuc")),
                rs.getInt("SoLuong"),
                rs.getBigDecimal("DonGia"),
                rs.getString("NguoiThangDauGia")
        ), maDonHang);
    }

    private List<ThanhToanDonHangDto> thanhToan(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT MaThanhToan, PhuongThuc, TrangThai, SoTien, ThoiGianThanhToan, NgayTao, NgayCapNhat
                FROM ThanhToan
                WHERE MaDonHang = ?
                ORDER BY ISNULL(NgayCapNhat, NgayTao) DESC, MaThanhToan DESC
                """, (rs, rowNum) -> new ThanhToanDonHangDto(
                rs.getInt("MaThanhToan"),
                rs.getString("PhuongThuc"),
                rs.getString("TrangThai"),
                rs.getBigDecimal("SoTien"),
                toLocal(rs.getTimestamp("ThoiGianThanhToan")),
                toLocal(rs.getTimestamp("NgayTao")),
                toLocal(rs.getTimestamp("NgayCapNhat"))
        ), maDonHang);
    }

    private List<GiaoDichThanhToanDonHangDto> giaoDichThanhToan(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT gdt.MaGiaoDich, gdt.MaThanhToan, gdt.MaGiaoDichCong, gdt.SoTien,
                       gdt.TrangThai, gdt.NoiDung, gdt.ThoiGian
                FROM GiaoDichThanhToan gdt
                JOIN ThanhToan tt ON gdt.MaThanhToan = tt.MaThanhToan
                WHERE tt.MaDonHang = ?
                ORDER BY gdt.ThoiGian DESC, gdt.MaGiaoDich DESC
                """, (rs, rowNum) -> new GiaoDichThanhToanDonHangDto(
                rs.getInt("MaGiaoDich"),
                rs.getInt("MaThanhToan"),
                rs.getString("MaGiaoDichCong"),
                rs.getBigDecimal("SoTien"),
                rs.getString("TrangThai"),
                rs.getString("NoiDung"),
                toLocal(rs.getTimestamp("ThoiGian"))
        ), maDonHang);
    }

    private List<GiaoDichViNguoiDungDonHangDto> giaoDichViNguoiDung(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT gdv.MaGiaoDichVi, gdv.MaNguoiDung, nd.HoTen, gdv.LoaiGiaoDich,
                       gdv.SoTien, gdv.SoDuSauGiaoDich, gdv.TrangThai, gdv.NoiDung,
                       gdv.MaThamChieu, gdv.NgayTao
                FROM GiaoDichViNguoiDung gdv
                JOIN NguoiDung nd ON gdv.MaNguoiDung = nd.MaNguoiDung
                JOIN DonHang dh ON dh.MaDonHang = ?
                WHERE gdv.MaThamChieu = dh.MaDonHang
                   OR gdv.MaNguoiDung IN (dh.MaNguoiMua, dh.MaNguoiBan)
                      AND (
                          gdv.MaThamChieu IN (SELECT MaThanhToan FROM ThanhToan WHERE MaDonHang = dh.MaDonHang)
                          OR gdv.MaThamChieu IN (SELECT MaEscrow FROM Escrow WHERE MaDonHang = dh.MaDonHang)
                          OR gdv.NoiDung LIKE '%' + CAST(dh.MaDonHang AS varchar(20)) + '%'
                      )
                ORDER BY gdv.NgayTao DESC, gdv.MaGiaoDichVi DESC
                """, (rs, rowNum) -> new GiaoDichViNguoiDungDonHangDto(
                rs.getInt("MaGiaoDichVi"),
                rs.getInt("MaNguoiDung"),
                rs.getString("HoTen"),
                rs.getString("LoaiGiaoDich"),
                rs.getBigDecimal("SoTien"),
                rs.getBigDecimal("SoDuSauGiaoDich"),
                rs.getString("TrangThai"),
                rs.getString("NoiDung"),
                layIntNullable(rs, "MaThamChieu"),
                toLocal(rs.getTimestamp("NgayTao"))
        ), maDonHang);
    }

    private List<EscrowDonHangDto> escrow(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT MaEscrow, SoTien, TrangThai, NgayGiuTien, NgayGiaiNgan, NgayHoanTien, GhiChu
                FROM Escrow
                WHERE MaDonHang = ?
                ORDER BY MaEscrow DESC
                """, (rs, rowNum) -> new EscrowDonHangDto(
                rs.getInt("MaEscrow"),
                rs.getBigDecimal("SoTien"),
                rs.getString("TrangThai"),
                toLocal(rs.getTimestamp("NgayGiuTien")),
                toLocal(rs.getTimestamp("NgayGiaiNgan")),
                toLocal(rs.getTimestamp("NgayHoanTien")),
                rs.getString("GhiChu")
        ), maDonHang);
    }

    private List<VanChuyenDonHangDto> vanChuyen(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT MaVanChuyen, DonViVanChuyen, MaVanDon, TrangThai,
                       NgayGui, NgayGiaoDuKien, NgayGiaoThanhCong, NgayTao, NgayCapNhat
                FROM VanChuyen
                WHERE MaDonHang = ?
                ORDER BY ISNULL(NgayCapNhat, NgayTao) DESC, MaVanChuyen DESC
                """, (rs, rowNum) -> new VanChuyenDonHangDto(
                rs.getInt("MaVanChuyen"),
                rs.getString("DonViVanChuyen"),
                rs.getString("MaVanDon"),
                rs.getString("TrangThai"),
                toLocal(rs.getTimestamp("NgayGui")),
                toLocal(rs.getTimestamp("NgayGiaoDuKien")),
                toLocal(rs.getTimestamp("NgayGiaoThanhCong")),
                toLocal(rs.getTimestamp("NgayTao")),
                toLocal(rs.getTimestamp("NgayCapNhat"))
        ), maDonHang);
    }

    private List<TranhChapDonHangDto> tranhChap(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT tc.MaTranhChap, nk.HoTen AS NguoiKhieuNai, nbk.HoTen AS NguoiBiKhieuNai,
                       tc.LyDo, tc.TrangThai, tc.KetQuaXuLy, tc.GhiChuXuLy, tc.NgayTao, tc.NgayXuLy
                FROM TranhChap tc
                LEFT JOIN NguoiDung nk ON tc.MaNguoiKhieuNai = nk.MaNguoiDung
                LEFT JOIN NguoiDung nbk ON tc.MaNguoiBiKhieuNai = nbk.MaNguoiDung
                WHERE tc.MaDonHang = ?
                ORDER BY tc.NgayTao DESC
                """, (rs, rowNum) -> new TranhChapDonHangDto(
                rs.getInt("MaTranhChap"),
                rs.getString("NguoiKhieuNai"),
                rs.getString("NguoiBiKhieuNai"),
                rs.getString("LyDo"),
                rs.getString("TrangThai"),
                rs.getString("KetQuaXuLy"),
                rs.getString("GhiChuXuLy"),
                toLocal(rs.getTimestamp("NgayTao")),
                toLocal(rs.getTimestamp("NgayXuLy"))
        ), maDonHang);
    }

    private List<NhatKyDonHangDto> nhatKy(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT TOP (50) MaLog, MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, DiaChiIp, ThoiGian
                FROM NhatKyHeThong
                WHERE (DoiTuong = N'DonHang' AND MaDoiTuong = ?)
                   OR (DoiTuong = N'ThanhToan' AND MaDoiTuong IN (SELECT MaThanhToan FROM ThanhToan WHERE MaDonHang = ?))
                   OR (DoiTuong = N'Escrow' AND MaDoiTuong IN (SELECT MaEscrow FROM Escrow WHERE MaDonHang = ?))
                   OR (DoiTuong = N'VanChuyen' AND MaDoiTuong IN (SELECT MaVanChuyen FROM VanChuyen WHERE MaDonHang = ?))
                   OR (DoiTuong = N'TranhChap' AND MaDoiTuong IN (SELECT MaTranhChap FROM TranhChap WHERE MaDonHang = ?))
                ORDER BY ThoiGian DESC, MaLog DESC
                """, (rs, rowNum) -> new NhatKyDonHangDto(
                rs.getInt("MaLog"),
                layIntNullable(rs, "MaNguoiThucHien"),
                rs.getString("HanhDong"),
                rs.getString("DoiTuong"),
                layIntNullable(rs, "MaDoiTuong"),
                rs.getString("NoiDungChiTiet"),
                rs.getString("DiaChiIp"),
                toLocal(rs.getTimestamp("ThoiGian"))
        ), maDonHang, maDonHang, maDonHang, maDonHang, maDonHang);
    }

    private KyQuyDonHangDto kyQuy(Integer maDonHang) {
        DonHangKyQuy donHang = thongTinKyQuyDonHang(maDonHang);
        TienCoc tienCocNguoiMua = tienCocNguoiDung(maDonHang, donHang.maNguoiMua());
        TienCoc tienCocNguoiBan = tienCocNguoiDung(maDonHang, donHang.maNguoiBan());
        EscrowTong escrowTong = tongEscrow(maDonHang);
        BigDecimal tienCocTheoFunction = tinhDatCocTheoFunction(donHang.giaTriCoSo());
        BigDecimal tyLeCauHinh = layTyLeCauHinh();
        BigDecimal tyLeDb = tienCocTheoFunction != null
                ? tyLeTuSoTien(donHang.giaTriCoSo(), tienCocTheoFunction)
                : tyLeTuDatCoc(tienCocNguoiMua, tienCocNguoiBan);
        BigDecimal tyLeHienThi = giaTriDauTienKhacNull(tyLeDb, tyLeCauHinh, TY_LE_DAT_COC_MONG_MUON);
        BigDecimal tienCocYeuCau = tienCocTheoFunction != null
                ? tienCocTheoFunction
                : tinhTheoTyLe(donHang.giaTriCoSo(), tyLeHienThi);
        BigDecimal soTienBoiThuong = tinhTheoTyLe(donHang.giaTriCoSo(), TY_LE_BOI_THUONG);
        BigDecimal phiQuanLy = tinhTheoTyLe(donHang.giaTriCoSo(), TY_LE_PHI_QUAN_LY);
        List<String> ghiChu = new ArrayList<>();

        if (tienCocNguoiMua.soTien().compareTo(BigDecimal.ZERO) <= 0) {
            ghiChu.add("Chưa có dữ liệu đặt cọc người mua.");
        }
        if (tienCocNguoiBan.soTien().compareTo(BigDecimal.ZERO) <= 0) {
            ghiChu.add("Chưa có dữ liệu đặt cọc người bán.");
        }

        return new KyQuyDonHangDto(
                donHang.giaTriCoSo(),
                TY_LE_DAT_COC_MONG_MUON,
                tyLeCauHinh,
                tyLeDb,
                tyLeHienThi,
                tienCocYeuCau,
                tienCocNguoiMua.soTien(),
                tienCocNguoiMua.trangThai(),
                tienCocNguoiBan.soTien(),
                tienCocNguoiBan.trangThai(),
                escrowTong.soTien(),
                escrowTong.trangThai(),
                soTienBoiThuong,
                phiQuanLy,
                "Tiền cọc yêu cầu = tỷ lệ cọc x giá trị cơ sở; bồi thường = 20% giá trị cơ sở; phí quản lý = 10% giá trị cơ sở.",
                ghiChu
        );
    }

    private DonHangKyQuy thongTinKyQuyDonHang(Integer maDonHang) {
        return jdbcTemplate.query("""
                        SELECT MaDonHang, MaNguoiMua, MaNguoiBan, ISNULL(TongTien, 0) AS GiaTriCoSo
                        FROM DonHang
                        WHERE MaDonHang = ?
                        """, (rs, rowNum) -> new DonHangKyQuy(
                        rs.getInt("MaDonHang"),
                        rs.getInt("MaNguoiMua"),
                        rs.getInt("MaNguoiBan"),
                        macDinhKhong(rs.getBigDecimal("GiaTriCoSo"))
                ), maDonHang)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));
    }

    private TienCoc tienCocNguoiDung(Integer maDonHang, Integer maNguoiDung) {
        return jdbcTemplate.query("""
                        SELECT ISNULL(SUM(dc.SoTienDatCoc), 0) AS SoTien,
                               MAX(dc.TrangThai) AS TrangThai,
                               MAX(dc.TyLeDatCoc) AS TyLeDatCoc
                        FROM DatCocNguoiDung dc
                        WHERE dc.MaNguoiDung = ?
                          AND dc.MaPhienDauGia IN (
                              SELECT MaPhienDauGia
                              FROM ChiTietDonHang
                              WHERE MaDonHang = ?
                          )
                        """, (rs, rowNum) -> new TienCoc(
                        macDinhKhong(rs.getBigDecimal("SoTien")),
                        rs.getString("TrangThai"),
                        rs.getBigDecimal("TyLeDatCoc")
                ), maNguoiDung, maDonHang)
                .stream()
                .findFirst()
                .orElse(new TienCoc(BigDecimal.ZERO, null, null));
    }

    private EscrowTong tongEscrow(Integer maDonHang) {
        return jdbcTemplate.query("""
                        SELECT ISNULL(SUM(SoTien), 0) AS SoTien, MAX(TrangThai) AS TrangThai
                        FROM Escrow
                        WHERE MaDonHang = ?
                        """, (rs, rowNum) -> new EscrowTong(
                        macDinhKhong(rs.getBigDecimal("SoTien")),
                        rs.getString("TrangThai")
                ), maDonHang)
                .stream()
                .findFirst()
                .orElse(new EscrowTong(BigDecimal.ZERO, null));
    }

    private BigDecimal layTyLeCauHinh() {
        try {
            return jdbcTemplate.query("""
                            SELECT TOP (1) GiaTri
                            FROM CauHinhHeThong
                            WHERE LOWER(Khoa) IN (
                                'ty_le_dat_coc', 'tyledatcoc', 'deposit_rate',
                                'ty_le_ky_quy', 'tylekyquy', 'escrow_deposit_rate'
                            )
                            ORDER BY NgayCapNhat DESC, MaCauHinh DESC
                            """, (rs, rowNum) -> parseTyLe(rs.getString("GiaTri")))
                    .stream()
                    .findFirst()
                    .orElse(null);
        } catch (DataAccessException ignored) {
            return null;
        }
    }

    private BigDecimal tinhDatCocTheoFunction(BigDecimal giaTriCoSo) {
        if (giaTriCoSo == null || giaTriCoSo.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        try {
            if (functionTonTai("FnTinhDatCocYeuCau30")) {
                return jdbcTemplate.queryForObject("SELECT dbo.FnTinhDatCocYeuCau30(?)", BigDecimal.class, giaTriCoSo);
            }
            return null;
        } catch (DataAccessException ignored) {
            return null;
        }
    }

    private boolean functionTonTai(String tenFunction) {
        try {
            Integer soLuong = jdbcTemplate.queryForObject("""
                    SELECT COUNT(*)
                    FROM sys.objects
                    WHERE name = ? AND type IN ('FN', 'IF', 'TF', 'FS', 'FT')
                    """, Integer.class, tenFunction);
            return soLuong != null && soLuong > 0;
        } catch (DataAccessException ignored) {
            return false;
        }
    }

    private BigDecimal parseTyLe(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            String normalized = value.replaceAll("[^0-9,.-]", "").replace(',', '.');
            if (normalized.isBlank()) {
                return null;
            }
            BigDecimal tyLe = new BigDecimal(normalized);
            return tyLe.compareTo(BigDecimal.ONE) <= 0 ? tyLe.multiply(new BigDecimal("100")) : tyLe;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private BigDecimal tyLeTuDatCoc(TienCoc nguoiMua, TienCoc nguoiBan) {
        if (nguoiMua.tyLeDatCoc() != null && nguoiMua.tyLeDatCoc().compareTo(BigDecimal.ZERO) > 0) {
            return nguoiMua.tyLeDatCoc();
        }
        if (nguoiBan.tyLeDatCoc() != null && nguoiBan.tyLeDatCoc().compareTo(BigDecimal.ZERO) > 0) {
            return nguoiBan.tyLeDatCoc();
        }
        return null;
    }

    private BigDecimal tyLeTuSoTien(BigDecimal giaTriCoSo, BigDecimal soTien) {
        if (giaTriCoSo == null || soTien == null || giaTriCoSo.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return soTien.multiply(new BigDecimal("100")).divide(giaTriCoSo, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal tinhTheoTyLe(BigDecimal coSo, BigDecimal tyLe) {
        if (coSo == null || tyLe == null) {
            return BigDecimal.ZERO;
        }
        return coSo.multiply(tyLe).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal giaTriDauTienKhacNull(BigDecimal... values) {
        for (BigDecimal value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private String taoDieuKien(
            String tuKhoa,
            String trangThaiDonHang,
            String trangThaiThanhToan,
            LocalDateTime tuNgay,
            LocalDateTime denNgay,
            List<Object> thamSo
    ) {
        StringBuilder where = new StringBuilder("1 = 1");
        if (trangThaiDonHang != null && !trangThaiDonHang.isBlank()) {
            where.append(" AND dh.TrangThai = ? ");
            thamSo.add(trangThaiDonHang.trim());
        }
        if (trangThaiThanhToan != null && !trangThaiThanhToan.isBlank()) {
            where.append(" AND EXISTS (SELECT 1 FROM ThanhToan tt WHERE tt.MaDonHang = dh.MaDonHang AND tt.TrangThai = ?) ");
            thamSo.add(trangThaiThanhToan.trim());
        }
        if (tuNgay != null) {
            where.append(" AND dh.NgayDatHang >= ? ");
            thamSo.add(Timestamp.valueOf(tuNgay));
        }
        if (denNgay != null) {
            where.append(" AND dh.NgayDatHang <= ? ");
            thamSo.add(Timestamp.valueOf(denNgay));
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            where.append("""
                     AND (nm.HoTen LIKE ? OR nm.Email LIKE ?
                          OR EXISTS (
                              SELECT 1
                              FROM ChiTietDonHang ctdh
                              JOIN PhienDauGia pdg ON ctdh.MaPhienDauGia = pdg.MaPhienDauGia
                              JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                              WHERE ctdh.MaDonHang = dh.MaDonHang AND sp.TenSanPham LIKE ?
                          )
                    """);
            String mau = "%" + tuKhoa.trim() + "%";
            thamSo.add(mau);
            thamSo.add(mau);
            thamSo.add(mau);
            Integer so = parseInt(tuKhoa);
            if (so != null) {
                where.append(" OR dh.MaDonHang = ? ");
                thamSo.add(so);
            }
            where.append(") ");
        }
        return where.toString();
    }

    private DonHangQuanTriDto mapDanhSach(ResultSet rs, int rowNum) throws SQLException {
        return new DonHangQuanTriDto(
                rs.getInt("MaDonHang"),
                nguoiDung(rs, "NguoiMua"),
                nguoiDung(rs, "NguoiBan"),
                rs.getString("SanPham"),
                rs.getBigDecimal("TongTien"),
                rs.getString("TrangThaiDonHang"),
                rs.getString("TrangThaiThanhToan"),
                rs.getString("TrangThaiEscrow"),
                rs.getString("TrangThaiVanChuyen"),
                toLocal(rs.getTimestamp("NgayDatHang")),
                toLocal(rs.getTimestamp("NgayCapNhat"))
        );
    }

    private NguoiDungDonHangDto nguoiDung(ResultSet rs, String hauTo) throws SQLException {
        Integer maNguoiDung = layIntNullable(rs, "Ma" + hauTo);
        if (maNguoiDung == null) {
            return null;
        }
        return new NguoiDungDonHangDto(
                maNguoiDung,
                rs.getString("Ten" + hauTo),
                rs.getString("Email" + hauTo),
                rs.getString("Sdt" + hauTo),
                rs.getString("TrangThai" + hauTo),
                rs.getBigDecimal("Diem" + hauTo)
        );
    }

    private List<String> layTrangThaiBang(String tenBang) {
        return jdbcTemplate.query(
                "SELECT DISTINCT TrangThai FROM " + tenBang + " WHERE TrangThai IS NOT NULL ORDER BY TrangThai",
                (rs, rowNum) -> rs.getString("TrangThai")
        );
    }

    private boolean goiProcedureNeuPhuHop(String tenProcedure, DuLieuProcedure duLieu) {
        List<String> thamSo = layThamSoProcedure(tenProcedure);
        if (thamSo.isEmpty()) {
            return false;
        }
        List<Object> giaTri = new ArrayList<>();
        for (String tenThamSo : thamSo) {
            Object value = giaTriThamSo(tenThamSo, duLieu);
            if (value == GiaTriKhongHoTro.INSTANCE || value == null) {
                return false;
            }
            giaTri.add(value);
        }
        String cauLenh = "EXEC " + tenProcedure + " " + thamSo.stream()
                .map(ten -> ten + " = ?")
                .collect(Collectors.joining(", "));
        jdbcTemplate.update(cauLenh, giaTri.toArray());
        return true;
    }

    private List<String> layThamSoProcedure(String tenProcedure) {
        return jdbcTemplate.query("""
                SELECT p.name
                FROM sys.parameters p
                JOIN sys.objects o ON p.object_id = o.object_id
                WHERE o.type IN ('P', 'PC') AND o.name = ?
                ORDER BY p.parameter_id
                """, (rs, rowNum) -> rs.getString("name"), tenProcedure);
    }

    private DuLieuProcedure duLieuProcedure(Integer maAdmin, Integer maDonHang, BigDecimal soTienNhap, String lyDo, String ghiChuNoiBo) {
        return jdbcTemplate.query("""
                        SELECT dh.MaDonHang, dh.MaNguoiMua, dh.MaNguoiBan,
                               ex.MaEscrow, ex.SoTien AS SoTienEscrow
                        FROM DonHang dh
                        OUTER APPLY (
                            SELECT TOP (1) MaEscrow, SoTien
                            FROM Escrow
                            WHERE MaDonHang = dh.MaDonHang
                            ORDER BY MaEscrow DESC
                        ) ex
                        WHERE dh.MaDonHang = ?
                        """, (rs, rowNum) -> new DuLieuProcedure(
                        maAdmin,
                        rs.getInt("MaDonHang"),
                        layIntNullable(rs, "MaEscrow"),
                        rs.getInt("MaNguoiMua"),
                        rs.getInt("MaNguoiBan"),
                        soTienNhap == null ? rs.getBigDecimal("SoTienEscrow") : soTienNhap,
                        lyDo,
                        ghiChuNoiBo
                ), maDonHang)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));
    }

    private Object giaTriThamSo(String tenThamSo, DuLieuProcedure duLieu) {
        String normalized = tenThamSo.replace("@", "").toLowerCase(Locale.ROOT);
        if (normalized.contains("maadmin") || normalized.contains("quantri") || normalized.contains("nguoithuchien")) {
            return duLieu.maAdmin();
        }
        if (normalized.contains("madonhang")) {
            return duLieu.maDonHang();
        }
        if (normalized.contains("maescrow")) {
            return duLieu.maEscrow();
        }
        if (normalized.contains("manguoimua")) {
            return duLieu.maNguoiMua();
        }
        if (normalized.contains("manguoiban")) {
            return duLieu.maNguoiBan();
        }
        if (normalized.contains("sotien")) {
            return duLieu.soTien();
        }
        if (normalized.contains("lydo")) {
            return duLieu.lyDo();
        }
        if (normalized.contains("ghichu") || normalized.contains("noidung")) {
            return duLieu.ghiChuNoiBo();
        }
        return GiaTriKhongHoTro.INSTANCE;
    }

    private void ghiLog(Integer maAdmin, String hanhDong, String doiTuong, Integer maDoiTuong, String noiDung) {
        jdbcTemplate.update("""
                INSERT INTO NhatKyHeThong (MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, ThoiGian)
                VALUES (?, ?, ?, ?, ?, SYSDATETIME())
                """, maAdmin, hanhDong, doiTuong, maDoiTuong, noiDung);
    }

    private void ghiGiaoDichViHoanTien(Integer maDonHang, BigDecimal soTienHoan, String lyDo) {
        try {
            jdbcTemplate.update("""
                    INSERT INTO GiaoDichViNguoiDung (MaNguoiDung, LoaiGiaoDich, SoTien, TrangThai, NoiDung, MaThamChieu, NgayTao)
                    SELECT MaNguoiMua, N'HoanTien', ?, N'ThanhCong', ?, MaDonHang, SYSDATETIME()
                    FROM DonHang
                    WHERE MaDonHang = ?
                    """, soTienHoan, lyDo == null || lyDo.isBlank() ? "Hoàn tiền đơn hàng" : lyDo.trim(), maDonHang);
        } catch (DataAccessException ignored) {
        }
    }

    private String noiDungLog(String noiDung, String lyDo, String ghiChuNoiBo) {
        StringBuilder builder = new StringBuilder(noiDung);
        if (lyDo != null && !lyDo.isBlank()) {
            builder.append(" | Lý do: ").append(lyDo.trim());
        }
        if (ghiChuNoiBo != null && !ghiChuNoiBo.isBlank()) {
            builder.append(" | Ghi chú nội bộ: ").append(ghiChuNoiBo.trim());
        }
        return builder.toString();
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

    private Timestamp toTimestamp(LocalDateTime value) {
        return value == null ? null : Timestamp.valueOf(value);
    }

    private BigDecimal macDinhKhong(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public record TomTatEscrowDonHang(
            BigDecimal soTien,
            String trangThai
    ) {
    }

    private record DonHangKyQuy(
            Integer maDonHang,
            Integer maNguoiMua,
            Integer maNguoiBan,
            BigDecimal giaTriCoSo
    ) {
    }

    private record TienCoc(
            BigDecimal soTien,
            String trangThai,
            BigDecimal tyLeDatCoc
    ) {
    }

    private record EscrowTong(
            BigDecimal soTien,
            String trangThai
    ) {
    }

    private record DuLieuProcedure(
            Integer maAdmin,
            Integer maDonHang,
            Integer maEscrow,
            Integer maNguoiMua,
            Integer maNguoiBan,
            BigDecimal soTien,
            String lyDo,
            String ghiChuNoiBo
    ) {
    }

    private enum GiaTriKhongHoTro {
        INSTANCE
    }
}
