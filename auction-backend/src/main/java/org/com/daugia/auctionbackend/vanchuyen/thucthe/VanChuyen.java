package org.com.daugia.auctionbackend.vanchuyen.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.donhang.thucthe.DonHang;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "VanChuyen")
public class VanChuyen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaVanChuyen")
    private Integer maVanChuyen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDonHang", nullable = false)
    private DonHang donHang;

    @Column(name = "DonViVanChuyen", length = 100)
    private String donViVanChuyen;

    @Column(name = "MaVanDon", length = 100)
    private String maVanDon;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;

    @Column(name = "NgayGui")
    private LocalDateTime ngayGui;

    @Column(name = "NgayGiaoDuKien")
    private LocalDateTime ngayGiaoDuKien;

    @Column(name = "NgayGiaoThanhCong")
    private LocalDateTime ngayGiaoThanhCong;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @Column(name = "NgayCapNhat")
    private LocalDateTime ngayCapNhat;
}
