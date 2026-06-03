package org.com.daugia.auctionbackend.quantri.tranhchap.dieukhien;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.tranhchap.dichvu.DichVuTranhChapQuanTri;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.ChiTietTranhChapQuanTriDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.KetQuaXuLyTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.KyQuyTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.ThongKeTranhChapQuanTriDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.TrangTranhChapQuanTriDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.YeuCauXuLyTranhChapDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/disputes")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienTranhChapQuanTri {

    private final DichVuTranhChapQuanTri dichVuTranhChapQuanTri;

    @GetMapping
    public ResponseEntity<PhanHoiApi<TrangTranhChapQuanTriDto>> danhSach(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String trangThai,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String tuNgay,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String denNgay,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(required = false) Integer page,
            @RequestParam(defaultValue = "10") int kichThuoc,
            @RequestParam(required = false) Integer size
    ) {
        return thanhCong("Lấy danh sách tranh chấp thành công", dichVuTranhChapQuanTri.timKiem(
                giaTriDauTien(tuKhoa, keyword),
                giaTriDauTien(trangThai, status),
                giaTriDauTien(tuNgay, fromDate),
                giaTriDauTien(denNgay, toDate),
                page == null ? trang : page,
                size == null ? kichThuoc : size
        ));
    }

    @GetMapping("/statuses")
    public ResponseEntity<PhanHoiApi<List<String>>> trangThai() {
        return thanhCong("Lấy trạng thái tranh chấp thành công", dichVuTranhChapQuanTri.layTrangThai());
    }

    @GetMapping("/statistics")
    public ResponseEntity<PhanHoiApi<ThongKeTranhChapQuanTriDto>> thongKe() {
        return thanhCong("Lấy thống kê tranh chấp thành công", dichVuTranhChapQuanTri.thongKe());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PhanHoiApi<ChiTietTranhChapQuanTriDto>> chiTiet(@PathVariable Integer id) {
        return thanhCong("Lấy chi tiết tranh chấp thành công", dichVuTranhChapQuanTri.chiTiet(id));
    }

    @GetMapping("/{id}/escrow-deposit")
    public ResponseEntity<PhanHoiApi<KyQuyTranhChapDto>> kyQuy(@PathVariable Integer id) {
        return thanhCong("Lấy thông tin ký quỹ và escrow thành công", dichVuTranhChapQuanTri.kyQuy(id));
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<PhanHoiApi<KetQuaXuLyTranhChapDto>> xuLy(
            @PathVariable Integer id,
            @RequestBody YeuCauXuLyTranhChapDto yeuCau,
            HttpSession session
    ) {
        return thanhCong("Xử lý tranh chấp thành công", dichVuTranhChapQuanTri.xuLy(layMaAdmin(session), id, yeuCau));
    }

    private Integer layMaAdmin(HttpSession session) {
        Object maAdmin = session == null ? null : session.getAttribute("ADMIN_ID");
        if (maAdmin instanceof Number number) {
            return number.intValue();
        }
        throw new RuntimeException("Không xác định được admin đang đăng nhập");
    }

    private String giaTriDauTien(String uuTien, String duPhong) {
        return uuTien == null || uuTien.isBlank() ? duPhong : uuTien;
    }

    private <T> ResponseEntity<PhanHoiApi<T>> thanhCong(String thongBao, T duLieu) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(thongBao, duLieu));
    }
}
