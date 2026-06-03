package org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ChiTietSanPhamDauGiaDto(
        Integer maSanPham,
        Integer maPhienDauGia,
        String tenSanPham,
        String moTa,
        String tinhTrang,
        String trangThaiSanPham,
        String lyDoTuChoi,
        Integer maDanhMuc,
        String tenDanhMuc,
        Integer maNguoiBan,
        String tenNguoiBan,
        String emailNguoiBan,
        String soDienThoaiNguoiBan,
        LocalDateTime ngayTao,
        BigDecimal giaKhoiDiem,
        BigDecimal buocGia,
        BigDecimal giaHienTai,
        BigDecimal giaMuaNgay,
        LocalDateTime thoiGianBatDau,
        LocalDateTime thoiGianKetThuc,
        String trangThaiPhien,
        String trangThaiDuyet,
        BigDecimal soDuNguoiBan,
        BigDecimal tienDatCocYeuCau,
        BigDecimal tyLeDatCoc,
        Boolean duDieuKienDatCoc,
        Integer soLuotTraGia,
        Integer soNguoiThamGia,
        List<String> hinhAnh
) {
}
