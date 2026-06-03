package org.com.daugia.auctionbackend.quantri.hoso.dto;

import java.time.LocalDateTime;
import java.util.List;

public record HoSoAdminDto(
        Integer maNguoiDung,
        String hoTen,
        String email,
        String soDienThoai,
        List<String> vaiTro,
        String trangThai,
        LocalDateTime ngayTao
) {
}
