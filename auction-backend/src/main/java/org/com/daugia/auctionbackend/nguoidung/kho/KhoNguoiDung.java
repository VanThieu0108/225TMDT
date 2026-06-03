package org.com.daugia.auctionbackend.nguoidung.kho;

import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KhoNguoiDung extends JpaRepository<NguoiDung, Integer> {

    Optional<NguoiDung> findByEmail(String email);

    boolean existsByEmail(String email);
}
