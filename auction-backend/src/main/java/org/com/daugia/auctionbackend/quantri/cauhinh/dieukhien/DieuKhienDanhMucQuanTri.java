package org.com.daugia.auctionbackend.quantri.cauhinh.dieukhien;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.cauhinh.dichvu.DichVuCauHinhHeThongQuanTri;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.DanhMucQuanTriDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.KetQuaCauHinhDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.YeuCauDanhMucDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienDanhMucQuanTri {

    private final DichVuCauHinhHeThongQuanTri dichVu;

    @GetMapping
    public ResponseEntity<PhanHoiApi<List<DanhMucQuanTriDto>>> layDanhMuc() {
        return thanhCong("Lấy danh mục thành công", dichVu.layDanhMuc());
    }

    @PostMapping
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> themDanhMuc(@RequestBody YeuCauDanhMucDto yeuCau, HttpSession session) {
        return thanhCong("Thêm danh mục thành công", dichVu.themDanhMuc(layMaAdmin(session), yeuCau));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> capNhatDanhMuc(@PathVariable Integer id, @RequestBody YeuCauDanhMucDto yeuCau, HttpSession session) {
        return thanhCong("Cập nhật danh mục thành công", dichVu.capNhatDanhMuc(layMaAdmin(session), id, yeuCau));
    }

    @PatchMapping("/{id}/hide")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> anDanhMuc(@PathVariable Integer id, HttpSession session) {
        return thanhCong("Ẩn danh mục thành công", dichVu.anDanhMuc(layMaAdmin(session), id));
    }

    @PatchMapping("/{id}/show")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> hienDanhMuc(@PathVariable Integer id, HttpSession session) {
        return thanhCong("Hiện danh mục thành công", dichVu.hienDanhMuc(layMaAdmin(session), id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> xoaDanhMuc(@PathVariable Integer id, HttpSession session) {
        return thanhCong("Xử lý danh mục thành công", dichVu.xoaMemDanhMuc(layMaAdmin(session), id));
    }

    @PostMapping("/{id}/soft-delete")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> xoaMemDanhMuc(@PathVariable Integer id, HttpSession session) {
        return xoaDanhMuc(id, session);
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
