package org.com.daugia.auctionbackend.quantri.baocao.kho;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoDauGiaDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoDoanhThuDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoTongQuanDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoTranhChapDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.DiemDoanhThuDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.DiemNguoiDungMoiDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.DiemTranhChapDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.TopNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.TopPhienDauGiaDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class KhoBaoCaoQuanTri {

    private final JdbcTemplate jdbcTemplate;

    public BaoCaoTongQuanDto tongQuan() {
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM NguoiDung WHERE ISNULL(DaXoa, 0) = 0) AS TongNguoiDung,
                    (SELECT COUNT(*) FROM PhienDauGia) AS TongPhienDauGia,
                    (SELECT COUNT(*) FROM DonHang) AS TongDonHang,
                    (SELECT ISNULL(SUM(TongTien), 0) FROM DonHang WHERE TrangThai IN (N'DaThanhToan', N'ChoGiaoHang', N'DangGiaoHang', N'DaGiaoHang', N'HoanTat')) AS Gmv,
                    (SELECT ISNULL(SUM(SoTien) * 0.02, 0) FROM ThanhToan WHERE TrangThai = N'ThanhCong') AS DoanhThuPhiNenTang,
                    (SELECT COUNT(*) FROM TranhChap) AS TongTranhChap,
                    (SELECT COUNT(*) FROM LichSuTraGia) AS TongBid,
                    (SELECT COUNT(*) FROM SanPham WHERE ISNULL(DaXoa, 0) = 0 AND NgayTao >= DATEADD(day, -30, SYSDATETIME())) AS SanPhamMoi,
                    CASE WHEN (SELECT COUNT(*) FROM DonHang) = 0 THEN 0
                         ELSE CAST((SELECT COUNT(*) FROM DonHang WHERE TrangThai IN (N'HoanTat', N'HoanThanh', N'DaHoanThanh')) AS decimal(18,2)) * 100
                              / (SELECT COUNT(*) FROM DonHang)
                    END AS TyLeChotDon
                """;
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new BaoCaoTongQuanDto(
                rs.getLong("TongNguoiDung"),
                rs.getLong("TongPhienDauGia"),
                rs.getLong("TongDonHang"),
                macDinhKhong(rs.getBigDecimal("Gmv")),
                macDinhKhong(rs.getBigDecimal("DoanhThuPhiNenTang")),
                rs.getLong("TongTranhChap"),
                rs.getLong("TongBid"),
                rs.getLong("SanPhamMoi"),
                macDinhKhong(rs.getBigDecimal("TyLeChotDon"))
        ));
    }

    public BaoCaoDoanhThuDto doanhThu(LocalDateTime tuNgay, LocalDateTime denNgay, String groupBy) {
        String cotNhan = cotNhan("dh.NgayDatHang", groupBy);
        List<Object> thamSo = new ArrayList<>();
        String where = dieuKienKhoang("dh.NgayDatHang", tuNgay, denNgay, thamSo);
        String sql = """
                WITH DonHangTheoKy AS (
                    SELECT dh.MaDonHang,
                           %s AS Nhan,
                           dh.TrangThai,
                           ISNULL(dh.TongTien, 0) AS TongTien
                    FROM DonHang dh
                    WHERE %s
                ),
                ThanhToanTheoDon AS (
                    SELECT MaDonHang, COUNT(*) AS SoThanhToan
                    FROM ThanhToan
                    WHERE TrangThai IN (N'ThanhCong', N'DaThanhToan')
                    GROUP BY MaDonHang
                )
                SELECT Nhan,
                       ISNULL(SUM(CASE WHEN TrangThai IN (N'DaThanhToan', N'ChoGiaoHang', N'DangGiaoHang', N'DaGiaoHang', N'HoanTat', N'HoanThanh', N'DaHoanThanh') THEN TongTien ELSE 0 END), 0) AS Gmv,
                       ISNULL(SUM(CASE WHEN TrangThai IN (N'DaThanhToan', N'ChoGiaoHang', N'DangGiaoHang', N'DaGiaoHang', N'HoanTat', N'HoanThanh', N'DaHoanThanh') THEN TongTien ELSE 0 END) * 0.02, 0) AS DoanhThuPhiNenTang,
                       ISNULL(SUM(tt.SoThanhToan), 0) AS SoThanhToan,
                       COUNT(DISTINCT dh.MaDonHang) AS SoDonHang
                FROM DonHangTheoKy dh
                LEFT JOIN ThanhToanTheoDon tt ON dh.MaDonHang = tt.MaDonHang
                GROUP BY Nhan
                ORDER BY Nhan
                """.formatted(cotNhan, where);
        List<DiemDoanhThuDto> duLieu = jdbcTemplate.query(sql, (rs, rowNum) -> new DiemDoanhThuDto(
                rs.getString("Nhan"),
                macDinhKhong(rs.getBigDecimal("Gmv")),
                macDinhKhong(rs.getBigDecimal("DoanhThuPhiNenTang")),
                rs.getLong("SoThanhToan"),
                rs.getLong("SoDonHang")
        ), thamSo.toArray());
        DoanhThuTongHop tongHop = tongHopDoanhThu(tuNgay, denNgay);
        return new BaoCaoDoanhThuDto(chuanHoaGroupBy(groupBy), dinhDangNgay(tuNgay), dinhDangNgay(denNgay),
                tongHop.gmv(), tongHop.doanhThuPhi(), tongHop.soThanhToan(), tongHop.soDonHang(),
                tongHop.soEscrowDangGiu(), tongHop.tienEscrowDangGiu(), duLieu);
    }

    public BaoCaoDauGiaDto dauGia(LocalDateTime tuNgay, LocalDateTime denNgay) {
        List<Object> thamSo = new ArrayList<>();
        String where = dieuKienKhoang("pdg.ThoiGianBatDau", tuNgay, denNgay, thamSo);
        String sql = """
                WITH ThongKeBidTheoPhien AS (
                    SELECT
                        pdg.MaPhienDauGia,
                        pdg.TrangThai,
                        pdg.TrangThaiDuyet,
                        COUNT(lstg.MaLichSuTraGia) AS SoBid,
                        COUNT(DISTINCT lstg.MaNguoiDung) AS SoNguoiThamGia
                    FROM PhienDauGia pdg
                    LEFT JOIN LichSuTraGia lstg
                        ON pdg.MaPhienDauGia = lstg.MaPhienDauGia
                       AND ISNULL(lstg.HopLe, 1) = 1
                    WHERE %s
                    GROUP BY pdg.MaPhienDauGia, pdg.TrangThai, pdg.TrangThaiDuyet
                )
                SELECT
                    COUNT(*) AS TongPhien,
                    SUM(CASE WHEN TrangThaiDuyet = N'ChoDuyet' OR TrangThai = N'ChoDuyet' THEN 1 ELSE 0 END) AS ChoDuyet,
                    SUM(CASE WHEN TrangThai = N'SapDienRa' THEN 1 ELSE 0 END) AS SapDienRa,
                    SUM(CASE WHEN TrangThai = N'DangDienRa' THEN 1 ELSE 0 END) AS DangDienRa,
                    SUM(CASE WHEN TrangThai = N'DaKetThuc' THEN 1 ELSE 0 END) AS DaKetThuc,
                    SUM(CASE WHEN TrangThaiDuyet = N'TuChoi' OR TrangThai = N'TuChoi' THEN 1 ELSE 0 END) AS BiTuChoi,
                    SUM(CASE WHEN TrangThai = N'DaHuy' THEN 1 ELSE 0 END) AS DaHuy,
                    SUM(CASE WHEN TrangThai = N'ThatBai' THEN 1 ELSE 0 END) AS ThatBai,
                    ISNULL(SUM(SoBid), 0) AS TongBid,
                    ISNULL(SUM(SoNguoiThamGia), 0) AS TongNguoiThamGia,
                    CASE WHEN COUNT(*) = 0 THEN 0 ELSE
                         CAST(SUM(CASE WHEN TrangThai = N'DaKetThuc' AND SoBid > 0 THEN 1 ELSE 0 END) AS decimal(18,2)) * 100 / COUNT(*)
                    END AS TyLePhienThanhCong,
                    CASE WHEN COUNT(*) = 0 THEN 0 ELSE
                         CAST(SUM(CASE WHEN SoBid = 0 THEN 1 ELSE 0 END) AS decimal(18,2)) * 100 / COUNT(*)
                    END AS TyLePhienKhongCoNguoiThamGia
                FROM ThongKeBidTheoPhien
                """.formatted(where);
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new BaoCaoDauGiaDto(
                rs.getLong("TongPhien"),
                rs.getLong("ChoDuyet"),
                rs.getLong("SapDienRa"),
                rs.getLong("DangDienRa"),
                rs.getLong("DaKetThuc"),
                rs.getLong("BiTuChoi"),
                rs.getLong("DaHuy"),
                rs.getLong("ThatBai"),
                rs.getLong("TongBid"),
                rs.getLong("TongNguoiThamGia"),
                macDinhKhong(rs.getBigDecimal("TyLePhienThanhCong")),
                macDinhKhong(rs.getBigDecimal("TyLePhienKhongCoNguoiThamGia")),
                topPhienNhieuBid(tuNgay, denNgay)
        ), thamSo.toArray());
    }

    public BaoCaoNguoiDungDto nguoiDung(LocalDateTime tuNgay, LocalDateTime denNgay, String groupBy) {
        return new BaoCaoNguoiDungDto(
                nguoiDungMoi(tuNgay, denNgay, groupBy),
                topSeller(tuNgay, denNgay),
                topBidder(tuNgay, denNgay),
                demNguoiDungBiKhoa()
        );
    }

    public BaoCaoTranhChapDto tranhChap(LocalDateTime tuNgay, LocalDateTime denNgay, String groupBy) {
        List<Object> thamSo = new ArrayList<>();
        String where = dieuKienKhoang("tc.NgayTao", tuNgay, denNgay, thamSo);
        String sql = """
                SELECT
                    COUNT(*) AS TongTranhChap,
                    SUM(CASE WHEN tc.TrangThai IN (N'ChoXuLy', N'ChoTiepNhan') THEN 1 ELSE 0 END) AS DangChoXuLy,
                    SUM(CASE WHEN tc.TrangThai IN (N'DangXuLy') THEN 1 ELSE 0 END) AS DangXuLy,
                    SUM(CASE WHEN tc.TrangThai IN (N'DaXuLy', N'HoanTat') THEN 1 ELSE 0 END) AS DaXuLy,
                    SUM(CASE WHEN tc.NgayTao >= DATEADD(day, -7, SYSDATETIME()) THEN 1 ELSE 0 END) AS Moi7Ngay,
                    CASE WHEN (SELECT COUNT(*) FROM DonHang) = 0 THEN 0
                         ELSE CAST(COUNT(*) AS decimal(18,2)) * 100 / (SELECT COUNT(*) FROM DonHang)
                    END AS TyLeTranhChap,
                    (SELECT COUNT(*) FROM NguoiDung WHERE ISNULL(DaXoa, 0) = 0 AND TrangThai IN (N'BiKhoa', N'BiCam')) AS SoTaiKhoanBiKhoa,
                    (SELECT COUNT(*) FROM DatCocNguoiDung WHERE TrangThai IN (N'BiPhat', N'KhauTru', N'DaKhauTru')) AS SoTruongHopBiPhatCoc,
                    (SELECT ISNULL(SUM(SoTienDatCoc) * 0.20, 0) FROM DatCocNguoiDung WHERE TrangThai IN (N'BiPhat', N'KhauTru', N'DaKhauTru')) AS TongTienBoiThuong,
                    (SELECT ISNULL(SUM(SoTienDatCoc) * 0.10, 0) FROM DatCocNguoiDung WHERE TrangThai IN (N'BiPhat', N'KhauTru', N'DaKhauTru')) AS TongPhiQuanLy
                FROM TranhChap tc
                WHERE %s
                """.formatted(where);
        Object[] args = thamSo.toArray();
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new BaoCaoTranhChapDto(
                rs.getLong("TongTranhChap"),
                rs.getLong("DangChoXuLy"),
                rs.getLong("DangXuLy"),
                rs.getLong("DaXuLy"),
                rs.getLong("Moi7Ngay"),
                macDinhKhong(rs.getBigDecimal("TyLeTranhChap")),
                rs.getLong("SoTaiKhoanBiKhoa"),
                rs.getLong("SoTruongHopBiPhatCoc"),
                macDinhKhong(rs.getBigDecimal("TongTienBoiThuong")),
                macDinhKhong(rs.getBigDecimal("TongPhiQuanLy")),
                tranhChapTheoThoiGian(tuNgay, denNgay, groupBy)
        ), args);
    }

    private List<TopPhienDauGiaDto> topPhienNhieuBid(LocalDateTime tuNgay, LocalDateTime denNgay) {
        List<Object> thamSo = new ArrayList<>();
        String where = dieuKienKhoang("pdg.ThoiGianBatDau", tuNgay, denNgay, thamSo);
        String sql = """
                SELECT TOP (10) pdg.MaPhienDauGia, sp.MaSanPham, sp.TenSanPham, dm.TenDanhMuc,
                       pdg.TrangThai, COUNT(lstg.MaLichSuTraGia) AS SoBid,
                       ISNULL(MAX(lstg.GiaTra), 0) AS GiaCaoNhat
                FROM PhienDauGia pdg
                JOIN SanPham sp ON pdg.MaSanPham = sp.MaSanPham
                LEFT JOIN DanhMuc dm ON sp.MaDanhMuc = dm.MaDanhMuc
                LEFT JOIN LichSuTraGia lstg ON pdg.MaPhienDauGia = lstg.MaPhienDauGia
                WHERE %s
                GROUP BY pdg.MaPhienDauGia, sp.MaSanPham, sp.TenSanPham, dm.TenDanhMuc, pdg.TrangThai
                ORDER BY COUNT(lstg.MaLichSuTraGia) DESC, ISNULL(MAX(lstg.GiaTra), 0) DESC
                """.formatted(where);
        return jdbcTemplate.query(sql, (rs, rowNum) -> new TopPhienDauGiaDto(
                rs.getInt("MaPhienDauGia"),
                rs.getInt("MaSanPham"),
                rs.getString("TenSanPham"),
                rs.getString("TenDanhMuc"),
                rs.getString("TrangThai"),
                rs.getLong("SoBid"),
                macDinhKhong(rs.getBigDecimal("GiaCaoNhat"))
        ), thamSo.toArray());
    }

    private List<DiemNguoiDungMoiDto> nguoiDungMoi(LocalDateTime tuNgay, LocalDateTime denNgay, String groupBy) {
        String cotNhan = cotNhan("nd.NgayTao", groupBy);
        List<Object> thamSo = new ArrayList<>();
        String where = dieuKienKhoang("nd.NgayTao", tuNgay, denNgay, thamSo);
        String sql = """
                SELECT %s AS Nhan, COUNT(*) AS SoNguoiDungMoi
                FROM NguoiDung nd
                WHERE ISNULL(nd.DaXoa, 0) = 0 AND %s
                GROUP BY %s
                ORDER BY Nhan
                """.formatted(cotNhan, where, cotNhan);
        return jdbcTemplate.query(sql, (rs, rowNum) -> new DiemNguoiDungMoiDto(
                rs.getString("Nhan"),
                rs.getLong("SoNguoiDungMoi")
        ), thamSo.toArray());
    }

    private List<TopNguoiDungDto> topSeller(LocalDateTime tuNgay, LocalDateTime denNgay) {
        List<Object> thamSo = new ArrayList<>();
        String where = dieuKienKhoang("dh.NgayDatHang", tuNgay, denNgay, thamSo);
        String sql = """
                SELECT TOP (10) nd.MaNguoiDung, nd.HoTen, nd.Email,
                       COUNT(dh.MaDonHang) AS SoLuong,
                       ISNULL(SUM(dh.TongTien), 0) AS GiaTri
                FROM DonHang dh
                JOIN NguoiDung nd ON dh.MaNguoiBan = nd.MaNguoiDung
                WHERE %s
                GROUP BY nd.MaNguoiDung, nd.HoTen, nd.Email
                ORDER BY ISNULL(SUM(dh.TongTien), 0) DESC, COUNT(dh.MaDonHang) DESC
                """.formatted(where);
        return jdbcTemplate.query(sql, this::mapTopNguoiDung, thamSo.toArray());
    }

    private List<TopNguoiDungDto> topBidder(LocalDateTime tuNgay, LocalDateTime denNgay) {
        List<Object> thamSo = new ArrayList<>();
        String where = dieuKienKhoang("lstg.ThoiGianTraGia", tuNgay, denNgay, thamSo);
        String sql = """
                SELECT TOP (10) nd.MaNguoiDung, nd.HoTen, nd.Email,
                       COUNT(lstg.MaLichSuTraGia) AS SoLuong,
                       ISNULL(MAX(lstg.GiaTra), 0) AS GiaTri
                FROM LichSuTraGia lstg
                JOIN NguoiDung nd ON lstg.MaNguoiDung = nd.MaNguoiDung
                WHERE ISNULL(lstg.HopLe, 1) = 1 AND %s
                GROUP BY nd.MaNguoiDung, nd.HoTen, nd.Email
                ORDER BY COUNT(lstg.MaLichSuTraGia) DESC, ISNULL(MAX(lstg.GiaTra), 0) DESC
                """.formatted(where);
        return jdbcTemplate.query(sql, this::mapTopNguoiDung, thamSo.toArray());
    }

    private long demNguoiDungBiKhoa() {
        Long value = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM NguoiDung
                WHERE ISNULL(DaXoa, 0) = 0 AND TrangThai IN (N'BiKhoa', N'BiCam')
                """, Long.class);
        return value == null ? 0L : value;
    }

    private List<DiemTranhChapDto> tranhChapTheoThoiGian(LocalDateTime tuNgay, LocalDateTime denNgay, String groupBy) {
        String cotNhan = cotNhan("tc.NgayTao", groupBy);
        List<Object> thamSo = new ArrayList<>();
        String where = dieuKienKhoang("tc.NgayTao", tuNgay, denNgay, thamSo);
        String sql = """
                SELECT %s AS Nhan, COUNT(*) AS SoTranhChap
                FROM TranhChap tc
                WHERE %s
                GROUP BY %s
                ORDER BY Nhan
                """.formatted(cotNhan, where, cotNhan);
        return jdbcTemplate.query(sql, (rs, rowNum) -> new DiemTranhChapDto(
                rs.getString("Nhan"),
                rs.getLong("SoTranhChap")
        ), thamSo.toArray());
    }

    private TopNguoiDungDto mapTopNguoiDung(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new TopNguoiDungDto(
                rs.getInt("MaNguoiDung"),
                rs.getString("HoTen"),
                rs.getString("Email"),
                rs.getLong("SoLuong"),
                macDinhKhong(rs.getBigDecimal("GiaTri"))
        );
    }

    private String dieuKienKhoang(String cot, LocalDateTime tuNgay, LocalDateTime denNgay, List<Object> thamSo) {
        StringBuilder where = new StringBuilder("1 = 1");
        if (tuNgay != null) {
            where.append(" AND ").append(cot).append(" >= ? ");
            thamSo.add(Timestamp.valueOf(tuNgay));
        }
        if (denNgay != null) {
            where.append(" AND ").append(cot).append(" <= ? ");
            thamSo.add(Timestamp.valueOf(denNgay));
        }
        return where.toString();
    }

    private DoanhThuTongHop tongHopDoanhThu(LocalDateTime tuNgay, LocalDateTime denNgay) {
        List<Object> thamSo = new ArrayList<>();
        String whereDonHang = dieuKienKhoang("dh.NgayDatHang", tuNgay, denNgay, thamSo);
        List<Object> thamSoEscrow = new ArrayList<>();
        String whereEscrow = dieuKienKhoang("e.NgayGiuTien", tuNgay, denNgay, thamSoEscrow);
        String sql = """
                SELECT
                    (SELECT ISNULL(SUM(dh.TongTien), 0) FROM DonHang dh WHERE dh.TrangThai IN (N'DaThanhToan', N'ChoGiaoHang', N'DangGiaoHang', N'DaGiaoHang', N'HoanTat', N'HoanThanh', N'DaHoanThanh') AND %s) AS Gmv,
                    (SELECT ISNULL(SUM(dh.TongTien) * 0.02, 0) FROM DonHang dh WHERE dh.TrangThai IN (N'DaThanhToan', N'ChoGiaoHang', N'DangGiaoHang', N'DaGiaoHang', N'HoanTat', N'HoanThanh', N'DaHoanThanh') AND %s) AS DoanhThuPhi,
                    (SELECT COUNT(*) FROM ThanhToan tt JOIN DonHang dh ON tt.MaDonHang = dh.MaDonHang WHERE tt.TrangThai IN (N'ThanhCong', N'DaThanhToan') AND %s) AS SoThanhToan,
                    (SELECT COUNT(DISTINCT dh.MaDonHang) FROM DonHang dh WHERE dh.TrangThai IN (N'DaThanhToan', N'ChoGiaoHang', N'DangGiaoHang', N'DaGiaoHang', N'HoanTat', N'HoanThanh', N'DaHoanThanh') AND %s) AS SoDonHang,
                    (SELECT COUNT(*) FROM Escrow e WHERE e.TrangThai IN (N'DangGiu', N'ChoGiaiNgan', N'TranhChap') AND %s) AS SoEscrowDangGiu,
                    (SELECT ISNULL(SUM(e.SoTien), 0) FROM Escrow e WHERE e.TrangThai IN (N'DangGiu', N'ChoGiaiNgan', N'TranhChap') AND %s) AS TienEscrowDangGiu
                """.formatted(whereDonHang, whereDonHang, whereDonHang, whereDonHang, whereEscrow, whereEscrow);
        List<Object> args = new ArrayList<>();
        args.addAll(thamSo);
        args.addAll(thamSo);
        args.addAll(thamSo);
        args.addAll(thamSo);
        args.addAll(thamSoEscrow);
        args.addAll(thamSoEscrow);
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new DoanhThuTongHop(
                macDinhKhong(rs.getBigDecimal("Gmv")),
                macDinhKhong(rs.getBigDecimal("DoanhThuPhi")),
                rs.getLong("SoThanhToan"),
                rs.getLong("SoDonHang"),
                rs.getLong("SoEscrowDangGiu"),
                macDinhKhong(rs.getBigDecimal("TienEscrowDangGiu"))
        ), args.toArray());
    }

    private String cotNhan(String cot, String groupBy) {
        return switch (chuanHoaGroupBy(groupBy)) {
            case "year" -> "CONVERT(varchar(4), DATEPART(year, " + cot + "))";
            case "month" -> "FORMAT(" + cot + ", 'yyyy-MM')";
            default -> "CONVERT(varchar(10), CAST(" + cot + " AS date), 120)";
        };
    }

    private String chuanHoaGroupBy(String groupBy) {
        if ("year".equalsIgnoreCase(groupBy)) {
            return "year";
        }
        if ("month".equalsIgnoreCase(groupBy)) {
            return "month";
        }
        return "day";
    }

    private String dinhDangNgay(LocalDateTime value) {
        return value == null ? null : value.toLocalDate().toString();
    }

    private BigDecimal macDinhKhong(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private record DoanhThuTongHop(
            BigDecimal gmv,
            BigDecimal doanhThuPhi,
            long soThanhToan,
            long soDonHang,
            long soEscrowDangGiu,
            BigDecimal tienEscrowDangGiu
    ) {
    }
}
