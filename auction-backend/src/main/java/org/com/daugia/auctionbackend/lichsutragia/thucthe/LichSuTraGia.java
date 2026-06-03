package org.com.daugia.auctionbackend.lichsutragia.thucthe;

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
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.phiendaugia.thucthe.PhienDauGia;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "LichSuTraGia")
public class LichSuTraGia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaLichSuTraGia")
    private Integer maLichSuTraGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhienDauGia", nullable = false)
    private PhienDauGia phienDauGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDung", nullable = false)
    private NguoiDung nguoiDung;

    @Column(name = "GiaTra", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaTra;

    @Column(name = "ThoiGianTraGia")
    private LocalDateTime thoiGianTraGia;

    @Column(name = "LoaiTraGia", length = 20)
    private String loaiTraGia;

    @Column(name = "DiaChiIp", length = 45)
    private String diaChiIp;

    @Column(name = "ThietBi", length = 255)
    private String thietBi;

    @Column(name = "HopLe")
    private Boolean hopLe;
}
