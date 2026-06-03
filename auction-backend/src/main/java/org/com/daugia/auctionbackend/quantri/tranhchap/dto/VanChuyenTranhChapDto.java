package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.time.LocalDateTime;

public record VanChuyenTranhChapDto(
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
