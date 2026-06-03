package org.com.daugia.auctionbackend.nhatkyhethong.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "NhatKyHeThong")
public class NhatKyHeThong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaLog")
    private Integer maLog;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiThucHien")
    private NguoiDung nguoiThucHien;

    @Column(name = "HanhDong", nullable = false, length = 255)
    private String hanhDong;

    @Column(name = "DoiTuong", nullable = false, length = 100)
    private String doiTuong;

    @Column(name = "MaDoiTuong")
    private Integer maDoiTuong;

    @Column(name = "ThoiGian")
    private LocalDateTime thoiGian;

    @Column(name = "DiaChiIp", length = 45)
    private String diaChiIp;

    @Column(name = "NoiDungChiTiet")
    private String noiDungChiTiet;
}
