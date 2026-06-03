package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.time.LocalDateTime;

public record TranhChapDonHangDto(
        Integer maTranhChap,
        String nguoiKhieuNai,
        String nguoiBiKhieuNai,
        String lyDo,
        String trangThai,
        String ketQuaXuLy,
        String ghiChuXuLy,
        LocalDateTime ngayTao,
        LocalDateTime ngayXuLy
) {
}
