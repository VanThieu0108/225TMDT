package org.com.daugia.auctionbackend.quantri.bangdieukhien.dto;

import java.math.BigDecimal;

public record DiemBieuDoDto(
        String nhan,
        BigDecimal giaTri,
        BigDecimal phu
) {
}
