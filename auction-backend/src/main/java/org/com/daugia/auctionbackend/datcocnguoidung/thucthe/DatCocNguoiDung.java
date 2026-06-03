package org.com.daugia.auctionbackend.datcocnguoidung.thucthe;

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
@Table(name = "DatCocNguoiDung")
public class DatCocNguoiDung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDatCoc")
    private Integer maDatCoc;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDung", nullable = false)
    private NguoiDung nguoiDung;

    @Column(name = "LoaiDatCoc", nullable = false, length = 30)
    private String loaiDatCoc;

    @Column(name = "MaPhienDauGia", nullable = false)
    private Integer maPhienDauGia;

    @Column(name = "GiaTriCoSo", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaTriCoSo;

    @Column(name = "TyLeDatCoc", precision = 5, scale = 2)
    private BigDecimal tyLeDatCoc;

    @Column(name = "TyLeBoiThuong", precision = 5, scale = 2)
    private BigDecimal tyLeBoiThuong;

    @Column(name = "TyLePhiQuanLy", precision = 5, scale = 2)
    private BigDecimal tyLePhiQuanLy;

    @Column(name = "SoTienDatCoc", nullable = false, precision = 18, scale = 2)
    private BigDecimal soTienDatCoc;

    @Column(name = "SoTienBoiThuong", precision = 18, scale = 2)
    private BigDecimal soTienBoiThuong;

    @Column(name = "SoTienPhiQuanLy", precision = 18, scale = 2)
    private BigDecimal soTienPhiQuanLy;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;

    @Column(name = "NgayHoanTra")
    private LocalDateTime ngayHoanTra;

    @Column(name = "NgayKhauTru")
    private LocalDateTime ngayKhauTru;

    @Column(name = "GhiChu")
    private String ghiChu;
}
