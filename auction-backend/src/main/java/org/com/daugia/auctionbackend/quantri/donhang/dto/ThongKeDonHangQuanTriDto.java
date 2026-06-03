package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;

public record ThongKeDonHangQuanTriDto(
        long tongDonHang,
        long choThanhToan,
        long daThanhToan,
        long dangGiao,
        long hoanThanh,
        long coTranhChap,
        BigDecimal tongGmv,
        BigDecimal doanhThuPhiNenTang,
        BigDecimal escrowDangGiu
) {
}
