package org.com.daugia.auctionbackend.sanpham.kho;

import org.com.daugia.auctionbackend.sanpham.thucthe.SanPham;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KhoSanPham extends JpaRepository<SanPham, Integer> {
}