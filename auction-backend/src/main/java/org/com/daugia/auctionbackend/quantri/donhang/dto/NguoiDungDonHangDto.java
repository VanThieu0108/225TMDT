package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;

public record NguoiDungDonHangDto(
        Integer maNguoiDung,
        String hoTen,
        String email,
        String soDienThoai,
        String trangThai,
        BigDecimal diemUyTin
) {
}
