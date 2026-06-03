package org.com.daugia.auctionbackend.nguoidung.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "NguoiDung")
public class NguoiDung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaNguoiDung")
    private Integer maNguoiDung;

    @Column(name = "Email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "SoDienThoai", length = 20)
    private String soDienThoai;

    @Column(name = "MatKhau", nullable = false, length = 255)
    private String matKhau;

    @Column(name = "HoTen", nullable = false, length = 150)
    private String hoTen;

    @Column(name = "AnhDaiDien", length = 500)
    private String anhDaiDien;

    @Column(name = "NgaySinh")
    private LocalDate ngaySinh;

    @Column(name = "GioiTinh", length = 20)
    private String gioiTinh;

    @Column(name = "TrangThai", length = 30)
    private String trangThai = "HoatDong";

    @Column(name = "DiemUyTin", precision = 5, scale = 2)
    private BigDecimal diemUyTin = BigDecimal.ZERO;

    @Column(name = "DaXoa")
    private Boolean daXoa = false;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @Column(name = "NgayCapNhat")
    private LocalDateTime ngayCapNhat;

    @Column(name = "NgayXoa")
    private LocalDateTime ngayXoa;
}
