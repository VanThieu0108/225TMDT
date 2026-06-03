package org.com.daugia.auctionbackend.quantri.nguoidung.dto;

import java.util.List;

public record TrangNguoiDungQuanTriDto(
        List<NguoiDungQuanTriDto> noiDung,
        long tongSo,
        int trang,
        int kichThuoc,
        int tongTrang
) {
}
