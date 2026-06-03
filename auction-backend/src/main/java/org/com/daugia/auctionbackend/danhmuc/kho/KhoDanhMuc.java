package org.com.daugia.auctionbackend.danhmuc.kho;

import org.com.daugia.auctionbackend.danhmuc.thucthe.DanhMuc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KhoDanhMuc extends JpaRepository<DanhMuc, Integer> {
    Optional<DanhMuc> findByTenDanhMuc(String tenDanhMuc);
}