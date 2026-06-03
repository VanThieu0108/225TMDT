package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ThongTinDonHangDto(
        Integer maDonHang,
        String tenNguoiNhan,
        String soDienThoai,
        String diaChi,
        String trangThai,
        BigDecimal tongTien,
        LocalDateTime ngayDatHang,
        LocalDateTime ngayCapNhat
) {
}
