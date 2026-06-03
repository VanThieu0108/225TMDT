package org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto;

import java.util.List;

public record TrangSanPhamDauGiaDto(
        List<SanPhamDauGiaDto> noiDung,
        long tongSo,
        int trang,
        int kichThuoc,
        int tongTrang
) {
}
