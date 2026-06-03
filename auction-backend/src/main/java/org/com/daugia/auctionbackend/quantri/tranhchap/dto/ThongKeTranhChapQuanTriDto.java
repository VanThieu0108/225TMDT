package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ThongKeTranhChapQuanTriDto(
        long tongTranhChap,
        long dangChoXuLy,
        long dangXuLy,
        long daXuLy,
        long daHuy,
        BigDecimal tyLeTranhChap,
        BigDecimal tyLeDaXuLy,
        long trongBayNgay,
        BigDecimal tongTienBoiThuong,
        BigDecimal tongPhiQuanLy,
        Map<String, Long> theoTrangThai,
        Map<String, Long> theoKetQuaXuLy
) {
}
