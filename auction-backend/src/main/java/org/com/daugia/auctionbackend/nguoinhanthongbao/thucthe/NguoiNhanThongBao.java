package org.com.daugia.auctionbackend.nguoinhanthongbao.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.thongbao.thucthe.ThongBao;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "NguoiNhanThongBao")
public class NguoiNhanThongBao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaNguoiNhan")
    private Integer maNguoiNhan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaThongBao", nullable = false)
    private ThongBao thongBao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNguoiDung", nullable = false)
    private NguoiDung nguoiDung;

    @Column(name = "DaDoc")
    private Boolean daDoc;

    @Column(name = "ThoiGianDoc")
    private LocalDateTime thoiGianDoc;
}
