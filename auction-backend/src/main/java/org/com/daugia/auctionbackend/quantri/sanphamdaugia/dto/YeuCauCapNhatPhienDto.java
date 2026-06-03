package org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record YeuCauCapNhatPhienDto(
        BigDecimal giaKhoiDiem,
        BigDecimal buocGia,
        BigDecimal giaMuaNgay,
        LocalDateTime thoiGianBatDau,
        LocalDateTime thoiGianKetThuc
) {
}
