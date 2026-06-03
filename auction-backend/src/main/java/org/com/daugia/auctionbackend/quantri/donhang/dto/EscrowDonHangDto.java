package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EscrowDonHangDto(
        Integer maEscrow,
        BigDecimal soTien,
        String trangThai,
        LocalDateTime ngayGiuTien,
        LocalDateTime ngayGiaiNgan,
        LocalDateTime ngayHoanTien,
        String ghiChu
) {
}
