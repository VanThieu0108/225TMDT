package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.time.LocalDateTime;

public record VanChuyenDonHangDto(
        Integer maVanChuyen,
        String donViVanChuyen,
        String maVanDon,
        String trangThai,
        LocalDateTime ngayGui,
        LocalDateTime ngayGiaoDuKien,
        LocalDateTime ngayGiaoThanhCong,
        LocalDateTime ngayTao,
        LocalDateTime ngayCapNhat
) {
}
