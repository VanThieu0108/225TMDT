package org.com.daugia.auctionbackend.quantri.baocao.dto;

import java.util.List;

public record BaoCaoDauGiaDto(
        long tongPhien,
        long choDuyet,
        long sapDienRa,
        long dangDienRa,
        long daKetThuc,
        long biTuChoi,
        long daHuy,
        long thatBai,
        long tongBid,
        long tongNguoiThamGia,
        java.math.BigDecimal tyLePhienThanhCong,
        java.math.BigDecimal tyLePhienKhongCoNguoiThamGia,
        List<TopPhienDauGiaDto> topPhienNhieuBid
) {
}
