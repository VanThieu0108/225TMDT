package org.com.daugia.auctionbackend.sanpham.thucthe;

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
import org.com.daugia.auctionbackend.danhmuc.thucthe.DanhMuc;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "SanPham")
public class SanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaSanPham")
    private Integer maSanPham;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiBan", nullable = false)
    private NguoiDung nguoiBan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDanhMuc", nullable = false)
    private DanhMuc danhMuc;

    @Column(name = "TenSanPham", nullable = false, length = 255)
    private String tenSanPham;

    @Column(name = "MoTa")
    private String moTa;

    @Column(name = "TinhTrang", length = 50)
    private String tinhTrang;

    @Column(name = "SoLuong")
    private Integer soLuong;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;

    @Column(name = "LyDoTuChoi")
    private String lyDoTuChoi;

    @Column(name = "DaXoa")
    private Boolean daXoa;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @Column(name = "NgayCapNhat")
    private LocalDateTime ngayCapNhat;

    @Column(name = "NgayXoa")
    private LocalDateTime ngayXoa;
}
