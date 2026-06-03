package org.com.daugia.auctionbackend.tranhchap.thucthe;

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
import org.com.daugia.auctionbackend.donhang.thucthe.DonHang;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "TranhChap")
public class TranhChap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaTranhChap")
    private Integer maTranhChap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDonHang", nullable = false)
    private DonHang donHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiKhieuNai", nullable = false)
    private NguoiDung nguoiKhieuNai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiBiKhieuNai")
    private NguoiDung nguoiBiKhieuNai;

    @Column(name = "LyDo", nullable = false)
    private String lyDo;

    @Column(name = "TrangThai", length = 50)
    private String trangThai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaAdminXuLy")
    private NguoiDung adminXuLy;

    @Column(name = "KetQuaXuLy", length = 50)
    private String ketQuaXuLy;

    @Column(name = "GhiChuXuLy")
    private String ghiChuXuLy;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @Column(name = "NgayXuLy")
    private LocalDateTime ngayXuLy;
}
