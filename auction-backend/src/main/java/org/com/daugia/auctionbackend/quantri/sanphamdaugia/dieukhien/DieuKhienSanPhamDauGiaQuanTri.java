package org.com.daugia.auctionbackend.quantri.sanphamdaugia.dieukhien;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dichvu.DichVuSanPhamDauGiaQuanTri;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.BidSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.BoLocSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.ChiTietSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.DieuKienDatCocDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.KetQuaThaoTacSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.SanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.TrangSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.YeuCauCapNhatPhienDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.YeuCauCapNhatSanPhamDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.YeuCauHuyPhienDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.YeuCauTuChoiDto;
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

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienSanPhamDauGiaQuanTri {

    private final DichVuSanPhamDauGiaQuanTri dichVu;

    @GetMapping("/products-auctions/filters")
    public ResponseEntity<PhanHoiApi<BoLocSanPhamDauGiaDto>> boLoc() {
        return thanhCong("Lấy bộ lọc thành công", dichVu.boLoc());
    }

    @GetMapping("/products-auctions")
    public ResponseEntity<PhanHoiApi<TrangSanPhamDauGiaDto>> danhSach(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) String trangThai,
            @RequestParam(required = false) Integer maDanhMuc,
            @RequestParam(required = false) Integer maNguoiBan,
            @RequestParam(required = false) String dangKyTu,
            @RequestParam(required = false) String dangKyDen,
            @RequestParam(required = false) String batDauTu,
            @RequestParam(required = false) String batDauDen,
            @RequestParam(required = false) String ketThucTu,
            @RequestParam(required = false) String ketThucDen,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "10") int kichThuoc
    ) {
        return thanhCong(
                "Lấy danh sách sản phẩm đấu giá thành công",
                dichVu.timKiem(
                        tuKhoa, trangThai, maDanhMuc, maNguoiBan,
                        dangKyTu, dangKyDen, batDauTu, batDauDen, ketThucTu, ketThucDen,
                        trang, kichThuoc
                )
        );
    }

    @GetMapping("/products-auctions/pending")
    public ResponseEntity<PhanHoiApi<List<SanPhamDauGiaDto>>> choDuyet() {
        return thanhCong("Lấy sản phẩm chờ duyệt thành công", dichVu.choDuyet());
    }

    @GetMapping("/products-auctions/{id}")
    public ResponseEntity<PhanHoiApi<ChiTietSanPhamDauGiaDto>> chiTiet(@PathVariable Integer id) {
        return thanhCong("Lấy chi tiết sản phẩm thành công", dichVu.chiTiet(id));
    }

    @GetMapping("/products-auctions/{id}/bids")
    public ResponseEntity<PhanHoiApi<List<BidSanPhamDauGiaDto>>> bids(@PathVariable Integer id) {
        return thanhCong("Lấy lịch sử bid thành công", dichVu.lichSuBid(id));
    }

    @GetMapping("/products-auctions/{id}/deposit-eligibility")
    public ResponseEntity<PhanHoiApi<DieuKienDatCocDto>> dieuKienDatCoc(@PathVariable Integer id) {
        return thanhCong("Lấy điều kiện đặt cọc thành công", dichVu.dieuKienDatCoc(id));
    }

    @PostMapping("/products-auctions/{auctionId}/approve")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacSanPhamDauGiaDto>> duyet(@PathVariable Integer auctionId) {
        return thanhCong("Duyệt thành công", dichVu.duyet(auctionId));
    }

    @PostMapping("/products-auctions/{auctionId}/reject")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacSanPhamDauGiaDto>> tuChoi(
            @PathVariable Integer auctionId,
            @Valid @RequestBody YeuCauTuChoiDto yeuCau
    ) {
        return thanhCong("Từ chối thành công", dichVu.tuChoi(auctionId, yeuCau.lyDo()));
    }

    @PutMapping("/products/{productId}")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacSanPhamDauGiaDto>> capNhatSanPham(
            @PathVariable Integer productId,
            @RequestBody YeuCauCapNhatSanPhamDto yeuCau
    ) {
        return thanhCong("Cập nhật sản phẩm thành công", dichVu.capNhatSanPham(productId, yeuCau));
    }

    @PutMapping("/auctions/{auctionId}")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacSanPhamDauGiaDto>> capNhatPhien(
            @PathVariable Integer auctionId,
            @RequestBody YeuCauCapNhatPhienDto yeuCau
    ) {
        return thanhCong("Cập nhật phiên đấu giá thành công", dichVu.capNhatPhien(auctionId, yeuCau));
    }

    @PutMapping("/products-auctions/{auctionId}")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacSanPhamDauGiaDto>> capNhatPhienMoi(
            @PathVariable Integer auctionId,
            @RequestBody YeuCauCapNhatPhienDto yeuCau
    ) {
        return capNhatPhien(auctionId, yeuCau);
    }

    @PostMapping("/auctions/{auctionId}/cancel")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacSanPhamDauGiaDto>> huyPhien(
            @PathVariable Integer auctionId,
            @Valid @RequestBody YeuCauHuyPhienDto yeuCau
    ) {
        return thanhCong("Hủy phiên thành công", dichVu.huyPhien(auctionId, yeuCau.lyDo()));
    }

    @PostMapping("/products-auctions/{auctionId}/cancel")
    public ResponseEntity<PhanHoiApi<KetQuaThaoTacSanPhamDauGiaDto>> huyPhienMoi(
            @PathVariable Integer auctionId,
            @Valid @RequestBody YeuCauHuyPhienDto yeuCau
    ) {
        return huyPhien(auctionId, yeuCau);
    }

    @GetMapping("/products-auctions/violations")
    public ResponseEntity<PhanHoiApi<List<SanPhamDauGiaDto>>> viPham() {
        return thanhCong("Lấy báo cáo vi phạm thành công", dichVu.viPham());
    }

    private <T> ResponseEntity<PhanHoiApi<T>> thanhCong(String thongBao, T duLieu) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(thongBao, duLieu));
    }
}
