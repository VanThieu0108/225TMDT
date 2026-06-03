package org.com.daugia.auctionbackend.quantri.cauhinh.dieukhien;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.cauhinh.dichvu.DichVuCauHinhHeThongQuanTri;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.CauHinhHeThongQuanTriDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.DanhMucQuanTriDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.KetQuaCauHinhDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.YeuCauCapNhatCauHinhDto;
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
@RequestMapping({"/api/admin/system-config", "/api/admin/system-configs"})
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienCauHinhHeThongQuanTri {

    private final DichVuCauHinhHeThongQuanTri dichVuCauHinhHeThongQuanTri;

    @GetMapping
    public ResponseEntity<PhanHoiApi<List<CauHinhHeThongQuanTriDto>>> layCauHinh() {
        return thanhCong("Lấy cấu hình hệ thống thành công", dichVuCauHinhHeThongQuanTri.layCauHinh());
    }

    @PutMapping("/{id}")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> capNhatCauHinh(
            @PathVariable Integer id,
            @RequestBody YeuCauCapNhatCauHinhDto yeuCau,
            HttpSession session
    ) {
        return thanhCong("Cập nhật cấu hình hệ thống thành công", dichVuCauHinhHeThongQuanTri.capNhatCauHinh(layMaAdmin(session), id, yeuCau));
    }

    @PutMapping("/by-key/{key}")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> capNhatCauHinhTheoKhoa(
            @PathVariable("key") String khoa,
            @RequestBody YeuCauCapNhatCauHinhDto yeuCau,
            HttpSession session
    ) {
        return thanhCong("Cập nhật cấu hình hệ thống thành công", dichVuCauHinhHeThongQuanTri.capNhatCauHinhTheoKhoa(layMaAdmin(session), khoa, yeuCau));
    }

    @GetMapping("/notification-configs")
    public ResponseEntity<PhanHoiApi<List<CauHinhHeThongQuanTriDto>>> layCauHinhThongBaoTrongSystemConfig() {
        return thanhCong("Lấy cấu hình thông báo thành công", dichVuCauHinhHeThongQuanTri.layCauHinhThongBao());
    }

    @PutMapping("/notification-configs")
    public ResponseEntity<PhanHoiApi<List<CauHinhHeThongQuanTriDto>>> capNhatCauHinhThongBaoTrongSystemConfig() {
        return thanhCong("Vui lòng cập nhật từng khóa thông báo qua API cấu hình.", dichVuCauHinhHeThongQuanTri.layCauHinhThongBao());
    }

    @GetMapping("/categories")
    public ResponseEntity<PhanHoiApi<List<DanhMucQuanTriDto>>> layDanhMuc() {
        return thanhCong("Lấy danh mục thành công", dichVuCauHinhHeThongQuanTri.layDanhMuc());
    }

    @PostMapping("/categories")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> themDanhMuc(
            @RequestBody YeuCauDanhMucDto yeuCau,
            HttpSession session
    ) {
        return thanhCong("Thêm danh mục thành công", dichVuCauHinhHeThongQuanTri.themDanhMuc(layMaAdmin(session), yeuCau));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> capNhatDanhMuc(
            @PathVariable Integer id,
            @RequestBody YeuCauDanhMucDto yeuCau,
            HttpSession session
    ) {
        return thanhCong("Cập nhật danh mục thành công", dichVuCauHinhHeThongQuanTri.capNhatDanhMuc(layMaAdmin(session), id, yeuCau));
    }

    @PatchMapping("/categories/{id}/hide")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> anDanhMuc(@PathVariable Integer id, HttpSession session) {
        return thanhCong("Ẩn danh mục thành công", dichVuCauHinhHeThongQuanTri.anDanhMuc(layMaAdmin(session), id));
    }

    @PatchMapping("/categories/{id}/show")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> hienDanhMuc(@PathVariable Integer id, HttpSession session) {
        return thanhCong("Hiện danh mục thành công", dichVuCauHinhHeThongQuanTri.hienDanhMuc(layMaAdmin(session), id));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<PhanHoiApi<KetQuaCauHinhDto>> xoaDanhMuc(@PathVariable Integer id, HttpSession session) {
        return thanhCong("Xử lý danh mục thành công", dichVuCauHinhHeThongQuanTri.xoaMemDanhMuc(layMaAdmin(session), id));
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
