package org.com.daugia.auctionbackend.quantri.nguoidung.dto;

import java.util.List;

public record BoLocNguoiDungQuanTriDto(
        List<String> vaiTro,
        List<String> trangThai
) {
}
