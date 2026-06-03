package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.time.LocalDateTime;

public record BangChungTranhChapDto(
        Integer maBangChung,
        String duongDanTep,
        String moTa,
        LocalDateTime ngayTao
) {
}
