package org.com.daugia.auctionbackend.quantri.baocao.dto;

import java.math.BigDecimal;

public record BaoCaoTongQuanDto(
        long tongNguoiDung,
        long tongPhienDauGia,
        long tongDonHang,
        BigDecimal gmv,
        BigDecimal doanhThuPhiNenTang,
        long tongTranhChap,
        long tongBid,
        long sanPhamMoi,
        BigDecimal tyLeChotDon
) {
}
