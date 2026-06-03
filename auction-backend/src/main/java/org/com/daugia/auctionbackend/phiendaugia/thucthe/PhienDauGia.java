package org.com.daugia.auctionbackend.phiendaugia.thucthe;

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
import org.com.daugia.auctionbackend.sanpham.thucthe.SanPham;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "PhienDauGia")
public class PhienDauGia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaPhienDauGia")
    private Integer maPhienDauGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaSanPham", nullable = false)
    private SanPham sanPham;

    @Column(name = "ThoiGianBatDau", nullable = false)
    private LocalDateTime thoiGianBatDau;

    @Column(name = "ThoiGianKetThuc", nullable = false)
    private LocalDateTime thoiGianKetThuc;

    @Column(name = "GiaKhoiDiem", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaKhoiDiem;

    @Column(name = "BuocGia", nullable = false, precision = 18, scale = 2)
    private BigDecimal buocGia;

    @Column(name = "GiaMuaNgay", precision = 18, scale = 2)
    private BigDecimal giaMuaNgay;

    @Column(name = "GiaHienTai", precision = 18, scale = 2)
    private BigDecimal giaHienTai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiGiuGiaCaoNhat")
    private NguoiDung nguoiGiuGiaCaoNhat;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;

    @Column(name = "TrangThaiDuyet", length = 30)
    private String trangThaiDuyet;

    @Column(name = "LyDoTuChoi")
    private String lyDoTuChoi;

    @Column(name = "SoLanGiaHan")
    private Integer soLanGiaHan;

    @Column(name = "SoLanGiaHanToiDa")
    private Integer soLanGiaHanToiDa;

    @Column(name = "CuaSoChongSnipingGiay")
    private Integer cuaSoChongSnipingGiay;

    @Column(name = "ThoiGianGiaHanGiay")
    private Integer thoiGianGiaHanGiay;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @Column(name = "NgayCapNhat")
    private LocalDateTime ngayCapNhat;
}
