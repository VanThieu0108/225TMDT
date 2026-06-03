package org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto;

import java.math.BigDecimal;

public record DieuKienDatCocDto(
        Integer maNguoiDung,
        Integer maPhienDauGia,
        BigDecimal soDuHienCo,
        BigDecimal tienDatCocYeuCau,
        BigDecimal tyLeDatCoc,
        Boolean duDieuKien,
        String nguonTinh,
        String ghiChu
) {
}
