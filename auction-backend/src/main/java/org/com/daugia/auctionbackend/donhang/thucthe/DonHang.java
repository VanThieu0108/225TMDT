package org.com.daugia.auctionbackend.donhang.thucthe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "DonHang")
public class DonHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDonHang")
    private Integer maDonHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiMua", nullable = false)
    private NguoiDung nguoiMua;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiBan", nullable = false)
    private NguoiDung nguoiBan;

    @Column(name = "TenNguoiNhan", length = 150)
    private String tenNguoiNhan;

    @Column(name = "SoDienThoai", length = 20)
    private String soDienThoai;

    @Column(name = "DiaChi", length = 500)
    private String diaChi;

    @Column(name = "TrangThai", length = 40)
    private String trangThai;

    @Column(name = "TongTien", precision = 18, scale = 2)
    private BigDecimal tongTien;

    @Column(name = "NgayDatHang")
    private LocalDateTime ngayDatHang;

    @Column(name = "NgayCapNhat")
    private LocalDateTime ngayCapNhat;
}
