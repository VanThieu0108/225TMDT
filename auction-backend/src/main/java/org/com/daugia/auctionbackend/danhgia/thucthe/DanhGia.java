package org.com.daugia.auctionbackend.danhgia.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.donhang.thucthe.DonHang;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "DanhGia")
public class DanhGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDanhGia")
    private Integer maDanhGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDonHang", nullable = false)
    private DonHang donHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDanhGia", nullable = false)
    private NguoiDung nguoiDanhGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDuocDanhGia", nullable = false)
    private NguoiDung nguoiDuocDanhGia;

    @Column(name = "SoSao", nullable = false)
    private Integer soSao;

    @Column(name = "BinhLuan")
    private String binhLuan;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;
}
