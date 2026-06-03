package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.time.LocalDateTime;

public record NhatKyDonHangDto(
        Integer maLog,
        Integer maNguoiThucHien,
        String hanhDong,
        String doiTuong,
        Integer maDoiTuong,
        String noiDungChiTiet,
        String diaChiIp,
        LocalDateTime thoiGian
) {
}
