package org.com.daugia.auctionbackend.quantri.bangdieukhien.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MucCanhBaoDto(
        Integer id,
        String tieuDe,
        String moTa,
        String loai,
        String mucDo,
        String trangThai,
        BigDecimal giaTri,
        LocalDateTime thoiGian,
        String lienKetXuLy
) {
}
