package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.math.BigDecimal;

public record ThongTinNguoiDungTranhChapDto(
        Integer maNguoiDung,
        String hoTen,
        String email,
        String soDienThoai,
        String trangThai,
        BigDecimal diemUyTin
) {
}
