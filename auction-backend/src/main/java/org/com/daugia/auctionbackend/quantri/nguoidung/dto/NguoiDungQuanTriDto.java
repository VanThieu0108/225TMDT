package org.com.daugia.auctionbackend.quantri.nguoidung.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record NguoiDungQuanTriDto(
        Integer maNguoiDung,
        String hoTen,
        String email,
        String soDienThoai,
        List<String> vaiTro,
        BigDecimal diemUyTin,
        BigDecimal soDuTaiKhoan,
        BigDecimal soDuDatCoc,
        BigDecimal datCocYeuCauGanNhat,
        boolean canhBaoThieuDatCoc,
        LocalDateTime ngayTao,
        String trangThai
) {
}
