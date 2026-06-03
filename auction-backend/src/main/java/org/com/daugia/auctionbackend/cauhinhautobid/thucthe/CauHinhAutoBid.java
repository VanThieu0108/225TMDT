package org.com.daugia.auctionbackend.cauhinhautobid.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.phiendaugia.thucthe.PhienDauGia;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "CauHinhAutoBid")
public class CauHinhAutoBid {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaAutoBid")
    private Integer maAutoBid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhienDauGia", nullable = false)
    private PhienDauGia phienDauGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDung", nullable = false)
    private NguoiDung nguoiDung;

    @Column(name = "GiaToiDa", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaToiDa;

    @Column(name = "TrangThai", length = 20)
    private String trangThai;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @Column(name = "NgayCapNhat")
    private LocalDateTime ngayCapNhat;
}
