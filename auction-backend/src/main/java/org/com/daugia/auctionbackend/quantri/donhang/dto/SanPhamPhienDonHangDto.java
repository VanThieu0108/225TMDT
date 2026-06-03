package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SanPhamPhienDonHangDto(
        Integer maChiTiet,
        Integer maSanPham,
        String tenSanPham,
        String anhSanPham,
        String trangThaiSanPham,
        Integer maPhienDauGia,
        BigDecimal giaKhoiDiem,
        BigDecimal giaHienTai,
        String trangThaiPhien,
        LocalDateTime thoiGianBatDau,
        LocalDateTime thoiGianKetThuc,
        Integer maKetQua,
        BigDecimal giaKetThuc,
        String trangThaiKetQua,
        LocalDateTime ngayKetThuc,
        Integer soLuong,
        BigDecimal donGia,
        String nguoiThangDauGia
) {
}
