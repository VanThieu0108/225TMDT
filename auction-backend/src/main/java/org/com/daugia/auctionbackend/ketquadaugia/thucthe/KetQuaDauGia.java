package org.com.daugia.auctionbackend.ketquadaugia.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.lichsutragia.thucthe.LichSuTraGia;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.phiendaugia.thucthe.PhienDauGia;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "KetQuaDauGia")
public class KetQuaDauGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaKetQua")
    private Integer maKetQua;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhienDauGia", nullable = false)
    private PhienDauGia phienDauGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaLichSuTraGia")
    private LichSuTraGia lichSuTraGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiThang")
    private NguoiDung nguoiThang;

    @Column(name = "GiaKetThuc", precision = 18, scale = 2)
    private BigDecimal giaKetThuc;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;

    @Column(name = "NgayKetThuc")
    private LocalDateTime ngayKetThuc;
}
