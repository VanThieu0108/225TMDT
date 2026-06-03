package org.com.daugia.auctionbackend.escrow.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.donhang.thucthe.DonHang;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "Escrow")
public class Escrow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaEscrow")
    private Integer maEscrow;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDonHang", nullable = false)
    private DonHang donHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiMua", nullable = false)
    private NguoiDung nguoiMua;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiBan", nullable = false)
    private NguoiDung nguoiBan;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;

    @Column(name = "NgayGiuTien")
    private LocalDateTime ngayGiuTien;

    @Column(name = "NgayGiaiNgan")
    private LocalDateTime ngayGiaiNgan;

    @Column(name = "NgayHoanTien")
    private LocalDateTime ngayHoanTien;

    @Column(name = "GhiChu")
    private String ghiChu;
}
