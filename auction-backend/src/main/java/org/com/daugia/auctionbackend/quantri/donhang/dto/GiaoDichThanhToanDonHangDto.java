package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GiaoDichThanhToanDonHangDto(
        Integer maGiaoDich,
        Integer maThanhToan,
        String maGiaoDichCong,
        BigDecimal soTien,
        String trangThai,
        String noiDung,
        LocalDateTime thoiGian
) {
}
