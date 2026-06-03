package org.com.daugia.auctionbackend.phiendaugia.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DanhSachDauGiaDTO {
    private Integer id;
    private String title;
    private String category;
    private String condition;
    private String artist;
    private BigDecimal startingPrice;
    private BigDecimal currentBid;
    private Integer bidsCount;
    private String sellerName;
    private String sellerAvatar;
    private LocalDateTime endTime;
    private String status;
    private String image;
}