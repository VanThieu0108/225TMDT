package org.com.daugia.auctionbackend.quantri.nguoidung.dieukhien;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.nguoidung.dichvu.DichVuNguoiDungQuanTri;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.BoLocNguoiDungQuanTriDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.ChiTietNguoiDungQuanTriDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.KetQuaHanhDongNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.MucLichSuNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.SoDuNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.TrangNguoiDungQuanTriDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.UyTinNguoiDungQuanTriDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.YeuCauLyDoNguoiDungDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienNguoiDungQuanTri {

    private final DichVuNguoiDungQuanTri dichVuNguoiDungQuanTri;

    @GetMapping("/filters")
    public ResponseEntity<PhanHoiApi<BoLocNguoiDungQuanTriDto>> boLoc() {
        return thanhCong("Lay du lieu bo loc nguoi dung thanh cong", dichVuNguoiDungQuanTri.layBoLoc());
    }

    @GetMapping
    public ResponseEntity<PhanHoiApi<TrangNguoiDungQuanTriDto>> danhSach(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) String vaiTro,
            @RequestParam(required = false) String trangThai,
            @RequestParam(required = false) BigDecimal diemUyTinTu,
            @RequestParam(required = false) BigDecimal soDuTu,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return thanhCong("Lay danh sach nguoi dung thanh cong", dichVuNguoiDungQuanTri.timNguoiDung(
                tuKhoa,
                vaiTro,
                trangThai,
                diemUyTinTu,
                soDuTu,
                trang,
                kichThuoc
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PhanHoiApi<ChiTietNguoiDungQuanTriDto>> chiTiet(@PathVariable Integer id) {
        return thanhCong("Lay chi tiet nguoi dung thanh cong", dichVuNguoiDungQuanTri.layChiTiet(id));
    }

    @GetMapping("/{id}/activity")
    public ResponseEntity<PhanHoiApi<List<MucLichSuNguoiDungDto>>> hoatDong(@PathVariable Integer id) {
        return thanhCong("Lay nhat ky hoat dong thanh cong", dichVuNguoiDungQuanTri.layHoatDong(id));
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<PhanHoiApi<List<MucLichSuNguoiDungDto>>> giaoDich(@PathVariable Integer id) {
        return thanhCong("Lay lich su giao dich thanh cong", dichVuNguoiDungQuanTri.layGiaoDich(id));
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<PhanHoiApi<SoDuNguoiDungDto>> soDu(@PathVariable Integer id) {
        return thanhCong("Lay so du nguoi dung thanh cong", dichVuNguoiDungQuanTri.laySoDu(id));
    }

    @GetMapping("/{id}/deposit-history")
    public ResponseEntity<PhanHoiApi<List<MucLichSuNguoiDungDto>>> lichSuDatCoc(@PathVariable Integer id) {
        return thanhCong("Lay lich su dat coc thanh cong", dichVuNguoiDungQuanTri.layLichSuDatCoc(id));
    }

    @GetMapping("/{id}/reputation")
    public ResponseEntity<PhanHoiApi<UyTinNguoiDungQuanTriDto>> uyTin(@PathVariable Integer id) {
        return thanhCong("Lay thong tin uy tin nguoi dung thanh cong", dichVuNguoiDungQuanTri.layUyTin(id));
    }

    @PostMapping("/{id}/lock")
    public ResponseEntity<PhanHoiApi<KetQuaHanhDongNguoiDungDto>> khoa(
            @PathVariable Integer id,
            @Valid @RequestBody YeuCauLyDoNguoiDungDto yeuCau
    ) {
        return thanhCong("Khoa tai khoan thanh cong", dichVuNguoiDungQuanTri.khoa(id, yeuCau.lyDo()));
    }

    @PostMapping("/{id}/unlock")
    public ResponseEntity<PhanHoiApi<KetQuaHanhDongNguoiDungDto>> moKhoa(@PathVariable Integer id) {
        return thanhCong("Mo khoa tai khoan thanh cong", dichVuNguoiDungQuanTri.moKhoa(id));
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<PhanHoiApi<KetQuaHanhDongNguoiDungDto>> resetMatKhau(@PathVariable Integer id) {
        return thanhCong("Reset mat khau thanh cong", dichVuNguoiDungQuanTri.resetMatKhau(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<PhanHoiApi<KetQuaHanhDongNguoiDungDto>> xoaMem(
            @PathVariable Integer id,
            @Valid @RequestBody YeuCauLyDoNguoiDungDto yeuCau
    ) {
        return thanhCong("Xoa mem tai khoan thanh cong", dichVuNguoiDungQuanTri.xoaMem(id, yeuCau.lyDo()));
    }

    @PostMapping("/{id}/soft-delete")
    public ResponseEntity<PhanHoiApi<KetQuaHanhDongNguoiDungDto>> xoaMemBangPost(
            @PathVariable Integer id,
            @Valid @RequestBody YeuCauLyDoNguoiDungDto yeuCau
    ) {
        return thanhCong("Xoa mem tai khoan thanh cong", dichVuNguoiDungQuanTri.xoaMem(id, yeuCau.lyDo()));
    }

    private <T> ResponseEntity<PhanHoiApi<T>> thanhCong(String thongBao, T duLieu) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(thongBao, duLieu));
    }
}
