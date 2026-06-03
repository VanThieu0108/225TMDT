package org.com.daugia.auctionbackend.quantri.cauhinh.dto;

import java.time.LocalDateTime;

public record DanhMucQuanTriDto(
        Integer maDanhMuc,
        String tenDanhMuc,
        String moTa,
        String trangThai,
        Boolean daXoa,
        Integer soSanPham,
        LocalDateTime ngayTao,
        LocalDateTime ngayCapNhat
) {
}
