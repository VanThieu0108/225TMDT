package org.com.daugia.auctionbackend.quantri.nguoidung.dto;

import java.math.BigDecimal;
import java.util.List;

public record UyTinNguoiDungQuanTriDto(
        Integer maNguoiDung,
        BigDecimal diemUyTinHienTai,
        BigDecimal diemUyTinTinhToan,
        long soLanThangDauGia,
        long soLanThanhToanThanhCong,
        long soLanBiTranhChap,
        long soLanViPhamHuy,
        long soDanhGia,
        BigDecimal diemDanhGiaTrungBinh,
        List<MucLichSuNguoiDungDto> hanhViLienQuan
) {
}
