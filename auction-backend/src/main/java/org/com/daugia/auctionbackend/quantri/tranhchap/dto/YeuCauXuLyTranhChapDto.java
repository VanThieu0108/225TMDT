package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.math.BigDecimal;

public record YeuCauXuLyTranhChapDto(
        String ketQuaXuLy,
        String decision,
        String ghiChuNoiBo,
        String hanhDongXuLy,
        BigDecimal soTienHoan,
        Integer nguoiDuocXuLy,
        String benViPham,
        BigDecimal soTienBoiThuong,
        BigDecimal soTienPhiQuanLy
) {
}
