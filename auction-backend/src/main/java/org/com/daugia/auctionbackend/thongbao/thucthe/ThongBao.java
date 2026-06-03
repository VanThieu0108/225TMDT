package org.com.daugia.auctionbackend.thongbao.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.donhang.thucthe.DonHang;
import org.com.daugia.auctionbackend.phiendaugia.thucthe.PhienDauGia;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ThongBao")
public class ThongBao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaThongBao")
    private Integer maThongBao;

    @Column(name = "TieuDe", nullable = false, length = 255)
    private String tieuDe;

    @Column(name = "NoiDung", nullable = false)
    private String noiDung;

    @Column(name = "Loai", length = 50)
    private String loai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhienDauGia")
    private PhienDauGia phienDauGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDonHang")
    private DonHang donHang;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;
}
