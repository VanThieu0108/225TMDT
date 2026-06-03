package org.com.daugia.auctionbackend.quantri.hoso.dieukhien;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.hoso.dichvu.DichVuHoSoAdminQuanTri;
import org.com.daugia.auctionbackend.quantri.hoso.dto.HoSoAdminDto;
import org.com.daugia.auctionbackend.quantri.hoso.dto.KetQuaHoSoAdminDto;
import org.com.daugia.auctionbackend.quantri.hoso.dto.YeuCauCapNhatHoSoAdminDto;
import org.com.daugia.auctionbackend.quantri.hoso.dto.YeuCauDoiMatKhauAdminDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/profile")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienHoSoAdminQuanTri {

    private final DichVuHoSoAdminQuanTri dichVuHoSoAdminQuanTri;

    @GetMapping
    public ResponseEntity<PhanHoiApi<HoSoAdminDto>> layHoSo(HttpSession session) {
        return thanhCong("Lấy hồ sơ admin thành công", dichVuHoSoAdminQuanTri.layHoSo(layMaAdmin(session)));
    }

    @PutMapping
    public ResponseEntity<PhanHoiApi<KetQuaHoSoAdminDto>> capNhatHoSo(
            @RequestBody YeuCauCapNhatHoSoAdminDto yeuCau,
            HttpSession session
    ) {
        KetQuaHoSoAdminDto ketQua = dichVuHoSoAdminQuanTri.capNhatHoSo(layMaAdmin(session), yeuCau);
        session.setAttribute("ADMIN_EMAIL", yeuCau.email());
        return thanhCong("Cập nhật hồ sơ admin thành công", ketQua);
    }

    @PutMapping("/change-password")
    public ResponseEntity<PhanHoiApi<KetQuaHoSoAdminDto>> doiMatKhau(
            @RequestBody YeuCauDoiMatKhauAdminDto yeuCau,
            HttpSession session
    ) {
        return thanhCong("Đổi mật khẩu thành công", dichVuHoSoAdminQuanTri.doiMatKhau(layMaAdmin(session), yeuCau));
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
