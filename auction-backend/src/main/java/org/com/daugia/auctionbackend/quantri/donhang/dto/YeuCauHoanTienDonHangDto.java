package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;

public record YeuCauHoanTienDonHangDto(
        BigDecimal soTienHoan,
        String lyDo,
        String ghiChuNoiBo
) {
}
