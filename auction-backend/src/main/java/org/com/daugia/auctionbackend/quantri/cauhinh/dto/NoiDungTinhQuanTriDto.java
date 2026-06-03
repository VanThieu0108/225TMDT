package org.com.daugia.auctionbackend.quantri.cauhinh.dto;

import java.time.LocalDateTime;

public record NoiDungTinhQuanTriDto(
        Integer maNoiDung,
        String khoaNoiDung,
        String tieuDe,
        String loaiNoiDung,
        String noiDung,
        String trangThai,
        LocalDateTime ngayTao,
        LocalDateTime ngayCapNhat,
        Integer maAdminCapNhat
) {
}
