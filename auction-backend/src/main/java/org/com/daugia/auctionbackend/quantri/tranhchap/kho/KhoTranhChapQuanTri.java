package org.com.daugia.auctionbackend.quantri.tranhchap.kho;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.BangChungTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.ChiTietTranhChapQuanTriDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.EscrowTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.GiaoDichTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.KyQuyTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.NhatKyTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.SanPhamPhienTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.ThanhToanTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.ThongKeTranhChapQuanTriDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.ThongTinDonHangTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.ThongTinNguoiDungTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.TranhChapQuanTriDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.VanChuyenTranhChapDto;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class KhoTranhChapQuanTri {

    private static final BigDecimal TY_LE_DAT_COC_MONG_MUON = new BigDecimal("30");
    private static final BigDecimal TY_LE_BOI_THUONG = new BigDecimal("20");
    private static final BigDecimal TY_LE_PHI_QUAN_LY = new BigDecimal("10");

    private final JdbcTemplate jdbcTemplate;

    public List<String> layTrangThai() {
        return jdbcTemplate.query("""
                SELECT DISTINCT TrangThai
                FROM TranhChap
                WHERE TrangThai IS NOT NULL
                ORDER BY TrangThai
                """, (rs, rowNum) -> rs.getString("TrangThai"));
    }

    public long dem(String tuKhoa, String trangThai, LocalDateTime tuNgay, LocalDateTime denNgay) {
        List<Object> thamSo = new ArrayList<>();
        String where = taoDieuKien(tuKhoa, trangThai, tuNgay, denNgay, thamSo);
        String sql = """
                SELECT COUNT(*)
                FROM TranhChap tc
                JOIN DonHang dh ON tc.MaDonHang = dh.MaDonHang
                JOIN NguoiDung nk ON tc.MaNguoiKhieuNai = nk.MaNguoiDung
                LEFT JOIN NguoiDung nbk ON tc.MaNguoiBiKhieuNai = nbk.MaNguoiDung
                WHERE %s
                """.formatted(where);
        return jdbcTemplate.queryForObject(sql, Long.class, thamSo.toArray());
    }

    public List<TranhChapQuanTriDto> timKiem(
            String tuKhoa,
            String trangThai,
            LocalDateTime tuNgay,
            LocalDateTime denNgay,
            int trang,
            int kichThuoc
    ) {
        List<Object> thamSo = new ArrayList<>();
        String where = taoDieuKien(tuKhoa, trangThai, tuNgay, denNgay, thamSo);
        String sql = """
                SELECT tc.MaTranhChap, tc.MaDonHang,
                       nk.HoTen AS NguoiKhieuNai, nk.Email AS EmailNguoiKhieuNai,
                       nbk.HoTen AS NguoiBiKhieuNai, nbk.Email AS EmailNguoiBiKhieuNai,
                       spx.TenSanPham AS SanPhamLienQuan,
                       tc.LyDo, tc.TrangThai, tc.NgayTao, tc.NgayXuLy,
                       CASE
                           WHEN tc.TrangThai IN (N'ChoXuLy', N'DangXuLy') AND tc.NgayTao <= DATEADD(day, -3, SYSDATETIME()) THEN N'Cao'
                           WHEN tc.TrangThai IN (N'ChoXuLy', N'DangXuLy') THEN N'TrungBinh'
                           ELSE N'Thap'
                       END AS MucDoUuTien
                FROM TranhChap tc
                JOIN DonHang dh ON tc.MaDonHang = dh.MaDonHang
                JOIN NguoiDung nk ON tc.MaNguoiKhieuNai = nk.MaNguoiDung
                LEFT JOIN NguoiDung nbk ON tc.MaNguoiBiKhieuNai = nbk.MaNguoiDung
                OUTER APPLY (
                    SELECT TOP (1) sp.TenSanPham
                    FROM ChiTietDonHang ctdh
                    JOIN PhienDauGia pdg ON ctdh.MaPhienDauGia = pdg.MaPhienDauGia
                    JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                    WHERE ctdh.MaDonHang = tc.MaDonHang
                    ORDER BY ctdh.MaChiTiet
                ) spx
                WHERE %s
                ORDER BY tc.NgayTao DESC, tc.MaTranhChap DESC
                OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
                """.formatted(where);
        thamSo.add(trang * kichThuoc);
        thamSo.add(kichThuoc);
        return jdbcTemplate.query(sql, this::mapDanhSach, thamSo.toArray());
    }

    public ChiTietTranhChapQuanTriDto chiTiet(Integer id) {
        String sql = """
                SELECT tc.MaTranhChap, tc.MaDonHang, tc.LyDo, tc.TrangThai, tc.MaAdminXuLy,
                       tc.KetQuaXuLy, tc.GhiChuXuLy, tc.NgayTao, tc.NgayXuLy,
                       dh.TrangThai AS TrangThaiDonHang, dh.TongTien, dh.TenNguoiNhan,
                       dh.SoDienThoai, dh.DiaChi, dh.NgayDatHang, dh.NgayCapNhat,
                       nk.MaNguoiDung AS MaNguoiKhieuNai, nk.HoTen AS TenNguoiKhieuNai,
                       nk.Email AS EmailNguoiKhieuNai, nk.SoDienThoai AS SdtNguoiKhieuNai,
                       nk.TrangThai AS TrangThaiNguoiKhieuNai, nk.DiemUyTin AS DiemNguoiKhieuNai,
                       nbk.MaNguoiDung AS MaNguoiBiKhieuNai, nbk.HoTen AS TenNguoiBiKhieuNai,
                       nbk.Email AS EmailNguoiBiKhieuNai, nbk.SoDienThoai AS SdtNguoiBiKhieuNai,
                       nbk.TrangThai AS TrangThaiNguoiBiKhieuNai, nbk.DiemUyTin AS DiemNguoiBiKhieuNai,
                       nm.MaNguoiDung AS MaNguoiMua, nm.HoTen AS TenNguoiMua,
                       nm.Email AS EmailNguoiMua, nm.SoDienThoai AS SdtNguoiMua,
                       nm.TrangThai AS TrangThaiNguoiMua, nm.DiemUyTin AS DiemNguoiMua,
                       nb.MaNguoiDung AS MaNguoiBan, nb.HoTen AS TenNguoiBan,
                       nb.Email AS EmailNguoiBan, nb.SoDienThoai AS SdtNguoiBan,
                       nb.TrangThai AS TrangThaiNguoiBan, nb.DiemUyTin AS DiemNguoiBan
                FROM TranhChap tc
                JOIN DonHang dh ON tc.MaDonHang = dh.MaDonHang
                JOIN NguoiDung nk ON tc.MaNguoiKhieuNai = nk.MaNguoiDung
                LEFT JOIN NguoiDung nbk ON tc.MaNguoiBiKhieuNai = nbk.MaNguoiDung
                JOIN NguoiDung nm ON dh.MaNguoiMua = nm.MaNguoiDung
                JOIN NguoiDung nb ON dh.MaNguoiBan = nb.MaNguoiDung
                WHERE tc.MaTranhChap = ?
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapChiTiet(rs), id)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tranh chấp"));
    }

    public ThongKeTranhChapQuanTriDto thongKe() {
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM TranhChap) AS TongTranhChap,
                    (SELECT COUNT(*) FROM TranhChap WHERE TrangThai = N'ChoXuLy') AS DangChoXuLy,
                    (SELECT COUNT(*) FROM TranhChap WHERE TrangThai = N'DangXuLy') AS DangXuLy,
                    (SELECT COUNT(*) FROM TranhChap WHERE TrangThai = N'DaXuLy') AS DaXuLy,
                    (SELECT COUNT(*) FROM TranhChap WHERE TrangThai = N'DaHuy') AS DaHuy,
                    (SELECT COUNT(*) FROM TranhChap WHERE NgayTao >= DATEADD(day, -7, SYSDATETIME())) AS TrongBayNgay,
                    (SELECT CASE WHEN COUNT(*) = 0 THEN 0 ELSE
                        CAST((SELECT COUNT(*) FROM TranhChap) AS decimal(18,2)) * 100 / COUNT(*)
                     END FROM DonHang) AS TyLeTranhChap,
                    (SELECT CASE WHEN COUNT(*) = 0 THEN 0 ELSE
                        CAST((SELECT COUNT(*) FROM TranhChap WHERE TrangThai = N'DaXuLy') AS decimal(18,2)) * 100 / COUNT(*)
                     END FROM TranhChap) AS TyLeDaXuLy,
                    (SELECT ISNULL(SUM(SoTienBoiThuong), 0) FROM DatCocNguoiDung WHERE TrangThai = N'DaKhauTru') AS TongTienBoiThuong,
                    (SELECT ISNULL(SUM(SoTienPhiQuanLy), 0) FROM DatCocNguoiDung WHERE TrangThai = N'DaKhauTru') AS TongPhiQuanLy
                """;
        ThongKeTranhChapQuanTriDto coBan = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new ThongKeTranhChapQuanTriDto(
                rs.getLong("TongTranhChap"),
                rs.getLong("DangChoXuLy"),
                rs.getLong("DangXuLy"),
                rs.getLong("DaXuLy"),
                rs.getLong("DaHuy"),
                macDinhKhong(rs.getBigDecimal("TyLeTranhChap")),
                macDinhKhong(rs.getBigDecimal("TyLeDaXuLy")),
                rs.getLong("TrongBayNgay"),
                macDinhKhong(rs.getBigDecimal("TongTienBoiThuong")),
                macDinhKhong(rs.getBigDecimal("TongPhiQuanLy")),
                demTheoCot("TrangThai"),
                demTheoCot("KetQuaXuLy")
        ));
        return coBan;
    }

    public void xuLyBangProcedure(Integer maAdmin, Integer maTranhChap, String ketQuaXuLy, String ghiChuXuLy) {
        jdbcTemplate.update("EXEC SpXuLyTranhChap ?, ?, ?, ?", maAdmin, maTranhChap, ketQuaXuLy, ghiChuXuLy);
    }

    private Map<String, Long> demTheoCot(String tenCot) {
        String cot = "KetQuaXuLy".equals(tenCot) ? "KetQuaXuLy" : "TrangThai";
        Map<String, Long> ketQua = new LinkedHashMap<>();
        jdbcTemplate.query("""
                SELECT %s AS GiaTri, COUNT(*) AS SoLuong
                FROM TranhChap
                WHERE %s IS NOT NULL AND LTRIM(RTRIM(%s)) <> N''
                GROUP BY %s
                ORDER BY %s
                """.formatted(cot, cot, cot, cot, cot), rs -> {
            ketQua.put(rs.getString("GiaTri"), rs.getLong("SoLuong"));
        });
        return ketQua;
    }

    public ThongTinKhauTruDatCoc layThongTinKhauTruDatCoc(Integer maTranhChap) {
        return jdbcTemplate.query("""
                        SELECT tc.MaTranhChap, tc.MaDonHang,
                               dh.MaNguoiMua, dh.MaNguoiBan,
                               ISNULL(dh.TongTien, 0) AS GiaTriCoSo
                        FROM TranhChap tc
                        JOIN DonHang dh ON dh.MaDonHang = tc.MaDonHang
                        WHERE tc.MaTranhChap = ?
                        """, (rs, rowNum) -> new ThongTinKhauTruDatCoc(
                        rs.getInt("MaTranhChap"),
                        rs.getInt("MaDonHang"),
                        rs.getInt("MaNguoiMua"),
                        rs.getInt("MaNguoiBan"),
                        macDinhKhong(rs.getBigDecimal("GiaTriCoSo"))
                ), maTranhChap)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tranh chấp"));
    }

    public void capNhatDatCocSauKhauTru(
            Integer maAdmin,
            Integer maTranhChap,
            Integer maNguoiBiKhauTru,
            BigDecimal soTienBoiThuong,
            BigDecimal soTienPhiQuanLy,
            String ghiChuXuLy
    ) {
        Integer maDatCoc = jdbcTemplate.query("""
                        SELECT TOP (1) dc.MaDatCoc
                        FROM DatCocNguoiDung dc
                        JOIN TranhChap tc ON tc.MaTranhChap = ?
                        JOIN ChiTietDonHang ctdh ON ctdh.MaDonHang = tc.MaDonHang
                        WHERE dc.MaNguoiDung = ?
                          AND dc.MaPhienDauGia = ctdh.MaPhienDauGia
                        ORDER BY dc.NgayTao DESC, dc.MaDatCoc DESC
                        """, (rs, rowNum) -> rs.getInt("MaDatCoc"), maTranhChap, maNguoiBiKhauTru)
                .stream()
                .findFirst()
                .orElse(null);
        if (maDatCoc == null) {
            return;
        }
        jdbcTemplate.update("""
                        UPDATE DatCocNguoiDung
                        SET TrangThai = N'DaKhauTru',
                            TyLeBoiThuong = ?,
                            TyLePhiQuanLy = ?,
                            SoTienBoiThuong = ?,
                            SoTienPhiQuanLy = ?,
                            NgayKhauTru = SYSDATETIME(),
                            GhiChu = CASE
                                WHEN GhiChu IS NULL OR LTRIM(RTRIM(GhiChu)) = N'' THEN ?
                                ELSE GhiChu + N' | ' + ?
                            END
                        WHERE MaDatCoc = ?
                        """,
                TY_LE_BOI_THUONG,
                TY_LE_PHI_QUAN_LY,
                macDinhKhong(soTienBoiThuong),
                macDinhKhong(soTienPhiQuanLy),
                ghiChuXuLy,
                ghiChuXuLy,
                maDatCoc
        );
        jdbcTemplate.update("""
                INSERT INTO NhatKyHeThong (MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, ThoiGian)
                VALUES (?, N'KhauTruDatCoc', N'DatCocNguoiDung', ?, ?, SYSDATETIME())
                """, maAdmin, maDatCoc, ghiChuXuLy);
        try {
            jdbcTemplate.update("""
                    INSERT INTO GiaoDichViNguoiDung (MaNguoiDung, LoaiGiaoDich, SoTien, TrangThai, NoiDung, MaThamChieu, NgayTao)
                    VALUES (?, N'KhauTruDatCoc', ?, N'ThanhCong', ?, ?, SYSDATETIME())
                    """, maNguoiBiKhauTru, macDinhKhong(soTienBoiThuong).add(macDinhKhong(soTienPhiQuanLy)), ghiChuXuLy, maTranhChap);
        } catch (DataAccessException ignored) {
            // Một số bộ dữ liệu môn học chưa bật giao dịch ví cho cọc; không chặn xử lý tranh chấp.
        }
    }

    public void capNhatEscrowVaDonHangSauXuLy(
            Integer maAdmin,
            Integer maTranhChap,
            String trangThaiEscrow,
            String trangThaiDonHang,
            String ghiChuXuLy
    ) {
        Integer maDonHang = layMaDonHang(maTranhChap);
        jdbcTemplate.update("""
                UPDATE Escrow
                SET TrangThai = ?,
                    NgayGiaiNgan = CASE WHEN ? = N'DaGiaiNgan' THEN SYSDATETIME() ELSE NgayGiaiNgan END,
                    NgayHoanTien = CASE WHEN ? = N'DaHoanTien' THEN SYSDATETIME() ELSE NgayHoanTien END,
                    GhiChu = CASE
                        WHEN GhiChu IS NULL OR LTRIM(RTRIM(GhiChu)) = N'' THEN ?
                        ELSE GhiChu + N' | ' + ?
                    END
                WHERE MaDonHang = ?
                """, trangThaiEscrow, trangThaiEscrow, trangThaiEscrow, ghiChuXuLy, ghiChuXuLy, maDonHang);
        jdbcTemplate.update("""
                UPDATE DonHang
                SET TrangThai = ?, NgayCapNhat = SYSDATETIME()
                WHERE MaDonHang = ?
                """, trangThaiDonHang, maDonHang);
        jdbcTemplate.update("""
                INSERT INTO NhatKyHeThong (MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, ThoiGian)
                VALUES (?, N'CapNhatEscrowDonHang', N'DonHang', ?, ?, SYSDATETIME())
                """, maAdmin, maDonHang, ghiChuXuLy);
    }

    public void khoaTaiKhoanLienQuan(Integer maAdmin, Integer maTranhChap, boolean khoaNguoiMua, String ghiChuXuLy) {
        ThongTinKhauTruDatCoc thongTin = layThongTinKhauTruDatCoc(maTranhChap);
        Integer maNguoiDung = khoaNguoiMua ? thongTin.maNguoiMua() : thongTin.maNguoiBan();
        jdbcTemplate.update("""
                UPDATE NguoiDung
                SET TrangThai = N'BiKhoa', NgayCapNhat = SYSDATETIME()
                WHERE MaNguoiDung = ?
                """, maNguoiDung);
        jdbcTemplate.update("""
                INSERT INTO NhatKyHeThong (MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, ThoiGian)
                VALUES (?, N'KhoaTaiKhoan', N'NguoiDung', ?, ?, SYSDATETIME())
                """, maAdmin, maNguoiDung, ghiChuXuLy);
    }

    public void ghiLogXuLyTranhChap(Integer maAdmin, Integer maTranhChap, String ketQuaXuLy, String ghiChuXuLy) {
        jdbcTemplate.update("""
                INSERT INTO NhatKyHeThong (MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, NoiDungChiTiet, ThoiGian)
                VALUES (?, N'XuLyTranhChap', N'TranhChap', ?, ?, SYSDATETIME())
                """, maAdmin, maTranhChap, ketQuaXuLy + " - " + (ghiChuXuLy == null ? "" : ghiChuXuLy));
    }

    private Integer layMaDonHang(Integer maTranhChap) {
        return jdbcTemplate.query("""
                        SELECT MaDonHang
                        FROM TranhChap
                        WHERE MaTranhChap = ?
                        """, (rs, rowNum) -> rs.getInt("MaDonHang"), maTranhChap)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tranh chấp"));
    }

    public KyQuyTranhChapDto kyQuyTheoTranhChap(Integer maTranhChap) {
        Integer maDonHang = jdbcTemplate.query("""
                        SELECT MaDonHang
                        FROM TranhChap
                        WHERE MaTranhChap = ?
                        """, (rs, rowNum) -> rs.getInt("MaDonHang"), maTranhChap)
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tranh chấp"));
        return kyQuy(maDonHang);
    }

    private String taoDieuKien(String tuKhoa, String trangThai, LocalDateTime tuNgay, LocalDateTime denNgay, List<Object> thamSo) {
        StringBuilder where = new StringBuilder("1 = 1");
        if (trangThai != null && !trangThai.isBlank()) {
            where.append(" AND tc.TrangThai = ? ");
            thamSo.add(trangThai);
        }
        if (tuNgay != null) {
            where.append(" AND tc.NgayTao >= ? ");
            thamSo.add(Timestamp.valueOf(tuNgay));
        }
        if (denNgay != null) {
            where.append(" AND tc.NgayTao <= ? ");
            thamSo.add(Timestamp.valueOf(denNgay));
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            where.append(" AND (nk.Email LIKE ? OR nk.HoTen LIKE ? OR nbk.Email LIKE ? OR nbk.HoTen LIKE ? ");
            String mau = "%" + tuKhoa.trim() + "%";
            thamSo.add(mau);
            thamSo.add(mau);
            thamSo.add(mau);
            thamSo.add(mau);
            Integer so = parseInt(tuKhoa);
            if (so != null) {
                where.append(" OR tc.MaTranhChap = ? OR tc.MaDonHang = ? ");
                thamSo.add(so);
                thamSo.add(so);
            }
            where.append(") ");
        }
        return where.toString();
    }

    private ChiTietTranhChapQuanTriDto mapChiTiet(ResultSet rs) throws SQLException {
        Integer maTranhChap = rs.getInt("MaTranhChap");
        Integer maDonHang = rs.getInt("MaDonHang");
        return new ChiTietTranhChapQuanTriDto(
                maTranhChap,
                maDonHang,
                rs.getString("LyDo"),
                rs.getString("TrangThai"),
                layIntNullable(rs, "MaAdminXuLy"),
                rs.getString("KetQuaXuLy"),
                rs.getString("GhiChuXuLy"),
                toLocal(rs.getTimestamp("NgayTao")),
                toLocal(rs.getTimestamp("NgayXuLy")),
                new ThongTinDonHangTranhChapDto(
                        maDonHang,
                        rs.getString("TrangThaiDonHang"),
                        rs.getBigDecimal("TongTien"),
                        rs.getString("TenNguoiNhan"),
                        rs.getString("SoDienThoai"),
                        rs.getString("DiaChi"),
                        toLocal(rs.getTimestamp("NgayDatHang")),
                        toLocal(rs.getTimestamp("NgayCapNhat"))
                ),
                nguoiDung(rs, "NguoiKhieuNai"),
                nguoiDung(rs, "NguoiBiKhieuNai"),
                nguoiDung(rs, "NguoiMua"),
                nguoiDung(rs, "NguoiBan"),
                sanPhamPhien(maDonHang),
                thanhToan(maDonHang),
                escrow(maDonHang),
                vanChuyen(maDonHang),
                bangChung(maTranhChap),
                giaoDich(maDonHang, rs.getInt("MaNguoiMua"), rs.getInt("MaNguoiBan")),
                nhatKy(maTranhChap, maDonHang),
                kyQuy(maDonHang)
        );
    }

    private List<SanPhamPhienTranhChapDto> sanPhamPhien(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT ctdh.MaChiTiet, ctdh.MaPhienDauGia, sp.MaSanPham, sp.TenSanPham,
                       ha.DuongDanAnh AS AnhSanPham,
                       ctdh.DonGia, ctdh.SoLuong, pdg.GiaKhoiDiem, pdg.GiaHienTai,
                       CASE WHEN pdg.TrangThai IN (N'KetThuc', N'DaKetThuc', N'HoanTat') THEN pdg.GiaHienTai ELSE NULL END AS GiaKetThuc,
                       ngt.HoTen AS NguoiThangDauGia,
                       nb.HoTen AS NguoiBan,
                       pdg.TrangThai AS TrangThaiPhien, pdg.ThoiGianBatDau, pdg.ThoiGianKetThuc
                FROM ChiTietDonHang ctdh
                JOIN PhienDauGia pdg ON ctdh.MaPhienDauGia = pdg.MaPhienDauGia
                JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                LEFT JOIN NguoiDung nb ON sp.MaNguoiBan = nb.MaNguoiDung
                LEFT JOIN NguoiDung ngt ON pdg.MaNguoiGiuGiaCaoNhat = ngt.MaNguoiDung
                OUTER APPLY (
                    SELECT TOP (1) DuongDanAnh
                    FROM HinhAnhSanPham
                    WHERE MaSanPham = sp.MaSanPham
                    ORDER BY CASE WHEN LaAnhChinh = 1 THEN 0 ELSE 1 END, ThuTuHienThi, MaHinhAnh
                ) ha
                WHERE ctdh.MaDonHang = ?
                ORDER BY ctdh.MaChiTiet
                """, (rs, rowNum) -> new SanPhamPhienTranhChapDto(
                rs.getInt("MaChiTiet"),
                rs.getInt("MaPhienDauGia"),
                rs.getInt("MaSanPham"),
                rs.getString("TenSanPham"),
                rs.getString("AnhSanPham"),
                rs.getBigDecimal("DonGia"),
                rs.getInt("SoLuong"),
                rs.getBigDecimal("GiaKhoiDiem"),
                rs.getBigDecimal("GiaHienTai"),
                rs.getBigDecimal("GiaKetThuc"),
                rs.getString("NguoiThangDauGia"),
                rs.getString("NguoiBan"),
                rs.getString("TrangThaiPhien"),
                toLocal(rs.getTimestamp("ThoiGianBatDau")),
                toLocal(rs.getTimestamp("ThoiGianKetThuc"))
        ), maDonHang);
    }

    private List<ThanhToanTranhChapDto> thanhToan(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT MaThanhToan, PhuongThuc, TrangThai, SoTien, ThoiGianThanhToan, NgayTao, NgayCapNhat
                FROM ThanhToan
                WHERE MaDonHang = ?
                ORDER BY NgayTao DESC
                """, (rs, rowNum) -> new ThanhToanTranhChapDto(
                rs.getInt("MaThanhToan"),
                rs.getString("PhuongThuc"),
                rs.getString("TrangThai"),
                rs.getBigDecimal("SoTien"),
                toLocal(rs.getTimestamp("ThoiGianThanhToan")),
                toLocal(rs.getTimestamp("NgayTao")),
                toLocal(rs.getTimestamp("NgayCapNhat"))
        ), maDonHang);
    }

    private List<EscrowTranhChapDto> escrow(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT MaEscrow, SoTien, TrangThai, NgayGiuTien, NgayGiaiNgan, NgayHoanTien, GhiChu
                FROM Escrow
                WHERE MaDonHang = ?
                ORDER BY MaEscrow DESC
                """, (rs, rowNum) -> new EscrowTranhChapDto(
                rs.getInt("MaEscrow"),
                rs.getBigDecimal("SoTien"),
                rs.getString("TrangThai"),
                toLocal(rs.getTimestamp("NgayGiuTien")),
                toLocal(rs.getTimestamp("NgayGiaiNgan")),
                toLocal(rs.getTimestamp("NgayHoanTien")),
                rs.getString("GhiChu")
        ), maDonHang);
    }

    private List<VanChuyenTranhChapDto> vanChuyen(Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT MaVanChuyen, DonViVanChuyen, MaVanDon, TrangThai,
                       NgayGui, NgayGiaoDuKien, NgayGiaoThanhCong, NgayTao, NgayCapNhat
                FROM VanChuyen
                WHERE MaDonHang = ?
                ORDER BY MaVanChuyen DESC
                """, (rs, rowNum) -> new VanChuyenTranhChapDto(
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

    private List<BangChungTranhChapDto> bangChung(Integer maTranhChap) {
        return jdbcTemplate.query("""
                SELECT MaBangChung, DuongDanTep, MoTa, NgayTao
                FROM BangChungTranhChap
                WHERE MaTranhChap = ?
                ORDER BY NgayTao DESC
                """, (rs, rowNum) -> new BangChungTranhChapDto(
                rs.getInt("MaBangChung"),
                rs.getString("DuongDanTep"),
                rs.getString("MoTa"),
                toLocal(rs.getTimestamp("NgayTao"))
        ), maTranhChap);
    }

    private List<GiaoDichTranhChapDto> giaoDich(Integer maDonHang, Integer maNguoiMua, Integer maNguoiBan) {
        List<GiaoDichTranhChapDto> ketQua = new ArrayList<>();
        ketQua.addAll(jdbcTemplate.query("""
                SELECT N'ThanhToan' AS Nguon, gdt.MaGiaoDich AS MaGiaoDich, NULL AS MaNguoiDung,
                       N'ThanhToan' AS LoaiGiaoDich, gdt.SoTien, gdt.TrangThai, gdt.NoiDung, gdt.ThoiGian
                FROM GiaoDichThanhToan gdt
                JOIN ThanhToan tt ON tt.MaThanhToan = gdt.MaThanhToan
                WHERE tt.MaDonHang = ?
                """, (rs, rowNum) -> new GiaoDichTranhChapDto(
                rs.getString("Nguon"),
                rs.getInt("MaGiaoDich"),
                layIntNullable(rs, "MaNguoiDung"),
                rs.getString("LoaiGiaoDich"),
                rs.getBigDecimal("SoTien"),
                rs.getString("TrangThai"),
                rs.getString("NoiDung"),
                toLocal(rs.getTimestamp("ThoiGian"))
        ), maDonHang));

        ketQua.addAll(jdbcTemplate.query("""
                SELECT N'ViNguoiDung' AS Nguon, MaGiaoDichVi AS MaGiaoDich, MaNguoiDung,
                       LoaiGiaoDich, SoTien, TrangThai, NoiDung, NgayTao AS ThoiGian
                FROM GiaoDichViNguoiDung
                WHERE (MaThamChieu = ? OR MaNguoiDung IN (?, ?))
                  AND NgayTao >= DATEADD(day, -30, SYSDATETIME())
                """, (rs, rowNum) -> new GiaoDichTranhChapDto(
                rs.getString("Nguon"),
                rs.getInt("MaGiaoDich"),
                layIntNullable(rs, "MaNguoiDung"),
                rs.getString("LoaiGiaoDich"),
                rs.getBigDecimal("SoTien"),
                rs.getString("TrangThai"),
                rs.getString("NoiDung"),
                toLocal(rs.getTimestamp("ThoiGian"))
        ), maDonHang, maNguoiMua, maNguoiBan));

        ketQua.sort((a, b) -> {
            if (a.thoiGian() == null && b.thoiGian() == null) {
                return 0;
            }
            if (a.thoiGian() == null) {
                return 1;
            }
            if (b.thoiGian() == null) {
                return -1;
            }
            return b.thoiGian().compareTo(a.thoiGian());
        });
        return ketQua.stream().limit(50).toList();
    }

    private List<NhatKyTranhChapDto> nhatKy(Integer maTranhChap, Integer maDonHang) {
        return jdbcTemplate.query("""
                SELECT TOP (50) nk.MaLog, nk.MaNguoiThucHien, nd.HoTen AS TenNguoiThucHien,
                       nk.HanhDong, nk.DoiTuong, nk.MaDoiTuong, nk.NoiDungChiTiet, nk.DiaChiIp, nk.ThoiGian
                FROM NhatKyHeThong nk
                LEFT JOIN NguoiDung nd ON nk.MaNguoiThucHien = nd.MaNguoiDung
                WHERE (nk.DoiTuong = N'TranhChap' AND nk.MaDoiTuong = ?)
                   OR (nk.DoiTuong = N'DonHang' AND nk.MaDoiTuong = ?)
                   OR (nk.DoiTuong = N'Escrow' AND nk.MaDoiTuong IN (SELECT MaEscrow FROM Escrow WHERE MaDonHang = ?))
                   OR (nk.DoiTuong = N'PhienDauGia' AND nk.MaDoiTuong IN (SELECT MaPhienDauGia FROM ChiTietDonHang WHERE MaDonHang = ?))
                ORDER BY nk.ThoiGian DESC
                """, (rs, rowNum) -> new NhatKyTranhChapDto(
                rs.getInt("MaLog"),
                layIntNullable(rs, "MaNguoiThucHien"),
                rs.getString("HanhDong"),
                rs.getString("DoiTuong"),
                layIntNullable(rs, "MaDoiTuong"),
                rs.getString("TenNguoiThucHien") == null
                        ? rs.getString("NoiDungChiTiet")
                        : rs.getString("TenNguoiThucHien") + ": " + rs.getString("NoiDungChiTiet"),
                rs.getString("DiaChiIp"),
                toLocal(rs.getTimestamp("ThoiGian"))
        ), maTranhChap, maDonHang, maDonHang, maDonHang);
    }

    private KyQuyTranhChapDto kyQuy(Integer maDonHang) {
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

        if (tyLeCauHinh == null) {
            ghiChu.add("Hệ thống đang áp dụng tỷ lệ cọc 30% cho tranh chấp này.");
        }
        if (tienCocNguoiMua.soTien().compareTo(BigDecimal.ZERO) <= 0) {
            ghiChu.add("Chưa ghi nhận cọc của người mua cho phiên đấu giá liên quan.");
        }
        if (tienCocNguoiBan.soTien().compareTo(BigDecimal.ZERO) <= 0) {
            ghiChu.add("Chưa ghi nhận cọc của người bán cho phiên đấu giá liên quan.");
        }

        return new KyQuyTranhChapDto(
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
                "Tiền cọc yêu cầu = 30% giá trị cơ sở; bồi thường = 20%; phí quản lý = 10%.",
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

    private TranhChapQuanTriDto mapDanhSach(ResultSet rs, int rowNum) throws SQLException {
        Timestamp ngayXuLy = rs.getTimestamp("NgayXuLy");
        return new TranhChapQuanTriDto(
                rs.getInt("MaTranhChap"),
                rs.getInt("MaDonHang"),
                rs.getString("NguoiKhieuNai"),
                rs.getString("EmailNguoiKhieuNai"),
                rs.getString("NguoiBiKhieuNai"),
                rs.getString("EmailNguoiBiKhieuNai"),
                rs.getString("SanPhamLienQuan"),
                rs.getString("LyDo"),
                rs.getString("TrangThai"),
                toLocal(rs.getTimestamp("NgayTao")),
                ngayXuLy == null ? toLocal(rs.getTimestamp("NgayTao")) : toLocal(ngayXuLy),
                rs.getString("MucDoUuTien")
        );
    }

    private ThongTinNguoiDungTranhChapDto nguoiDung(ResultSet rs, String hauTo) throws SQLException {
        Integer maNguoiDung = layIntNullable(rs, "Ma" + hauTo);
        if (maNguoiDung == null) {
            return null;
        }
        return new ThongTinNguoiDungTranhChapDto(
                maNguoiDung,
                rs.getString("Ten" + hauTo),
                rs.getString("Email" + hauTo),
                rs.getString("Sdt" + hauTo),
                rs.getString("TrangThai" + hauTo),
                rs.getBigDecimal("Diem" + hauTo)
        );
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

    private BigDecimal macDinhKhong(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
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

    public record ThongTinKhauTruDatCoc(
            Integer maTranhChap,
            Integer maDonHang,
            Integer maNguoiMua,
            Integer maNguoiBan,
            BigDecimal giaTriCoSo
    ) {
    }
}
