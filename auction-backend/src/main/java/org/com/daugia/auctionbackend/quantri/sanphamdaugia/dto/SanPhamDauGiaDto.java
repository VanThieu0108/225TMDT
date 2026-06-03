package org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SanPhamDauGiaDto(
        Integer maSanPham,
        Integer maPhienDauGia,
        String tenSanPham,
        String duongDanAnh,
        Boolean laAnhChinh,
        Integer maNguoiBan,
        String tenNguoiBan,
        String tenDanhMuc,
        LocalDateTime ngayTao,
        BigDecimal giaKhoiDiem,
        BigDecimal buocGia,
        BigDecimal giaHienTai,
        BigDecimal giaMuaNgay,
        LocalDateTime thoiGianBatDau,
        LocalDateTime thoiGianKetThuc,
        String trangThaiSanPham,
        String trangThaiPhien,
        String trangThaiDuyet,
        BigDecimal soDuNguoiBan,
        BigDecimal tienDatCocYeuCau,
        BigDecimal tyLeDatCoc,
        Boolean duDieuKienDatCoc,
        Integer soLuotTraGia,
        Integer soNguoiThamGia
) {
}
