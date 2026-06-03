package org.com.daugia.auctionbackend.quantri.auditlog.dichvu;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.AuditLogQuanTriDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.CanhBaoGianLanQuanTriDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.KetQuaCanhBaoGianLanDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.ThongKeAuditLogQuanTriDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.TrangAuditLogQuanTriDto;
import org.com.daugia.auctionbackend.quantri.auditlog.dto.TrangCanhBaoGianLanDto;
import org.com.daugia.auctionbackend.quantri.auditlog.kho.KhoAuditLogQuanTri;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DichVuAuditLogQuanTri {

    private final KhoAuditLogQuanTri khoAuditLogQuanTri;

    public TrangAuditLogQuanTriDto timLog(
            String tuKhoa,
            String hanhDong,
            String doiTuong,
            String mucDo,
            String maNguoiThucHien,
            String tuNgay,
            String denNgay,
            int trang,
            int kichThuoc
    ) {
        int trangHopLe = Math.max(trang, 0);
        int kichThuocHopLe = Math.min(Math.max(kichThuoc, 5), 100);
        LocalDateTime mocTuNgay = parseNgay(tuNgay, false);
        LocalDateTime mocDenNgay = parseNgay(denNgay, true);
        String nguoiThucHien = chuanHoaChuoi(maNguoiThucHien);
        long tongSo = khoAuditLogQuanTri.demLog(tuKhoa, hanhDong, doiTuong, mucDo, nguoiThucHien, mocTuNgay, mocDenNgay);
        List<AuditLogQuanTriDto> noiDung = khoAuditLogQuanTri.timLog(
                tuKhoa,
                hanhDong,
                doiTuong,
                mucDo,
                nguoiThucHien,
                mocTuNgay,
                mocDenNgay,
                trangHopLe,
                kichThuocHopLe
        );
        int tongTrang = tongSo == 0 ? 0 : (int) Math.ceil((double) tongSo / kichThuocHopLe);
        return new TrangAuditLogQuanTriDto(noiDung, tongSo, trangHopLe, kichThuocHopLe, tongTrang);
    }

    public AuditLogQuanTriDto chiTietLog(Integer maLog) {
        return khoAuditLogQuanTri.chiTietLog(maLog);
    }

    public ThongKeAuditLogQuanTriDto thongKe() {
        return khoAuditLogQuanTri.thongKe();
    }

    public List<String> layHanhDong() {
        return khoAuditLogQuanTri.layHanhDong();
    }

    public TrangCanhBaoGianLanDto timCanhBao(
            String tuKhoa,
            String trangThai,
            String mucDo,
            String tuNgay,
            String denNgay,
            int trang,
            int kichThuoc
    ) {
        int trangHopLe = Math.max(trang, 0);
        int kichThuocHopLe = Math.min(Math.max(kichThuoc, 5), 100);
        LocalDateTime mocTuNgay = parseNgay(tuNgay, false);
        LocalDateTime mocDenNgay = parseNgay(denNgay, true);
        long tongSo = khoAuditLogQuanTri.demCanhBao(tuKhoa, trangThai, mucDo, mocTuNgay, mocDenNgay);
        List<CanhBaoGianLanQuanTriDto> noiDung = khoAuditLogQuanTri.timCanhBao(
                tuKhoa,
                trangThai,
                mucDo,
                mocTuNgay,
                mocDenNgay,
                trangHopLe,
                kichThuocHopLe
        );
        int tongTrang = tongSo == 0 ? 0 : (int) Math.ceil((double) tongSo / kichThuocHopLe);
        return new TrangCanhBaoGianLanDto(
                noiDung,
                tongSo,
                trangHopLe,
                kichThuocHopLe,
                tongTrang,
                khoAuditLogQuanTri.demCanhBaoChoXuLy(),
                khoAuditLogQuanTri.demCanhBaoMucCao()
        );
    }

    public KetQuaCanhBaoGianLanDto danhDauDaXuLy(Integer maAdmin, Integer maCanhBao) {
        if (maAdmin == null) {
            throw new RuntimeException("Không xác định được admin đang đăng nhập");
        }
        String trangThai = khoAuditLogQuanTri.danhDauDaXuLy(maAdmin, maCanhBao);
        return new KetQuaCanhBaoGianLanDto(maCanhBao, trangThai, "Đã đánh dấu cảnh báo gian lận đã xem/xử lý");
    }

    private LocalDateTime parseNgay(String value, boolean cuoiNgay) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.length() == 10) {
            return LocalDateTime.parse(normalized + (cuoiNgay ? "T23:59:59" : "T00:00:00"));
        }
        return LocalDateTime.parse(normalized);
    }

    private String chuanHoaChuoi(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
