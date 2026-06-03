package org.com.daugia.auctionbackend.giaodichthanhtoan.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.thanhtoan.thucthe.ThanhToan;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "GiaoDichThanhToan")
public class GiaoDichThanhToan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaGiaoDich")
    private Integer maGiaoDich;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaThanhToan", nullable = false)
    private ThanhToan thanhToan;

    @Column(name = "MaGiaoDichCong", length = 100)
    private String maGiaoDichCong;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;

    @Column(name = "NoiDung")
    private String noiDung;

    @Column(name = "ThoiGian")
    private LocalDateTime thoiGian;
}
