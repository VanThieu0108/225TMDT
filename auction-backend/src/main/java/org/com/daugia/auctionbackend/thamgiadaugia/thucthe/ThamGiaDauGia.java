package org.com.daugia.auctionbackend.thamgiadaugia.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.phiendaugia.thucthe.PhienDauGia;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ThamGiaDauGia")
public class ThamGiaDauGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaThamGia")
    private Integer maThamGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhienDauGia", nullable = false)
    private PhienDauGia phienDauGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDung", nullable = false)
    private NguoiDung nguoiDung;

    @Column(name = "ThoiGianThamGia")
    private LocalDateTime thoiGianThamGia;
}
