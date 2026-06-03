package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.math.BigDecimal;
import java.util.List;

public record KyQuyDonHangDto(
        BigDecimal giaTriCoSo,
        BigDecimal tyLeDatCocMongMuon,
        BigDecimal tyLeDatCocCauHinh,
        BigDecimal tyLeDatCocDb,
        BigDecimal tyLeDatCocHienThi,
        BigDecimal tienCocYeuCau,
        BigDecimal tienCocNguoiMua,
        String trangThaiCocNguoiMua,
        BigDecimal tienCocNguoiBan,
        String trangThaiCocNguoiBan,
        BigDecimal tongEscrow,
        String trangThaiEscrow,
        BigDecimal soTienCoTheBoiThuong,
        BigDecimal phiQuanLyNenTang,
        String congThucHienThi,
        List<String> ghiChu
) {
}
