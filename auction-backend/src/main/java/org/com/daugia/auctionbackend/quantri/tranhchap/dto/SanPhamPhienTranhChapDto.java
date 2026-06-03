package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SanPhamPhienTranhChapDto(
        Integer maChiTiet,
        Integer maPhienDauGia,
        Integer maSanPham,
        String tenSanPham,
        String anhSanPham,
        BigDecimal donGia,
        Integer soLuong,
        BigDecimal giaKhoiDiem,
        BigDecimal giaHienTai,
        BigDecimal giaKetThuc,
        String nguoiThangDauGia,
        String nguoiBan,
        String trangThaiPhien,
        LocalDateTime thoiGianBatDau,
        LocalDateTime thoiGianKetThuc
) {
}
