package org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BidSanPhamDauGiaDto(
        Integer maLichSuTraGia,
        Integer maNguoiDung,
        String tenNguoiBid,
        String emailNguoiBid,
        BigDecimal giaTra,
        String loaiTraGia,
        LocalDateTime thoiGianTraGia,
        String diaChiIp,
        String thietBi,
        Boolean hopLe
) {
}
