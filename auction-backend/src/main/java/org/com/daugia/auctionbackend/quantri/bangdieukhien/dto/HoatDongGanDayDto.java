package org.com.daugia.auctionbackend.quantri.bangdieukhien.dto;

import java.time.LocalDateTime;

public record HoatDongGanDayDto(
        Integer id,
        String loai,
        String tieuDe,
        String moTa,
        String nguoiThucHien,
        String anhDaiDien,
        LocalDateTime thoiGian,
        String bieuTuong
) {
}
