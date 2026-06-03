package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DonHangQuanTriDto(
        Integer maDonHang,
        NguoiDungDonHangDto nguoiMua,
        NguoiDungDonHangDto nguoiBan,
        String sanPham,
        BigDecimal tongTien,
        String trangThaiDonHang,
        String trangThaiThanhToan,
        String trangThaiEscrow,
        String trangThaiVanChuyen,
        LocalDateTime ngayTao,
        LocalDateTime ngayCapNhat
) {
}
