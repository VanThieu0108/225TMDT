package org.com.daugia.auctionbackend.phiendaugia.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TaoPhienDauGiaDTO {
    private String tenSanPham;
    private String tenDanhMuc; // Hoặc ID danh mục tùy thuộc vào Backend
    private String tinhTrang;
    private String moTa;
    private BigDecimal giaKhoiDiem;
    private BigDecimal giaMuaDut; // reservePrice
    private Integer thoiGianDauGiaNgay; // duration
    private String thuongHieu; // artist
    // Thông tin hình ảnh có thể là list URL
    // private List<String> hinhAnh;
}