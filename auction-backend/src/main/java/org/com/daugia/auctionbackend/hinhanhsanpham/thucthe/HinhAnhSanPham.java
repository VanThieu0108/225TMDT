package org.com.daugia.auctionbackend.hinhanhsanpham.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.sanpham.thucthe.SanPham;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "HinhAnhSanPham")
public class HinhAnhSanPham {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaHinhAnh")
    private Integer maHinhAnh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaSanPham", nullable = false)
    private SanPham sanPham;

    @Column(name = "DuongDanAnh", nullable = false, length = 500)
    private String duongDanAnh;

    @Column(name = "LaAnhChinh")
    private Boolean laAnhChinh;

    @Column(name = "ThuTuHienThi")
    private Integer thuTuHienThi;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;
}
