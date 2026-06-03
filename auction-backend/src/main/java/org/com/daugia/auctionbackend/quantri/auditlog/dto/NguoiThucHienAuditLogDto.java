package org.com.daugia.auctionbackend.quantri.auditlog.dto;

public record NguoiThucHienAuditLogDto(
        Integer maNguoiDung,
        String hoTen,
        String email,
        String soDienThoai,
        String trangThai
) {
}
