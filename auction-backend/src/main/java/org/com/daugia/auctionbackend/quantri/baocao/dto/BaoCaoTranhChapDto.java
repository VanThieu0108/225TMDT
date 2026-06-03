package org.com.daugia.auctionbackend.quantri.baocao.dto;

import java.math.BigDecimal;
import java.util.List;

public record BaoCaoTranhChapDto(
        long tongTranhChap,
        long dangChoXuLy,
        long dangXuLy,
        long daXuLy,
        long moi7Ngay,
        BigDecimal tyLeTranhChap,
        long soTaiKhoanBiKhoa,
        long soTruongHopBiPhatCoc,
        BigDecimal tongTienBoiThuong,
        BigDecimal tongPhiQuanLy,
        List<DiemTranhChapDto> tranhChapTheoThoiGian
) {
}
