package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record GiaoDichViNguoiDungDonHangDto(
        Integer maGiaoDichVi,
        Integer maNguoiDung,
        String hoTenNguoiDung,
        String loaiGiaoDich,
        BigDecimal soTien,
        BigDecimal soDuSauGiaoDich,
        String trangThai,
        String noiDung,
        Integer maThamChieu,
        LocalDateTime ngayTao
) {
}
