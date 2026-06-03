package org.com.daugia.auctionbackend.xacthuc.dieukhien;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.xacthuc.dichvu.DichVuXacThuc;
import org.com.daugia.auctionbackend.xacthuc.dto.PhanHoiDangNhap;
import org.com.daugia.auctionbackend.xacthuc.dto.YeuCauDangKy;
import org.com.daugia.auctionbackend.xacthuc.dto.YeuCauDangNhap;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/xacthuc/quantri")
@RequiredArgsConstructor
// Cho phép cả Admin và Client (5174) gọi API
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"}, allowCredentials = "true")
public class DieuKhienXacThuc {

    private final DichVuXacThuc dichVuXacThuc;

    @PostMapping("/dangky")
    public ResponseEntity<PhanHoiApi<PhanHoiDangNhap>> dangKyQuanTri(
            @Valid @RequestBody YeuCauDangKy yeuCau
    ) {
        PhanHoiDangNhap duLieu = dichVuXacThuc.dangKyQuanTri(yeuCau);
        return ResponseEntity.ok(
                PhanHoiApi.thanhCong("Đăng ký tài khoản quản trị thành công", duLieu)
        );
    }

    @PostMapping("/dangnhap")
    public ResponseEntity<PhanHoiApi<PhanHoiDangNhap>> dangNhapQuanTri(
            @Valid @RequestBody YeuCauDangNhap yeuCau,
            HttpServletRequest request
    ) {
        PhanHoiDangNhap duLieu = dichVuXacThuc.dangNhapQuanTri(yeuCau, layDiaChiIp(request));
        HttpSession session = request.getSession(true);
        session.setAttribute("ADMIN_ID", duLieu.getMaNguoiDung());
        session.setAttribute("ADMIN_EMAIL", duLieu.getEmail());
        session.setAttribute("ADMIN_ROLE", duLieu.getVaiTro());
        return ResponseEntity.ok(
                PhanHoiApi.thanhCong("Đăng nhập quản trị thành công", duLieu)
        );
    }

    @PostMapping("/dangxuat")
    public ResponseEntity<PhanHoiApi<Void>> dangXuatQuanTri(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(PhanHoiApi.thanhCong("Đăng xuất quản trị thành công", null));
    }

    private String layDiaChiIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
