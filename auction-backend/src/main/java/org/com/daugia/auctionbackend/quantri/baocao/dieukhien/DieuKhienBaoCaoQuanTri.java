package org.com.daugia.auctionbackend.quantri.baocao.dieukhien;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.baocao.dichvu.DichVuBaoCaoQuanTri;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoDauGiaDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoDoanhThuDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoTongQuanDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoTranhChapDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.TepCsvBaoCaoDto;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienBaoCaoQuanTri {

    private final DichVuBaoCaoQuanTri dichVuBaoCaoQuanTri;

    @GetMapping("/overview")
    public ResponseEntity<PhanHoiApi<BaoCaoTongQuanDto>> tongQuan() {
        return thanhCong("Lấy báo cáo tổng quan thành công", dichVuBaoCaoQuanTri.tongQuan());
    }

    @GetMapping("/revenue")
    public ResponseEntity<PhanHoiApi<BaoCaoDoanhThuDto>> doanhThu(
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "day") String groupBy
    ) {
        return thanhCong("Lấy báo cáo doanh thu thành công", dichVuBaoCaoQuanTri.doanhThu(fromDate, toDate, groupBy));
    }

    @GetMapping("/auctions")
    public ResponseEntity<PhanHoiApi<BaoCaoDauGiaDto>> dauGia(
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "day") String groupBy
    ) {
        return thanhCong("Lấy báo cáo đấu giá thành công", dichVuBaoCaoQuanTri.dauGia(fromDate, toDate));
    }

    @GetMapping("/users")
    public ResponseEntity<PhanHoiApi<BaoCaoNguoiDungDto>> nguoiDung(
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "day") String groupBy
    ) {
        return thanhCong("Lấy báo cáo người dùng thành công", dichVuBaoCaoQuanTri.nguoiDung(fromDate, toDate, groupBy));
    }

    @GetMapping("/disputes")
    public ResponseEntity<PhanHoiApi<BaoCaoTranhChapDto>> tranhChap(
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "day") String groupBy
    ) {
        return thanhCong("Lấy báo cáo tranh chấp thành công", dichVuBaoCaoQuanTri.tranhChap(fromDate, toDate, groupBy));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(defaultValue = "overview") String type,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "day") String groupBy
    ) {
        TepCsvBaoCaoDto tep = dichVuBaoCaoQuanTri.exportCsv(type, fromDate, toDate, groupBy);
        byte[] noiDung = tep.noiDung().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(tep.tenTep(), StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .body(noiDung);
    }

    private <T> ResponseEntity<PhanHoiApi<T>> thanhCong(String thongBao, T duLieu) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(thongBao, duLieu));
    }
}
