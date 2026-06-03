package org.com.daugia.auctionbackend.quantri.auditlog.dieukhien;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.com.daugia.auctionbackend.quantri.auditlog.dichvu.DichVuAuditLogQuanTri;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.AuditLogQuanTriDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.KetQuaCanhBaoGianLanDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.ThongKeAuditLogQuanTriDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.TrangAuditLogQuanTriDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.TrangCanhBaoGianLanDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class DieuKhienAuditLogQuanTri {

    private final DichVuAuditLogQuanTri dichVuAuditLogQuanTri;

    @GetMapping("/api/admin/audit-logs")
    public ResponseEntity<PhanHoiApi<TrangAuditLogQuanTriDto>> danhSachLog(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String hanhDong,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String doiTuong,
            @RequestParam(required = false) String objectType,
            @RequestParam(required = false) String mucDo,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String maNguoiThucHien,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String tuNgay,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String denNgay,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(required = false) Integer page,
            @RequestParam(defaultValue = "10") int kichThuoc,
            @RequestParam(required = false) Integer size
    ) {
        return thanhCong("Lấy danh sách nhật ký hệ thống thành công", dichVuAuditLogQuanTri.timLog(
                chon(tuKhoa, keyword),
                chon(hanhDong, action),
                chon(doiTuong, objectType),
                chon(mucDo, level),
                chon(maNguoiThucHien, userId),
                chon(tuNgay, fromDate),
                chon(denNgay, toDate),
                page == null ? trang : page,
                size == null ? kichThuoc : size
        ));
    }

    @GetMapping("/api/admin/audit-logs/{id}")
    public ResponseEntity<PhanHoiApi<AuditLogQuanTriDto>> chiTietLog(@PathVariable Integer id) {
        return thanhCong("Lấy chi tiết nhật ký hệ thống thành công", dichVuAuditLogQuanTri.chiTietLog(id));
    }

    @GetMapping("/api/admin/audit-logs/statistics")
    public ResponseEntity<PhanHoiApi<ThongKeAuditLogQuanTriDto>> thongKe() {
        return thanhCong("Lấy thống kê nhật ký hệ thống thành công", dichVuAuditLogQuanTri.thongKe());
    }

    @GetMapping("/api/admin/audit-logs/actions")
    public ResponseEntity<PhanHoiApi<List<String>>> hanhDong() {
        return thanhCong("Lấy danh sách hành động thành công", dichVuAuditLogQuanTri.layHanhDong());
    }

    @GetMapping({"/api/admin/fraud-alerts", "/api/admin/audit-logs/suspicious"})
    public ResponseEntity<PhanHoiApi<TrangCanhBaoGianLanDto>> danhSachCanhBao(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String trangThai,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String mucDo,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String tuNgay,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String denNgay,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(required = false) Integer page,
            @RequestParam(defaultValue = "10") int kichThuoc,
            @RequestParam(required = false) Integer size
    ) {
        return thanhCong("Lấy danh sách cảnh báo gian lận thành công", dichVuAuditLogQuanTri.timCanhBao(
                chon(tuKhoa, keyword),
                chon(trangThai, status),
                chon(mucDo, level),
                chon(tuNgay, fromDate),
                chon(denNgay, toDate),
                page == null ? trang : page,
                size == null ? kichThuoc : size
        ));
    }

    @PostMapping("/api/admin/fraud-alerts/{id}/mark-reviewed")
    public ResponseEntity<PhanHoiApi<KetQuaCanhBaoGianLanDto>> danhDauDaXem(
            @PathVariable Integer id,
            HttpSession session
    ) {
        return thanhCong("Đánh dấu cảnh báo gian lận thành công", dichVuAuditLogQuanTri.danhDauDaXuLy(layMaAdmin(session), id));
    }

    private Integer layMaAdmin(HttpSession session) {
        Object maAdmin = session == null ? null : session.getAttribute("ADMIN_ID");
        if (maAdmin instanceof Number number) {
            return number.intValue();
        }
        throw new RuntimeException("Không xác định được admin đang đăng nhập");
    }

    private String chon(String uuTien, String thayThe) {
        return uuTien == null || uuTien.isBlank() ? thayThe : uuTien;
    }

    private <T> ResponseEntity<PhanHoiApi<T>> thanhCong(String thongBao, T duLieu) {
        return ResponseEntity.ok(PhanHoiApi.thanhCong(thongBao, duLieu));
    }
}
