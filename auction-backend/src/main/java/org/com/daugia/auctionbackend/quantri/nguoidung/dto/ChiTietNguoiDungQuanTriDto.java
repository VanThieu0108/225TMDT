package org.com.daugia.auctionbackend.quantri.nguoidung.dto;

import java.util.List;

public record ChiTietNguoiDungQuanTriDto(
        NguoiDungQuanTriDto thongTin,
        SoDuNguoiDungDto soDu,
        List<MucLichSuNguoiDungDto> lichSuNapRut,
        List<MucLichSuNguoiDungDto> lichSuDatCoc,
        List<MucLichSuNguoiDungDto> lichSuBid,
        List<MucLichSuNguoiDungDto> lichSuGiaoDich,
        List<MucLichSuNguoiDungDto> lichSuDonHang,
        List<MucLichSuNguoiDungDto> lichSuTranhChap,
        UyTinNguoiDungQuanTriDto uyTin,
        List<MucLichSuNguoiDungDto> nhatKyHoatDong
) {
}
