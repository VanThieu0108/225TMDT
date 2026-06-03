package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.time.LocalDateTime;

public record TranhChapQuanTriDto(
        Integer maTranhChap,
        Integer maDonHang,
        String nguoiKhieuNai,
        String emailNguoiKhieuNai,
        String nguoiBiKhieuNai,
        String emailNguoiBiKhieuNai,
        String sanPhamLienQuan,
        String lyDo,
        String trangThai,
        LocalDateTime ngayTao,
        LocalDateTime ngayCapNhat,
        String mucDoUuTien
) {
}
