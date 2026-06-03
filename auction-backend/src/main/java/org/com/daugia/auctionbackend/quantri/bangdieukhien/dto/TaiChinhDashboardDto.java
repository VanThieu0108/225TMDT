package org.com.daugia.auctionbackend.quantri.bangdieukhien.dto;

import java.math.BigDecimal;

public record TaiChinhDashboardDto(
        BigDecimal tongSoDuHeThong,
        BigDecimal tongEscrowDangGiu,
        BigDecimal doanhThuPhiSan,
        BigDecimal tongGiaTriThanhToan,
        Long soThanhToanThanhCong
) {
}
