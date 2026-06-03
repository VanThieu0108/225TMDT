package org.com.daugia.auctionbackend.phanquyennguoidung.thucthe;

import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.vaitro.thucthe.VaiTro;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "PhanQuyenNguoiDung")
public class PhanQuyenNguoiDung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaPhanQuyen")
    private Integer maPhanQuyen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDung", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaVaiTro", nullable = false)
    private VaiTro vaiTro;

    @Column(name = "ThoiGianGan")
    private LocalDateTime thoiGianGan;
}
