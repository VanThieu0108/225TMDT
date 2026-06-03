package org.com.daugia.auctionbackend.quantri.auditlog.dto;

import java.time.LocalDateTime;

public record CanhBaoGianLanQuanTriDto(
        Integer maCanhBao,
        NguoiThucHienAuditLogDto nguoiDung,
        Integer maPhienDauGia,
        String tenSanPham,
        String loaiCanhBao,
        String mucDo,
        String noiDung,
        String trangThai,
        LocalDateTime ngayTao,
        NguoiThucHienAuditLogDto adminXuLy,
        LocalDateTime ngayXuLy,
        String ghiChuXuLy
) {
}
