package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ThongTinDonHangTranhChapDto(
        Integer maDonHang,
        String trangThai,
        BigDecimal tongTien,
        String tenNguoiNhan,
        String soDienThoai,
        String diaChi,
        LocalDateTime ngayDatHang,
        LocalDateTime ngayCapNhat
) {
}
