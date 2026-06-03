package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ThanhToanDonHangDto(
        Integer maThanhToan,
        String phuongThuc,
        String trangThai,
        BigDecimal soTien,
        LocalDateTime thoiGianThanhToan,
        LocalDateTime ngayTao,
        LocalDateTime ngayCapNhat
) {
}
