package org.com.daugia.auctionbackend.quantri.auditlog.dto;

import java.util.List;

public record TrangCanhBaoGianLanDto(
        List<CanhBaoGianLanQuanTriDto> noiDung,
        long tongSo,
        int trang,
        int kichThuoc,
        int tongTrang,
        long choXuLy,
        long mucCao
) {
}
