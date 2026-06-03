package org.com.daugia.auctionbackend.canhbaogianlan.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.phiendaugia.thucthe.PhienDauGia;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "CanhBaoGianLan")
public class CanhBaoGianLan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaCanhBao")
    private Integer maCanhBao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDung")
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhienDauGia")
    private PhienDauGia phienDauGia;

    @Column(name = "LoaiCanhBao", nullable = false, length = 50)
    private String loaiCanhBao;

    @Column(name = "MucDo", length = 20)
    private String mucDo;

    @Column(name = "NoiDung", nullable = false)
    private String noiDung;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaAdminXuLy")
    private NguoiDung adminXuLy;

    @Column(name = "NgayXuLy")
    private LocalDateTime ngayXuLy;

    @Column(name = "GhiChuXuLy")
    private String ghiChuXuLy;
}
