package org.com.daugia.auctionbackend.quantri.baocao.dto;

import java.math.BigDecimal;

public record TopPhienDauGiaDto(
        Integer maPhienDauGia,
        Integer maSanPham,
        String tenSanPham,
        String tenDanhMuc,
        String trangThai,
        long soBid,
        BigDecimal giaCaoNhat
) {
}
