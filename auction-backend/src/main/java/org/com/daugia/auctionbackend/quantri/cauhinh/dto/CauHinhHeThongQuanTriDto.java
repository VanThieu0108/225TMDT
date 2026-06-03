package org.com.daugia.auctionbackend.quantri.cauhinh.dto;

import java.time.LocalDateTime;

public record CauHinhHeThongQuanTriDto(
        Integer maCauHinh,
        String khoa,
        String giaTri,
        String moTa,
        String trangThai,
        LocalDateTime ngayCapNhat
) {
}
