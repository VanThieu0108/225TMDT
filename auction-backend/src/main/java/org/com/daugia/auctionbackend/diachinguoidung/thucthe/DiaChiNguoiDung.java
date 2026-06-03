package org.com.daugia.auctionbackend.diachinguoidung.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "DiaChiNguoiDung")
public class DiaChiNguoiDung {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDiaChi")
    private Integer maDiaChi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDung", nullable = false)
    private NguoiDung nguoiDung;

    @Column(name = "HoTenNguoiNhan", nullable = false, length = 150)
    private String hoTenNguoiNhan;

    @Column(name = "SoDienThoai", nullable = false, length = 20)
    private String soDienThoai;

    @Column(name = "DiaChiChiTiet", nullable = false, length = 500)
    private String diaChiChiTiet;

    @Column(name = "PhuongXa", length = 100)
    private String phuongXa;

    @Column(name = "QuanHuyen", length = 100)
    private String quanHuyen;

    @Column(name = "TinhThanh", length = 100)
    private String tinhThanh;

    @Column(name = "LaMacDinh")
    private Boolean laMacDinh;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @Column(name = "NgayCapNhat")
    private LocalDateTime ngayCapNhat;
}
