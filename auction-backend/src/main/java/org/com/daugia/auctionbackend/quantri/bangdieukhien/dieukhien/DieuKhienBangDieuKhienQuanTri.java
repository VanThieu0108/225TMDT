package org.com.daugia.auctionbackend.quantri.bangdieukhien.dieukhien;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dichvu.DichVuBangDieuKhienQuanTri;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.DiemBieuDoDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.HoatDongGanDayDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.MucCanhBaoDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.OHeatmapDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.TaiChinhDashboardDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.TongQuanQuanTriDto;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dto.TrangThaiDauGiaDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienBangDieuKhienQuanTri {

    private final DichVuBangDieuKhienQuanTri dichVuBangDieuKhienQuanTri;

    @GetMapping("/tong-quan")
    public ResponseEntity<PhanHoiApi<TongQuanQuanTriDto>> tongQuan() {
        return thanhCong("Lấy tổng quan dashboard thành công", dichVuBangDieuKhienQuanTri.layTongQuan());
    }

    @GetMapping("/doanh-thu")
    public ResponseEntity<PhanHoiApi<List<DiemBieuDoDto>>> doanhThu(@RequestParam(defaultValue = "30d") String khoang) {
        return thanhCong("Lấy biểu đồ doanh thu thành công", dichVuBangDieuKhienQuanTri.layDoanhThu(khoang));
    }

    @GetMapping("/tai-chinh")
    public ResponseEntity<PhanHoiApi<TaiChinhDashboardDto>> taiChinh() {
        return thanhCong("Lấy tổng quan tài chính thành công", dichVuBangDieuKhienQuanTri.layTaiChinh());
    }

    @GetMapping("/bid-chart")
    public ResponseEntity<PhanHoiApi<List<DiemBieuDoDto>>> bidChart(@RequestParam(defaultValue = "30d") String khoang) {
        return thanhCong("Lấy biểu đồ lượt trả giá thành công", dichVuBangDieuKhienQuanTri.layBidChart(khoang));
    }

    @GetMapping("/top-san-pham")
    public ResponseEntity<PhanHoiApi<List<DiemBieuDoDto>>> topSanPham(@RequestParam(defaultValue = "30d") String khoang) {
        return thanhCong("Lấy top sản phẩm thành công", dichVuBangDieuKhienQuanTri.layTopSanPham(khoang));
    }

    @GetMapping("/auction-status")
    public ResponseEntity<PhanHoiApi<List<TrangThaiDauGiaDto>>> auctionStatus() {
        return thanhCong("Lấy trạng thái đấu giá thành công", dichVuBangDieuKhienQuanTri.layTrangThaiDauGia());
    }

    @GetMapping("/user-growth")
    public ResponseEntity<PhanHoiApi<List<DiemBieuDoDto>>> userGrowth(@RequestParam(defaultValue = "30d") String khoang) {
        return thanhCong("Lấy tăng trưởng người dùng thành công", dichVuBangDieuKhienQuanTri.layUserGrowth(khoang));
    }

    @GetMapping("/heatmap")
    public ResponseEntity<PhanHoiApi<List<OHeatmapDto>>> heatmap(@RequestParam(defaultValue = "30d") String khoang) {
        return thanhCong("Lấy mật độ hoạt động thành công", dichVuBangDieuKhienQuanTri.layHeatmap(khoang));
    }

    @GetMapping("/pending-products")
    public ResponseEntity<PhanHoiApi<List<MucCanhBaoDto>>> pendingProducts() {
        return thanhCong("Lấy sản phẩm chờ duyệt thành công", dichVuBangDieuKhienQuanTri.laySanPhamChoDuyet());
    }

    @GetMapping("/disputes")
    public ResponseEntity<PhanHoiApi<List<MucCanhBaoDto>>> disputes() {
        return thanhCong("Lấy tranh chấp thành công", dichVuBangDieuKhienQuanTri.layTranhChap());
    }

    @GetMapping("/ending-soon")
    public ResponseEntity<PhanHoiApi<List<MucCanhBaoDto>>> endingSoon() {
        return thanhCong("Lấy phiên sắp kết thúc thành công", dichVuBangDieuKhienQuanTri.layPhienSapKetThuc());
    }

    @GetMapping("/suspicious-bids")
    public ResponseEntity<PhanHoiApi<List<MucCanhBaoDto>>> suspiciousBids() {
        return thanhCong("Lấy lượt trả giá cần kiểm tra thành công", dichVuBangDieuKhienQuanTri.layBidBatThuong());
    }

    @GetMapping("/violations")
    public ResponseEntity<PhanHoiApi<List<MucCanhBaoDto>>> violations() {
        return thanhCong("Lấy người dùng cần chú ý thành công", dichVuBangDieuKhienQuanTri.layNguoiDungViPham());
    }

    @GetMapping("/orders-issue")
    public ResponseEntity<PhanHoiApi<List<MucCanhBaoDto>>> ordersIssue() {
        return thanhCong("Lấy đơn hàng cần xử lý thành công", dichVuBangDieuKhienQuanTri.layDonHangLoi());
    }

    @GetMapping("/recent-activity")
    public ResponseEntity<PhanHoiApi<List<HoatDongGanDayDto>>> recentActivity() {
        return thanhCong("Lấy hoạt động gần đây thành công", dichVuBangDieuKhienQuanTri.layHoatDongGanDay());
    }

    private <T> ResponseEntity<PhanHoiApi<T>> thanhCong(String thongBao, T duLieu) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(thongBao, duLieu));
    }
}
