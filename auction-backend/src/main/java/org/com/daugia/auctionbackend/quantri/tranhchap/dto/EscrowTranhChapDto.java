package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EscrowTranhChapDto(
        Integer maEscrow,
        BigDecimal soTien,
        String trangThai,
        LocalDateTime ngayGiuTien,
        LocalDateTime ngayGiaiNgan,
        LocalDateTime ngayHoanTien,
        String ghiChu
) {
}
