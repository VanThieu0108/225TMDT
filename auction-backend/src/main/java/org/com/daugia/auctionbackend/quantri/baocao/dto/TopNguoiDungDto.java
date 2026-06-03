package org.com.daugia.auctionbackend.quantri.baocao.dto;

import java.math.BigDecimal;

public record TopNguoiDungDto(
        Integer maNguoiDung,
        String hoTen,
        String email,
        long soLuong,
        BigDecimal giaTri
) {
}
