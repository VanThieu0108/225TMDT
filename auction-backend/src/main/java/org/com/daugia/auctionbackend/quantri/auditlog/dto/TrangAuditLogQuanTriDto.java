package org.com.daugia.auctionbackend.quantri.auditlog.dto;

import java.util.List;

public record TrangAuditLogQuanTriDto(
        List<AuditLogQuanTriDto> noiDung,
        long tongSo,
        int trang,
        int kichThuoc,
        int tongTrang
) {
}
