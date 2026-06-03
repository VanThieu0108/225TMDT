package org.com.daugia.auctionbackend.theodoidaugia.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.phiendaugia.thucthe.PhienDauGia;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "TheoDoiDauGia")
public class TheoDoiDauGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaTheoDoi")
    private Integer maTheoDoi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDung", nullable = false)
    private NguoiDung nguoiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhienDauGia", nullable = false)
    private PhienDauGia phienDauGia;

    @Column(name = "NgayTheoDoi")
    private LocalDateTime ngayTheoDoi;
}
