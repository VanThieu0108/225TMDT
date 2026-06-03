package org.com.daugia.auctionbackend.cauhinhhethong.thucthe;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "CauHinhHeThong")
public class CauHinhHeThong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaCauHinh")
    private Integer maCauHinh;

    @Column(name = "Khoa", nullable = false, length = 100)
    private String khoa;

    @Column(name = "GiaTri", nullable = false, length = 255)
    private String giaTri;

    @Column(name = "MoTa", length = 255)
    private String moTa;

    @Column(name = "NgayCapNhat")
    private LocalDateTime ngayCapNhat;
}
