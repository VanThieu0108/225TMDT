package org.com.daugia.auctionbackend.phiendaugia.dieukhien;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.phiendaugia.dichvu.DichVuPhienDauGia;
import org.com.daugia.auctionbackend.phiendaugia.dto.DanhSachDauGiaDTO;
import org.com.daugia.auctionbackend.phiendaugia.dto.TaoPhienDauGiaDTO;
import org.com.daugia.auctionbackend.phiendaugia.kho.KhoPhienDauGia;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auctions")
@RequiredArgsConstructor
public class DieuKhienPhienDauGia {

    private final KhoPhienDauGia khoPhienDauGia;
    private final DichVuPhienDauGia dichVuPhienDauGia;

    @GetMapping
    public ResponseEntity<PhanHoiApi<List<DanhSachDauGiaDTO>>> layDanhSachTrangChu() {
        List<DanhSachDauGiaDTO> danhSach = khoPhienDauGia.layDanhSachPhienDauGiaTrangChu();
        return ResponseEntity.ok(
                PhanHoiApi.thanhCong("Lấy danh sách đấu giá thành công", danhSach)
        );
    }
    
    @GetMapping("/search")
    public ResponseEntity<PhanHoiApi<List<DanhSachDauGiaDTO>>> timKiem(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) String danhMuc) {
        List<DanhSachDauGiaDTO> danhSach = khoPhienDauGia.timKiemPhienDauGia(tuKhoa, danhMuc);
        return ResponseEntity.ok(PhanHoiApi.thanhCong("Tìm kiếm thành công", danhSach));
    }

    @GetMapping("/queue")
    public ResponseEntity<PhanHoiApi<List<DanhSachDauGiaDTO>>> layDanhSachHangDoi() {
        List<DanhSachDauGiaDTO> danhSach = khoPhienDauGia.layDanhSachHangDoi();
        return ResponseEntity.ok(PhanHoiApi.thanhCong("Lấy hàng đợi thành công", danhSach));
    }

    @PostMapping("/create")
    public ResponseEntity<PhanHoiApi<Void>> taoPhienDauGia(
            @RequestBody TaoPhienDauGiaDTO dto, 
            HttpServletRequest request) {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("ADMIN_ID") == null) {
            return ResponseEntity.status(401).body(PhanHoiApi.thatBai("Vui lòng đăng nhập để tạo đấu giá"));
        }

        Integer maNguoiBan = (Integer) session.getAttribute("ADMIN_ID");
        
        try {
            dichVuPhienDauGia.taoPhienDauGia(dto, maNguoiBan);
            return ResponseEntity.ok(PhanHoiApi.thanhCong("Gửi yêu cầu tạo phiên đấu giá thành công", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(PhanHoiApi.thatBai("Lỗi: " + e.getMessage()));
        }
    }
}