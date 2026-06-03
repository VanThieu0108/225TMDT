package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GiaoDichTranhChapDto(
        String nguon,
        Integer maGiaoDich,
        Integer maNguoiDung,
        String loaiGiaoDich,
        BigDecimal soTien,
        String trangThai,
        String noiDung,
        LocalDateTime thoiGian
) {
}
