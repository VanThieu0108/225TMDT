package org.com.daugia.auctionbackend.thanhtoan.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.donhang.thucthe.DonHang;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ThanhToan")
public class ThanhToan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaThanhToan")
    private Integer maThanhToan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDonHang", nullable = false)
    private DonHang donHang;

    @Column(name = "PhuongThuc", nullable = false, length = 50)
    private String phuongThuc;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "ThoiGianThanhToan")
    private LocalDateTime thoiGianThanhToan;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @Column(name = "NgayCapNhat")
    private LocalDateTime ngayCapNhat;
}
