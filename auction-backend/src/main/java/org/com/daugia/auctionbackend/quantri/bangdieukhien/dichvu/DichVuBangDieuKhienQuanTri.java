package org.com.daugia.auctionbackend.quantri.bangdieukhien.dichvu;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.DiemBieuDoDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.HoatDongGanDayDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.KpiQuanTriDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.MucCanhBaoDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.OHeatmapDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.TaiChinhDashboardDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.TongQuanQuanTriDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.TrangThaiDauGiaDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.kho.KhoBangDieuKhienQuanTri;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DichVuBangDieuKhienQuanTri {

    private static final Locale LOCALE_VN = Locale.forLanguageTag("vi-VN");

    private final KhoBangDieuKhienQuanTri khoBangDieuKhienQuanTri;

    public TongQuanQuanTriDto layTongQuan() {
        Map<String, Object> duLieu = khoBangDieuKhienQuanTri.layTongQuan();
        List<KpiQuanTriDto> kpis = List.of(
                kpi("tongNguoiDung", "Tổng người dùng", so(duLieu, "TongNguoiDung"), "", "users", "#2F80ED", "info"),
                kpi("sanPhamChoDuyet", "Sản phẩm chờ duyệt", so(duLieu, "SanPhamChoDuyet"), "", "package-search", "#F2994A", "warning"),
                kpi("phienSapDienRa", "Phiên sắp diễn ra", so(duLieu, "PhienUpcoming"), "", "calendar-clock", "#F2C94C", "warning"),
                kpi("phienDangDienRa", "Phiên đang diễn ra", so(duLieu, "PhienActive"), "", "radio-tower", "#27AE60", "success"),
                kpi("phienDaKetThuc", "Phiên đã kết thúc", so(duLieu, "PhienEnded"), "", "flag", "#7C8EA6", "muted"),
                kpi("tongDonHang", "Tổng đơn hàng", so(duLieu, "TongDonHang"), "", "shopping-bag", "#5BC0BE", "info"),
                kpi("gmv", "GMV", tien(duLieu, "Gmv"), "VND", "chart-line", "#2F80ED", "info"),
                kpi("doanhThuNenTang", "Doanh thu nền tảng", tien(duLieu, "DoanhThuNenTang"), "VND", "coins", "#56CCF2", "success"),
                kpi("tranhChapChoXuLy", "Tranh chấp chờ xử lý", so(duLieu, "TranhChapChoXuLy"), "", "alert-triangle", "#EB5757", "danger")
        );
        return new TongQuanQuanTriDto(kpis);
    }

    public List<DiemBieuDoDto> layDoanhThu(String khoang) {
        boolean theoThang = "year".equalsIgnoreCase(khoang) || "12m".equalsIgnoreCase(khoang);
        return khoBangDieuKhienQuanTri.layDoanhThu(tinhMocThoiGian(khoang), theoThang);
    }

    public TaiChinhDashboardDto layTaiChinh() {
        return khoBangDieuKhienQuanTri.layTaiChinh();
    }

    public List<DiemBieuDoDto> layBidChart(String khoang) {
        return khoBangDieuKhienQuanTri.layBidTheoThoiGian(tinhMocThoiGian(khoang));
    }

    public List<DiemBieuDoDto> layTopSanPham(String khoang) {
        return khoBangDieuKhienQuanTri.layTopSanPham(tinhMocThoiGian(khoang));
    }

    public List<TrangThaiDauGiaDto> layTrangThaiDauGia() {
        return khoBangDieuKhienQuanTri.layTrangThaiDauGia();
    }

    public List<DiemBieuDoDto> layUserGrowth(String khoang) {
        return khoBangDieuKhienQuanTri.layTangTruongNguoiDung(tinhMocThoiGian(khoang));
    }

    public List<OHeatmapDto> layHeatmap(String khoang) {
        return khoBangDieuKhienQuanTri.layHeatmap(tinhMocThoiGian(khoang));
    }

    public List<MucCanhBaoDto> laySanPhamChoDuyet() {
        return khoBangDieuKhienQuanTri.laySanPhamChoDuyet();
    }

    public List<MucCanhBaoDto> layTranhChap() {
        return khoBangDieuKhienQuanTri.layTranhChap();
    }

    public List<MucCanhBaoDto> layPhienSapKetThuc() {
        return khoBangDieuKhienQuanTri.layPhienSapKetThuc();
    }

    public List<MucCanhBaoDto> layBidBatThuong() {
        return khoBangDieuKhienQuanTri.layBidBatThuong();
    }

    public List<MucCanhBaoDto> layNguoiDungViPham() {
        return khoBangDieuKhienQuanTri.layNguoiDungViPham();
    }

    public List<MucCanhBaoDto> layDonHangLoi() {
        return khoBangDieuKhienQuanTri.layDonHangLoi();
    }

    public List<HoatDongGanDayDto> layHoatDongGanDay() {
        return khoBangDieuKhienQuanTri.layHoatDongGanDay();
    }

    private LocalDateTime tinhMocThoiGian(String khoang) {
        LocalDateTime hienTai = LocalDateTime.now();
        return switch (khoang == null ? "30d" : khoang.toLowerCase()) {
            case "today" -> hienTai.toLocalDate().atStartOfDay();
            case "7d" -> hienTai.minusDays(7);
            case "90d" -> hienTai.minusDays(90);
            case "year", "12m" -> hienTai.minusMonths(12);
            default -> hienTai.minusDays(30);
        };
    }

    private KpiQuanTriDto kpi(String ma, String tieuDe, String giaTri, String donVi, String bieuTuong, String mau, String trangThai) {
        return new KpiQuanTriDto(ma, tieuDe, giaTri, donVi, bieuTuong, mau, trangThai);
    }

    private String so(Map<String, Object> duLieu, String khoa) {
        Object giaTri = duLieu.get(khoa);
        long so = giaTri instanceof Number number ? number.longValue() : 0L;
        return NumberFormat.getNumberInstance(LOCALE_VN).format(so);
    }

    private String tien(Map<String, Object> duLieu, String khoa) {
        Object giaTri = duLieu.get(khoa);
        BigDecimal soTien = giaTri instanceof BigDecimal decimal ? decimal : BigDecimal.ZERO;
        return NumberFormat.getNumberInstance(LOCALE_VN).format(soTien);
    }

    private String phanTram(Map<String, Object> duLieu, String khoa) {
        Object giaTri = duLieu.get(khoa);
        BigDecimal tyLe = giaTri instanceof BigDecimal decimal ? decimal : BigDecimal.ZERO;
        return tyLe.stripTrailingZeros().toPlainString();
    }
}
