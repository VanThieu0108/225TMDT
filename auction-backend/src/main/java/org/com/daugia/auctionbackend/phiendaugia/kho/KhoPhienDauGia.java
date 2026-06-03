package org.com.daugia.auctionbackend.phiendaugia.kho;

import org.com.daugia.auctionbackend.phiendaugia.thucthe.PhienDauGia;
import org.com.daugia.auctionbackend.phiendaugia.dto.DanhSachDauGiaDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KhoPhienDauGia extends JpaRepository<PhienDauGia, Integer> {

    // JPQL lấy dữ liệu từ các bảng PhienDauGia, SanPham, DanhMuc, NguoiDung
    @Query("SELECT new org.com.daugia.auctionbackend.phiendaugia.dto.DanhSachDauGiaDTO(" +
            "p.maPhienDauGia, s.tenSanPham, d.tenDanhMuc, s.tinhTrang, '', " +
            "p.giaKhoiDiem, p.giaHienTai, 0, n.hoTen, n.anhDaiDien, p.thoiGianKetThuc, p.trangThai, " +
            "'' ) " + // Tạm để trống ảnh đại diện ở đây để tránh lỗi lồng truy vấn
            "FROM PhienDauGia p " +
            "JOIN p.sanPham s " +
            "JOIN s.danhMuc d " +
            "JOIN s.nguoiBan n " +
            "WHERE p.trangThai IN ('DangDienRa', 'SapDienRa')")
    List<DanhSachDauGiaDTO> layDanhSachPhienDauGiaTrangChu();
    
    // Tìm kiếm phiên đấu giá
    @Query("SELECT new org.com.daugia.auctionbackend.phiendaugia.dto.DanhSachDauGiaDTO(" +
            "p.maPhienDauGia, s.tenSanPham, d.tenDanhMuc, s.tinhTrang, '', " +
            "p.giaKhoiDiem, p.giaHienTai, 0, n.hoTen, n.anhDaiDien, p.thoiGianKetThuc, p.trangThai, '') " +
            "FROM PhienDauGia p " +
            "JOIN p.sanPham s " +
            "JOIN s.danhMuc d " +
            "JOIN s.nguoiBan n " +
            "WHERE (:danhMuc IS NULL OR d.tenDanhMuc = :danhMuc) " +
            "AND (:tuKhoa IS NULL OR LOWER(s.tenSanPham) LIKE LOWER(CONCAT('%', :tuKhoa, '%')))")
    List<DanhSachDauGiaDTO> timKiemPhienDauGia(@Param("tuKhoa") String tuKhoa, @Param("danhMuc") String danhMuc);

    // Lấy danh sách hàng đợi (Các phiên đấu giá sắp diễn ra - SapDienRa hoặc ChoDuyet)
    @Query("SELECT new org.com.daugia.auctionbackend.phiendaugia.dto.DanhSachDauGiaDTO(" +
            "p.maPhienDauGia, s.tenSanPham, d.tenDanhMuc, s.tinhTrang, '', " +
            "p.giaKhoiDiem, p.giaHienTai, 0, n.hoTen, n.anhDaiDien, p.thoiGianBatDau, p.trangThai, '') " + // thoiGianBatDau ánh xạ vào endTime của DTO tạm
            "FROM PhienDauGia p " +
            "JOIN p.sanPham s " +
            "JOIN s.danhMuc d " +
            "JOIN s.nguoiBan n " +
            "WHERE p.trangThai = 'SapDienRa' OR p.trangThai = 'ChoDuyet' " +
            "ORDER BY p.thoiGianBatDau ASC")
    List<DanhSachDauGiaDTO> layDanhSachHangDoi();
}