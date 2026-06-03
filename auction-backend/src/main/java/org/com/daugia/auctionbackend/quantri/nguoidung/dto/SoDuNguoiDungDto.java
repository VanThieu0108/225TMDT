package org.com.daugia.auctionbackend.quantri.nguoidung.dto;

import java.math.BigDecimal;

public record SoDuNguoiDungDto(
        Integer maNguoiDung,
        BigDecimal soDuTaiKhoan,
        BigDecimal soDuDatCoc,
        BigDecimal tongDatCocDangGiu,
        BigDecimal tyLeDatCoc,
        BigDecimal datCocYeuCauGanNhat,
        boolean canhBaoThieuDatCoc
) {
}
