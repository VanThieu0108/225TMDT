package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.time.LocalDateTime;

public record NhatKyTranhChapDto(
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
