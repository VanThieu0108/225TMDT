package org.com.daugia.auctionbackend.giaodichvinguoidung.thucthe;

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

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "GiaoDichViNguoiDung")
public class GiaoDichViNguoiDung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaGiaoDichVi")
    private Integer maGiaoDichVi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDung", nullable = false)
    private NguoiDung nguoiDung;

    @Column(name = "LoaiGiaoDich", nullable = false, length = 30)
    private String loaiGiaoDich;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "SoDuSauGiaoDich", precision = 18, scale = 2)
    private BigDecimal soDuSauGiaoDich;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;

    @Column(name = "NoiDung")
    private String noiDung;

    @Column(name = "MaThamChieu")
    private Integer maThamChieu;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;
}
