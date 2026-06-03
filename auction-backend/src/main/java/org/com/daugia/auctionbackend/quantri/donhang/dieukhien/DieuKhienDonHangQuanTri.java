package org.com.daugia.auctionbackend.quantri.donhang.dieukhien;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.donhang.dichvu.DichVuDonHangQuanTri;
import org.com.daugia.auctionbackend.quantri.donhang.dto.ChiTietDonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.KetQuaThaoTacDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.ThongKeDonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.TrangDonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.TrangThaiDonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.YeuCauCapNhatTrangThaiDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.YeuCauCapNhatVanChuyenDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.YeuCauGiaiNganEscrowDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.YeuCauHoanTienDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.YeuCauHuyDonHangDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienDonHangQuanTri {

    private final DichVuDonHangQuanTri dichVuDonHangQuanTri;

    @GetMapping
    public ResponseEntity<PhanHoiApi<TrangDonHangQuanTriDto>> danhSach(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) String trangThaiDonHang,
            @RequestParam(required = false) String trangThaiThanhToan,
            @RequestParam(required = false) String tuNgay,
            @RequestParam(required = false) String denNgay,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return thanhCong("Lấy danh sách đơn hàng thành công", dichVuDonHangQuanTri.timKiem(
                tuKhoa,
                trangThaiDonHang,
                trangThaiThanhToan,
                tuNgay,
                denNgay,
                trang,
                kichThuoc
        ));
    }

    @GetMapping("/statistics")
    public ResponseEntity<PhanHoiApi<ThongKeDonHangQuanTriDto>> thongKe() {
        return thanhCong("Lấy thống kê đơn hàng thành công", dichVuDonHangQuanTri.thongKe());
    }

    @GetMapping("/statuses")
    public ResponseEntity<PhanHoiApi<TrangThaiDonHangQuanTriDto>> trangThai() {
        return thanhCong("Lấy trạng thái đơn hàng thành công", dichVuDonHangQuanTri.layTrangThai());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PhanHoiApi<ChiTietDonHangQuanTriDto>> chiTiet(@PathVariable Integer id) {
        return thanhCong("Lấy chi tiết đơn hàng thành công", dichVuDonHangQuanTri.chiTiet(id));
    }

    @PostMapping("/{id}/update-status")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacDonHangDto>> capNhatTrangThai(
            @PathVariable Integer id,
            @RequestBody YeuCauCapNhatTrangThaiDonHangDto yeuCau,
            HttpSession session
    ) {
        return thanhCong("Cập nhật trạng thái đơn hàng thành công", dichVuDonHangQuanTri.capNhatTrangThai(layMaAdmin(session), id, yeuCau));
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacDonHangDto>> hoanTien(
            @PathVariable Integer id,
            @RequestBody YeuCauHoanTienDonHangDto yeuCau,
            HttpSession session
    ) {
        return thanhCong("Hoàn tiền đơn hàng thành công", dichVuDonHangQuanTri.hoanTien(layMaAdmin(session), id, yeuCau));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacDonHangDto>> huyDon(
            @PathVariable Integer id,
            @RequestBody YeuCauHuyDonHangDto yeuCau,
            HttpSession session
    ) {
        return thanhCong("Hủy đơn hàng thành công", dichVuDonHangQuanTri.huyDon(layMaAdmin(session), id, yeuCau));
    }

    @PutMapping("/{id}/shipping")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacDonHangDto>> capNhatVanChuyen(
            @PathVariable Integer id,
            @RequestBody YeuCauCapNhatVanChuyenDto yeuCau,
            HttpSession session
    ) {
        return thanhCong("Cập nhật vận chuyển thành công", dichVuDonHangQuanTri.capNhatVanChuyen(layMaAdmin(session), id, yeuCau));
    }

    @PostMapping("/{id}/release-escrow")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacDonHangDto>> giaiNganEscrow(
            @PathVariable Integer id,
            @RequestBody YeuCauGiaiNganEscrowDto yeuCau,
            HttpSession session
    ) {
        return thanhCong("Giải ngân escrow thành công", dichVuDonHangQuanTri.giaiNganEscrow(layMaAdmin(session), id, yeuCau));
    }

    private Integer layMaAdmin(HttpSession session) {
        Object maAdmin = session == null ? null : session.getAttribute("ADMIN_ID");
        if (maAdmin instanceof Number number) {
            return number.intValue();
        }
        throw new RuntimeException("Không xác định được admin đang đăng nhập");
    }

    private <T> ResponseEntity<PhanHoiApi<T>> thanhCong(String thongBao, T duLieu) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(thongBao, duLieu));
    }
}
