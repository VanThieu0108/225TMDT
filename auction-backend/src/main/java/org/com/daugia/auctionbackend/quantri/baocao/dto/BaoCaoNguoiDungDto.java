package org.com.daugia.auctionbackend.quantri.baocao.dto;

import java.util.List;

public record BaoCaoNguoiDungDto(
        List<DiemNguoiDungMoiDto> nguoiDungMoiTheoThoiGian,
        List<TopNguoiDungDto> topSeller,
        List<TopNguoiDungDto> topBidder,
        long nguoiDungBiKhoa
) {
}
