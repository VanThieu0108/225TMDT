package org.com.daugia.auctionbackend.phiendaugia.dichvu;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.danhmuc.kho.KhoDanhMuc;
import org.com.daugia.auctionbackend.danhmuc.thucthe.DanhMuc;
import org.com.daugia.auctionbackend.nguoidung.kho.KhoNguoiDung;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.phiendaugia.dto.TaoPhienDauGiaDTO;
import org.com.daugia.auctionbackend.phiendaugia.kho.KhoPhienDauGia;
import org.com.daugia.auctionbackend.phiendaugia.thucthe.PhienDauGia;
import org.com.daugia.auctionbackend.sanpham.kho.KhoSanPham;
import org.com.daugia.auctionbackend.sanpham.thucthe.SanPham;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DichVuPhienDauGia {

    private final KhoPhienDauGia khoPhienDauGia;
    private final KhoSanPham khoSanPham;
    private final KhoDanhMuc khoDanhMuc;
    private final KhoNguoiDung khoNguoiDung;

    @Transactional
    public void taoPhienDauGia(TaoPhienDauGiaDTO dto, Integer maNguoiBan) {
        // 1. Tìm người bán
        NguoiDung nguoiBan = khoNguoiDung.findById(maNguoiBan)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin người bán"));

        // 2. Tìm danh mục (nếu chưa có thì tạm ném lỗi, thực tế có thể tạo mới)
        DanhMuc danhMuc = khoDanhMuc.findByTenDanhMuc(dto.getTenDanhMuc())
                .orElseThrow(() -> new RuntimeException("Danh mục không hợp lệ: " + dto.getTenDanhMuc()));

        // 3. Tạo mới Sản Phẩm
        SanPham sanPham = new SanPham();
        sanPham.setNguoiBan(nguoiBan);
        sanPham.setDanhMuc(danhMuc);
        sanPham.setTenSanPham(dto.getTenSanPham() + " (" + dto.getThuongHieu() + ")");
        sanPham.setMoTa(dto.getMoTa());
        sanPham.setTinhTrang(dto.getTinhTrang());
        sanPham.setSoLuong(1); // Mặc định đấu giá 1 sản phẩm
        sanPham.setTrangThai("ChoDuyet"); // Trạng thái của sản phẩm
        sanPham.setDaXoa(false);
        sanPham.setNgayTao(LocalDateTime.now());
        
        SanPham sanPhamDaLuu = khoSanPham.save(sanPham);

        // 4. Tạo mới Phiên Đấu Giá
        PhienDauGia phienDauGia = new PhienDauGia();
        phienDauGia.setSanPham(sanPhamDaLuu);
        
        // Theo yêu cầu của Frontend, thời gian bắt đầu sẽ do Admin duyệt rồi mới set,
        // nhưng ở đây ta có thể lưu tạm hoặc tính theo thời gian đăng.
        LocalDateTime thoiGianBatDau = LocalDateTime.now().plusHours(24); // Tạm cho 24h sau sẽ bắt đầu
        phienDauGia.setThoiGianBatDau(thoiGianBatDau);
        
        // Thời gian kết thúc = thời gian bắt đầu + số ngày
        int soNgay = dto.getThoiGianDauGiaNgay() != null ? dto.getThoiGianDauGiaNgay() : 3;
        phienDauGia.setThoiGianKetThuc(thoiGianBatDau.plusDays(soNgay));

        phienDauGia.setGiaKhoiDiem(dto.getGiaKhoiDiem());
        phienDauGia.setGiaHienTai(dto.getGiaKhoiDiem()); // Giá hiện tại ban đầu bằng giá khởi điểm
        phienDauGia.setGiaMuaNgay(dto.getGiaMuaDut());
        
        // Tính toán bước giá mặc định (ví dụ 5% giá khởi điểm)
        BigDecimal buocGia = dto.getGiaKhoiDiem().multiply(new BigDecimal("0.05"));
        phienDauGia.setBuocGia(buocGia);

        phienDauGia.setTrangThai("ChoDuyet"); // Đưa vào hàng chờ
        phienDauGia.setTrangThaiDuyet("ChoDuyet");
        phienDauGia.setNgayTao(LocalDateTime.now());

        khoPhienDauGia.save(phienDauGia);
    }
}