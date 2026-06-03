package org.com.daugia.auctionbackend.quantri.baocao.dto;

import java.math.BigDecimal;

public record DiemDoanhThuDto(
        String nhan,
        BigDecimal gmv,
        BigDecimal doanhThuPhiNenTang,
        long soThanhToan,
        long soDonHang
) {
}
