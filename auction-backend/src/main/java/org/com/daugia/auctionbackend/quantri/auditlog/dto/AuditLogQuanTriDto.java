package org.com.daugia.auctionbackend.quantri.auditlog.dto;

import java.time.LocalDateTime;

public record AuditLogQuanTriDto(
        Integer maLog,
        NguoiThucHienAuditLogDto nguoiThucHien,
        String hanhDong,
        String doiTuong,
        Integer maDoiTuong,
        String noiDungChiTiet,
        String diaChiIp,
        LocalDateTime thoiGian,
        boolean quanTrong,
        String mucDo
) {
}
