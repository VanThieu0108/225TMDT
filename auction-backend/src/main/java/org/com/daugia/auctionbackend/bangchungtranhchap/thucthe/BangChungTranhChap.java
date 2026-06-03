package org.com.daugia.auctionbackend.bangchungtranhchap.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.com.daugia.auctionbackend.tranhchap.thucthe.TranhChap;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "BangChungTranhChap")
public class BangChungTranhChap {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaBangChung")
    private Integer maBangChung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaTranhChap", nullable = false)
    private TranhChap tranhChap;

    @Column(name = "DuongDanTep", nullable = false, length = 500)
    private String duongDanTep;

    @Column(name = "MoTa")
    private String moTa;

    @Column(name = "NgayTao")
    private LocalDateTime ngayTao;
}
