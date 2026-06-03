package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ThanhToanTranhChapDto(
        Integer maThanhToan,
        String phuongThuc,
        String trangThai,
        BigDecimal soTien,
        LocalDateTime thoiGianThanhToan,
        LocalDateTime ngayTao,
        LocalDateTime ngayCapNhat
) {
}
