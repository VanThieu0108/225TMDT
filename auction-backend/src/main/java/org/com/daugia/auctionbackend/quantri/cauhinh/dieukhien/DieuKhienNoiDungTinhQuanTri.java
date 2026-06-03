package org.com.daugia.auctionbackend.quantri.cauhinh.dieukhien;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.cauhinh.dichvu.DichVuCauHinhHeThongQuanTri;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.KetQuaCauHinhDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.NoiDungTinhQuanTriDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.YeuCauNoiDungTinhDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/static-contents")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienNoiDungTinhQuanTri {

    private final DichVuCauHinhHeThongQuanTri dichVu;

    @GetMapping
    public ResponseEntity<PhanHoiApi<List<NoiDungTinhQuanTriDto>>> layDanhSach() {
        return thanhCong("Lấy nội dung tĩnh thành công", dichVu.layNoiDungTinh());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PhanHoiApi<NoiDungTinhQuanTriDto>> layChiTiet(@PathVariable Integer id) {
        return thanhCong("Lấy nội dung tĩnh thành công", dichVu.layNoiDungTinhTheoId(id));
    }

    @PostMapping
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> them(@RequestBody YeuCauNoiDungTinhDto yeuCau, HttpSession session) {
        return thanhCong("Thêm nội dung tĩnh thành công", dichVu.themNoiDungTinh(layMaAdmin(session), yeuCau));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> capNhat(@PathVariable Integer id, @RequestBody YeuCauNoiDungTinhDto yeuCau, HttpSession session) {
        return thanhCong("Cập nhật nội dung tĩnh thành công", dichVu.capNhatNoiDungTinh(layMaAdmin(session), id, yeuCau));
    }

    @PatchMapping("/{id}/hide")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> an(@PathVariable Integer id, HttpSession session) {
        return thanhCong("Ẩn nội dung tĩnh thành công", dichVu.anNoiDungTinh(layMaAdmin(session), id));
    }

    @PatchMapping("/{id}/show")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> hien(@PathVariable Integer id, HttpSession session) {
        return thanhCong("Hiện nội dung tĩnh thành công", dichVu.hienNoiDungTinh(layMaAdmin(session), id));
    }

    private Integer layMaAdmin(HttpSession session) {
        Object maAdmin = session == null ? null : session.getAttribute("ADMIN_ID");
        if (maAdmin instanceof Number number) {
            return number.intValue();
        }
        return null;
    }

    private <T> ResponseEntity<PhanHoiApi<T>> thanhCong(String thongBao, T duLieu) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(thongBao, duLieu));
    }
}
