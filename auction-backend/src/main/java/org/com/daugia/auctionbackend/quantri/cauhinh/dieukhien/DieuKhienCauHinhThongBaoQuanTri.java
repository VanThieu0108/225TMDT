package org.com.daugia.auctionbackend.quantri.cauhinh.dieukhien;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.cauhinh.dichvu.DichVuCauHinhHeThongQuanTri;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.CauHinhHeThongQuanTriDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/notification-configs")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienCauHinhThongBaoQuanTri {

    private final DichVuCauHinhHeThongQuanTri dichVu;

    @GetMapping
    public ResponseEntity<PhanHoiApi<List<CauHinhHeThongQuanTriDto>>> layCauHinhThongBao() {
        return ResponseEntity.ok(PhanHoiApi.thanhCong("Lấy cấu hình thông báo thành công", dichVu.layCauHinhThongBao()));
    }

    @PutMapping
    public ResponseEntity<PhanHoiApi<List<CauHinhHeThongQuanTriDto>>> capNhatCauHinhThongBao() {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(
                "Vui lòng cập nhật từng khóa thông báo qua API /api/admin/system-configs/by-key/{key}.",
                dichVu.layCauHinhThongBao()
        ));
    }
}
