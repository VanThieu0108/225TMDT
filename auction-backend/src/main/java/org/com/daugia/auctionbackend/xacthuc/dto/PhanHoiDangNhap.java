package org.com.daugia.auctionbackend.xacthuc.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhanHoiDangNhap {
    private Integer maNguoiDung;
    private String email;
    private String hoTen;
    private String vaiTro;
    private String anhDaiDien;
}