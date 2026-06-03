package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.util.List;

public record TrangThaiDonHangQuanTriDto(
        List<String> donHang,
        List<String> thanhToan,
        List<String> escrow,
        List<String> vanChuyen
) {
}
