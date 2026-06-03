package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;

public record ChiTietDonHangItemDto(
        Integer maChiTiet,
        Integer maPhienDauGia,
        Integer maSanPham,
        String tenSanPham,
        BigDecimal donGia,
        Integer soLuong
) {
}
