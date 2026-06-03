package org.com.daugia.auctionbackend.quantri.nguoidung.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MucLichSuNguoiDungDto(
        Integer id,
        String loai,
        String tieuDe,
        String moTa,
        BigDecimal soTien,
        String trangThai,
        LocalDateTime thoiGian
) {
}
