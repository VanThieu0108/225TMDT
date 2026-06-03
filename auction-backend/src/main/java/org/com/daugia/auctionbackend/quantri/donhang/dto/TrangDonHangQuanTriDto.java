package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.util.List;

public record TrangDonHangQuanTriDto(
        List<DonHangQuanTriDto> noiDung,
        long tongSo,
        int trang,
        int kichThuoc,
        int tongTrang
) {
}
