package org.com.daugia.auctionbackend.quantri.auditlog.dto;

public record ThongKeAuditLogQuanTriDto(
        long tongLog,
        long logHomNay,
        long logBayNgay,
        long hanhDongQuanTrong,
        long canhBaoGianLan,
        long canhBaoChoXuLy,
        long canhBaoMucCao,
        long logDangNhap,
        long logGiaoDich,
        long logTranhChap,
        long logLoiCanhBao
) {
}
