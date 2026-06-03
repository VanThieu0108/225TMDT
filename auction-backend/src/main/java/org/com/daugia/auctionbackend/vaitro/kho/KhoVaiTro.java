package org.com.daugia.auctionbackend.vaitro.kho;

import org.com.daugia.auctionbackend.vaitro.thucthe.VaiTro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KhoVaiTro extends JpaRepository<VaiTro, Integer> {

    Optional<VaiTro> findByTenVaiTro(String tenVaiTro);
}
