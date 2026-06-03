package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.util.List;

public record TrangTranhChapQuanTriDto(
        List<TranhChapQuanTriDto> noiDung,
        long tongSo,
        int trang,
        int kichThuoc,
        int tongTrang
) {
}
