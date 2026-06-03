package org.com.daugia.auctionbackend.quantri.baocao.dto;

import java.math.BigDecimal;
import java.util.List;

public record BaoCaoDoanhThuDto(
        String groupBy,
        String fromDate,
        String toDate,
        BigDecimal tongGmv,
        BigDecimal tongDoanhThuPhiNenTang,
        long tongThanhToanThanhCong,
        long tongDonDaThanhToan,
        long tongEscrowDangGiu,
        BigDecimal tongTienEscrowDangGiu,
        List<DiemDoanhThuDto> duLieu
) {
}
