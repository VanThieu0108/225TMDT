package org.com.daugia.auctionbackend.phanquyennguoidung.kho;

import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.phanquyennguoidung.thucthe.PhanQuyenNguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KhoPhanQuyenNguoiDung extends JpaRepository<PhanQuyenNguoiDung, Integer> {

    List<PhanQuyenNguoiDung> findByNguoiDung(NguoiDung nguoiDung);
}
